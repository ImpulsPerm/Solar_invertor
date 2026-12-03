package com.impuls.solar_invertor_kmp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.impuls.solar_invertor_kmp.ui.navigation.AppNavGraph
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme

@Composable
@Preview
fun App() {
    AppTheme {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize()
        ) {
            AppNavGraph()
        }
    }
}
