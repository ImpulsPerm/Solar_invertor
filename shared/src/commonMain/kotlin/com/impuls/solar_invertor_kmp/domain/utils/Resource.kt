package com.impuls.solar_invertor_kmp.domain.utils

/**
 * Обобщенный sealed-класс для отслеживания состояния UI/загрузки данных.
 * Подходит для использования в ViewModel, StateFlow и Compose UI.
 */
sealed class Resource<out T>(
    val data: T? = null,
    val message: String? = null
) {
    /**
     * Начальное или состояние ожидания
     */
    class Idle<T> : Resource<T>()

    /**
     * Процесс загрузки
     */
    class Loading<T>(data: T? = null) : Resource<T>(data)

    /**
     * Успешное получение данных
     */
    class Success<T>(data: T) : Resource<T>(data)

    /**
     * Ошибка с сообщением и опциональными предыущими данными
     */
    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
}
