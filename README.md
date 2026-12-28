# listenBrainz-kt

Неофициальная Kotlin-библиотека для работы с [API ListenBrainz](https://listenbrainz.readthedocs.io/en/latest/users/api/).
Не связана с ListenBrainz и MetaBrainz Foundation.

Обновляется по мере развития моего приложения Garden: если чего-то здесь нет, оно скоро появится.

## Установка

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories { maven("https://jitpack.io") }
}

// build.gradle.kts
dependencies {
    implementation("com.github.Wirye.listenBrainz-kt:listenBrainz-kt:1.0.0")
}
```

## Быстрый старт

```kotlin
val client = ListenBrainzClient(
    userAgent = "MyApp/1.0.0 ( me@example.com )",
    tokenProvider = { settings.listenBrainzToken }, // необязательно
)

client.radio.getArtistRadio("8f6bd1e4-fbe1-4f50-aa9b-94c450ec0f11")
    .onSuccess { artists -> artists.forEach { println("${it.name}: ${it.recordings.size}") } }
    .onFailure { println("Ошибка: ${it.message}") }
```

Клиент создаётся один раз. В нём:

- `client.radio.getArtistRadio` - артист и похожие на него с их записями
- `client.radio.getTagsRadio` - записи по тегам MusicBrainz
- `client.popularity.getTopRecordingsForArtist` - самые прослушиваемые записи артиста
- `client.popularity.getTopReleaseGroupsForArtist` - самые прослушиваемые альбомы, синглы и EP артиста
- `client.metadata.getRecordings` - названия, артисты и обложки по MBID, до 50 записей за запрос

Радио возвращает только MBID записей: названия и обложки можно взять через `client.metadata`, а ссылки на
стриминги есть только в MusicBrainz (например, через [musicBrainz-kt](https://github.com/Wirye/musicBrainz-kt)).

## Токен

Токен лежит на [странице настроек ListenBrainz](https://listenbrainz.org/settings/) и передаётся через `tokenProvider`:
функция вызывается перед каждым запросом, поэтому токен можно менять на ходу.

Без токена работает радио. Запросы популярности сервер без токена отклоняет (в документации этого нет,
но проверка есть в исходниках сервера), тогда в `Result.failure` придёт `UnauthorizedException`.

## Ошибки

Все функции возвращают `Result<T>`, а исключения приходят в `Result.failure`

- `UnauthorizedException` - нужен токен или он неверный
- `NotFoundException` - ничего не найдено
- `ValidationErrorException(message)` - неверный запрос, в сообщении текст от сервера
- `RateLimitException(resetInSeconds)` - слишком много запросов
- `ServerErrorException(code)` - ошибка сервера

## Лимит запросов

ListenBrainz просит не больше одного запроса в секунду и сообщает остаток в заголовках `X-RateLimit-*`.
Библиотека сама выдерживает паузу, а когда остаток кончился, ждёт начала нового окна.

## Лицензии данных

Данные ListenBrainz распространяются под CC0.
