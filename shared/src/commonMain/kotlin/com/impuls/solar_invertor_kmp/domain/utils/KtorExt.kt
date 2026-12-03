package com.impuls.solar_invertor_kmp.domain.utils

import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

@Serializable
data class ApiErrorResponse(
    val email: String? = null,
    val password: String? = null,
    val message: String? = null,
    val error: String? = null,
) {
    fun getDisplayMessage(): String? {
        return email ?: password ?: message ?: error
    }
}

/**
 * Выполняет сетевой запрос Ktor и безопасно обрабатывает исключения сети и парсинга.
 */
suspend inline fun <reified T> safeKtorCall(
    execute: () -> HttpResponse,
): Result<T, DataError.Network> {
    return try {
        val response = execute()
        val txt = response.bodyAsText()
        println("result 1  $txt")
        responseToResult(response)
    } catch (_: UnresolvedAddressException) {
        Result.Error(DataError.Network.NO_INTERNET)
    } catch (_: SocketTimeoutException) {
        Result.Error(DataError.Network.REQUEST_TIMEOUT)
    } catch (_: ConnectTimeoutException) {
        Result.Error(DataError.Network.REQUEST_TIMEOUT)
    } catch (_: SerializationException) {
        Result.Error(DataError.Network.SERIALIZATION_ERROR)
    } catch (_: NoTransformationFoundException) {
        Result.Error(DataError.Network.SERIALIZATION_ERROR)
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        Result.Error(DataError.Network.SERIALIZATION_ERROR)
    }
}

/**
 * Преобразует HTTP-ответ Ktor в статус [Result].
 */
suspend inline fun <reified T> responseToResult(
    response: HttpResponse,
): Result<T, DataError.Network> {
    return when (response.status.value) {
        in 200..299 -> {
            try {
                Result.Success(response.body<T>())
            } catch (_: NoTransformationFoundException) {
                Result.Error(DataError.Network.SERIALIZATION_ERROR)
            } catch (_: SerializationException) {
                Result.Error(DataError.Network.SERIALIZATION_ERROR)
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                Result.Error(DataError.Network.SERIALIZATION_ERROR)
            }
        }
        else -> {
            val serverMessage = try {
                val errorResponse = response.body<ApiErrorResponse>()
                errorResponse.getDisplayMessage()
            } catch (_: Exception) {
                null
            }

            if (!serverMessage.isNullOrBlank()) {
                Result.Error(DataError.Network.ServerMessage(serverMessage))
            } else {
                when (response.status.value) {
                    401 -> Result.Error(DataError.Network.UNAUTHORIZED)
                    403 -> Result.Error(DataError.Network.FORBIDDEN)
                    404 -> Result.Error(DataError.Network.NOT_FOUND)
                    408 -> Result.Error(DataError.Network.REQUEST_TIMEOUT)
                    413 -> Result.Error(DataError.Network.PAYLOAD_TOO_LARGE)
                    429 -> Result.Error(DataError.Network.TOO_MANY_REQUESTS)
                    in 500..599 -> Result.Error(DataError.Network.SERVER_ERROR)
                    else -> Result.Error(DataError.Network.UNKNOWN)
                }
            }
        }
    }
}
