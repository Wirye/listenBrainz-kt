package com.github.wirye.listenBrainzkt.exception

sealed class ListenBrainzException(message: String) : Exception(message) {
    class ValidationErrorException(message: String) : ListenBrainzException("Ошибка валидации (неверный формат данных) $message")

    /** Токена нет или он неверный: 401 */
    class UnauthorizedException(message: String) : ListenBrainzException("Нужен токен пользователя ListenBrainz (401) $message")

    /** @param resetInSeconds через сколько секунд можно повторить, если сервер это сообщил */
    class RateLimitException(val resetInSeconds: Long?) : ListenBrainzException("Слишком много запросов (429)")

    class ServerErrorException(val code: Int) : ListenBrainzException("Ошибка сервера (код $code)")
    class NotFoundException : ListenBrainzException("Ничего не найдено")
}
