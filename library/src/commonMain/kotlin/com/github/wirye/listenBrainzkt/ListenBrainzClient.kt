package com.github.wirye.listenBrainzkt

import com.github.wirye.listenBrainzkt.api.MetadataApi
import com.github.wirye.listenBrainzkt.api.PopularityApi
import com.github.wirye.listenBrainzkt.api.RadioApi
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/**
 * ListenBrainz просит держаться около одного запроса в секунду и сообщает остаток в заголовках X-RateLimit-*.
 * Пауза между запросами постоянная, а если остаток кончился, следующий запрос ждёт начала нового окна.
 */
internal object ListenBrainzRateLimiter {
    private val minInterval = 1000.milliseconds
    private val mutex = Mutex()
    private var nextSlot = TimeSource.Monotonic.markNow()

    suspend fun acquire() = mutex.withLock {
        val wait = -nextSlot.elapsedNow()
        if (wait.isPositive()) delay(wait)
        nextSlot = TimeSource.Monotonic.markNow() + minInterval
    }

    /** Вызывается после каждого ответа. */
    suspend fun update(remaining: Int?, resetInSeconds: Long?) {
        if (remaining == null || remaining > 0 || resetInSeconds == null || resetInSeconds <= 0) return
        mutex.withLock {
            val reset = TimeSource.Monotonic.markNow() + resetInSeconds.seconds
            if (reset > nextSlot) nextSlot = reset
        }
    }
}

/**
 * @param userAgent a string in the format "MyApp/1.0 ( me@example.com )": app name, version, and contact.
 * If you provide your own [customHttpClient], you do not need to set the User-Agent in it: the library will add this one.
 * @param tokenProvider токен пользователя со страницы https://listenbrainz.org/settings/. Необязательный, но часть
 * запросов (сейчас это [popularity]) сервер без него не выполняет: тогда придёт UnauthorizedException.
 * Функция вызывается перед каждым запросом, поэтому токен можно менять на ходу.
 */
class ListenBrainzClient(
    userAgent: String,
    customHttpClient: HttpClient? = null,
    tokenProvider: (suspend () -> String?)? = null,
) {
    init {
        require(userAgent.isNotBlank()) { "User-Agent is required for ListenBrainz API" }
    }

    private val httpClient: HttpClient = run {
        val setup: HttpClientConfig<*>.() -> Unit = {
            install(UserAgent) { agent = userAgent }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
        customHttpClient?.config(setup) ?: HttpClient(setup)
    }

    val radio = RadioApi(httpClient, tokenProvider)
    val popularity = PopularityApi(httpClient, tokenProvider)
    val metadata = MetadataApi(httpClient, tokenProvider)
}
