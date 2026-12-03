package com.impuls.solar_invertor_kmp.domain.model

import kotlinx.serialization.Serializable
import kotlin.time.Clock

@Serializable
data class JwtPayload(
    val sub: String,
    val role: String,
    val email: String,
    val username: String,
    val type: String,
    val iat: Long,
    val exp: Long
) {
    /** Токен просрочен? */
    fun isExpired(nowSeconds: Long = Clock.System.now().toEpochMilliseconds() / 1000): Boolean =
        nowSeconds >= exp

    /** Админ? */
    val isAdmin: Boolean
        get() = role.equals("ADMIN", ignoreCase = true)
}
