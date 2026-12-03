package com.impuls.solar_invertor_kmp.ui.uikit

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

sealed class UiText {
    data class DynamicString(val value: String) : UiText()
    class Resource(
        val resource: StringResource,
        val args: List<Any> = emptyList()
    ) : UiText()

    @Composable
    fun asString(): String {
        return when (this) {
            is DynamicString -> value
            is Resource -> {
                if (args.isEmpty()) {
                    stringResource(resource)
                } else {
                    stringResource(resource, *args.toTypedArray())
                }
            }
        }
    }
}
