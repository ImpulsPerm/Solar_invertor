package com.impuls.solar_invertor_kmp.domain.utils

import com.impuls.solar_invertor_kmp.domain.model.JwtPayload
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64

private val json = Json { ignoreUnknownKeys = true }

fun decodeJwt(token: String): JwtPayload? {
    return try {
        val raw = token.removePrefix("Bearer ").trim()
        val parts = raw.split('.') // используем Char, а не String
        if (parts.size != 3) return null

        // Исправлено: убираем именованный аргумент 'option'
        val bytes = Base64.UrlSafe
            .withPadding(Base64.PaddingOption.ABSENT)
            .decode(parts[1]) // Исправлено: убираем именованный аргумент 'source'

        json.decodeFromString<JwtPayload>(bytes.decodeToString())
    } catch (e: Exception) {
        null
    }
}