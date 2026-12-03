package com.impuls.solar_invertor_kmp.ui.screens.devices

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun calculateImPaddings(
    isHuawei: Boolean
): Dp {
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val navBarsBottom =
        WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

// Применяем ручной отступ только если это Huawei (или SDK < 30) и клавиатура видна
    return if (!isHuawei || imeBottom == 0.dp) {
        0.dp
    } else {
        (imeBottom - navBarsBottom).coerceAtLeast(0.dp)
    }

 /*   val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Применяем ручной отступ только для Huawei при открытой клавиатуре
    return if (!isHuawei || imeBottom == 0.dp) {
        0.dp
    } else {
        (imeBottom - navBarsBottom).coerceAtLeast(0.dp)
    }*/
}

