package com.impuls.solar_invertor_kmp.domain.utils

import androidx.datastore.core.CorruptionException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Расширение для чтения данных из [Flow] DataStore с перехватом исключений
 * и безопасным оборачиванием в [Result.Error] типа [DataError.Local].
 */
fun <T> Flow<T>.catchDataStoreErrors(): Flow<Result<T, DataError.Local>> {
    return this
        .map { data -> Result.Success(data) as Result<T, DataError.Local> }
        .catch { exception ->
            currentCoroutineContext().ensureActive()
            val error = when (exception) {
                is CorruptionException -> DataError.Local.CORRUPTED_DATA
                is IOException -> DataError.Local.READ_ERROR
                else -> DataError.Local.UNKNOWN
            }
            emit(Result.Error(error))
        }
}

/**
 * Безопасное выполнение записи или редактирования в DataStore.
 */
suspend inline fun <T> safeDataStoreWrite(
    action: () -> T,
): Result<T, DataError.Local> {
    return try {
        Result.Success(action())
    } catch (_: CorruptionException) {
        Result.Error(DataError.Local.CORRUPTED_DATA)
    } catch (_: IOException) {
        Result.Error(DataError.Local.WRITE_ERROR)
    } catch (_: Exception) {
        currentCoroutineContext().ensureActive()
        Result.Error(DataError.Local.UNKNOWN)
    }
}
