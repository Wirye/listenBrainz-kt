package com.github.wirye.listenBrainzkt.api

import com.github.wirye.listenBrainzkt.ListenBrainzRateLimiter
import com.github.wirye.listenBrainzkt.exception.ListenBrainzException
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.coroutines.cancellation.CancellationException

internal const val BASE_URL = "https://api.listenbrainz.org/1"

/** Запрос с учётом лимитов: ответ с кодом не 200 превращается в исключение. */
internal suspend fun HttpClient.getChecked(
    url: String,
    tokenProvider: (suspend () -> String?)?,
    block: HttpRequestBuilder.() -> Unit = {},
): HttpResponse {
    val token = tokenProvider?.invoke()?.trim()
    ListenBrainzRateLimiter.acquire()

    val result = get(url) {
        if (!token.isNullOrEmpty()) header("Authorization", "Token $token")
        block()
    }

    val resetIn = result.headers["X-RateLimit-Reset-In"]?.toLongOrNull()
    ListenBrainzRateLimiter.update(
        remaining = if (result.status == HttpStatusCode.TooManyRequests) 0
        else result.headers["X-RateLimit-Remaining"]?.toIntOrNull(),
        resetInSeconds = resetIn,
    )

    when (result.status) {
        HttpStatusCode.OK -> return result
        HttpStatusCode.NotFound -> throw ListenBrainzException.NotFoundException()
        HttpStatusCode.BadRequest -> throw ListenBrainzException.ValidationErrorException(result.bodyAsText())
        HttpStatusCode.Unauthorized -> throw ListenBrainzException.UnauthorizedException(result.bodyAsText())
        HttpStatusCode.TooManyRequests -> throw ListenBrainzException.RateLimitException(resetIn)
        else -> throw ListenBrainzException.ServerErrorException(result.status.value)
    }
}

/** Как runCatching, но отмена корутины не превращается в Result.failure. */
internal inline fun <T> resultOf(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(e)
}
