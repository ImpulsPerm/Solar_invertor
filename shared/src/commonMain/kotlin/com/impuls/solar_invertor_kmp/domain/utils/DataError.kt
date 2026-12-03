package com.impuls.solar_invertor_kmp.domain.utils

/**
 * Иерархия ошибок источника данных (Network / Local DB / DataStore)
 */
sealed interface DataError : RootError {

    /**
     * Сетевые ошибки Ktor / HTTP
     */
    sealed interface Network : DataError {
        data object REQUEST_TIMEOUT : Network     // 408 / SocketTimeoutException
        data object UNAUTHORIZED : Network        // 401
        data object FORBIDDEN : Network           // 403
        data object NOT_FOUND : Network           // 404
        data object PAYLOAD_TOO_LARGE : Network   // 413
        data object TOO_MANY_REQUESTS : Network   // 429
        data object SERVER_ERROR : Network        // 5xx
        data object NO_INTERNET : Network         // Проблемы с соединением
        data object SERIALIZATION_ERROR : Network // Ошибка парсинга JSON
        data object UNKNOWN : Network             // Неизвестная ошибка

        /**
         * Ошибка с текстом сообщения, пришедшим с сервера (например, валидация полей).
         */
        data class ServerMessage(val message: String) : Network
    }

    /**
     * Ошибки локального хранилища (DataStore / Database)
     */
    enum class Local : DataError {
        DISK_FULL,          // Нехватка места на диске
        CORRUPTED_DATA,     // Данные повреждены (CorruptionException)
        READ_ERROR,         // Ошибка чтения
        WRITE_ERROR,        // Ошибка записи
        NOT_FOUND,          // Запись не найдена
        UNKNOWN             // Неизвестная ошибка
    }
}
