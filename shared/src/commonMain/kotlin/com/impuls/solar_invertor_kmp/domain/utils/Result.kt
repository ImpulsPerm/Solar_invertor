package com.impuls.solar_invertor_kmp.domain.utils

/**
 * Обобщенный интерфейс (Generic) для обработки результатов выполнения операций.
 * 
 * @param D Тип успешно полученных данных (Data)
 * @param E Тип ошибки (Error)
 */
sealed interface Result<out D, out E> {
    /**
     * Успешное завершение операции.
     * @param data Данные результата
     */
    data class Success<out D>(val data: D) : Result<D, Nothing>

    /**
     * Завершение операции с ошибкой.
     * @param error Объект ошибки
     */
    data class Error<out E>(val error: E) : Result<Nothing, E>
}

/**
 * Базовый маркерный интерфейс для всех доменных ошибок.
 */
interface RootError

// ============================================================================
// Полезные функции-расширения (Extension Functions)
// ============================================================================

/**
 * Преобразует успешный результат с помощью [transform], оставляя ошибку без изменений.
 */
inline fun <T, E, R> Result<T, E>.map(transform: (T) -> R): Result<R, E> {
    return when (this) {
        is Result.Success -> Result.Success(transform(data))
        is Result.Error -> this
    }
}

/**
 * Выполняет [action], если результат успешный ([Result.Success]).
 */
inline fun <T, E> Result<T, E>.onSuccess(action: (T) -> Unit): Result<T, E> {
    if (this is Result.Success) {
        action(data)
    }
    return this
}

/**
 * Выполняет [action], если результат содержит ошибку ([Result.Error]).
 */
inline fun <T, E> Result<T, E>.onError(action: (E) -> Unit): Result<T, E> {
    if (this is Result.Error) {
        action(error)
    }
    return this
}

/**
 * Возвращает успешное значение или значение по умолчанию [default], если произошла ошибка.
 */
fun <T, E> Result<T, E>.getOrElse(default: T): T {
    return when (this) {
        is Result.Success -> data
        is Result.Error -> default
    }
}

/**
 * Возвращает успешное значение или `null`, если произошла ошибка.
 */
fun <T, E> Result<T, E>.getOrNull(): T? {
    return when (this) {
        is Result.Success -> data
        is Result.Error -> null
    }
}

/**
 * Преобразует `Result` в [Result.Success] или [Result.Error] для асинхронных цепочек.
 */
inline fun <T, E, R> Result<T, E>.fold(
    onSuccess: (T) -> R,
    onError: (E) -> R
): R {
    return when (this) {
        is Result.Success -> onSuccess(data)
        is Result.Error -> onError(error)
    }
}
