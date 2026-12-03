package com.impuls.solar_invertor_kmp.ui.screens.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.domain.update.UpdateState
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme

@Composable
fun AppUpdateCard(
    currentVersion: String,
    updateState: UpdateState,
    onCheckForUpdates: () -> Unit,
    onStartUpdate: (inBackground: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth(0.85f)
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Версия приложения: v$currentVersion",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (val state = updateState) {
                is UpdateState.Idle -> {
                    Button(
                        onClick = onCheckForUpdates,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Проверить обновления")
                    }
                }

                is UpdateState.Checking -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Проверка обновлений...")
                    }
                }

                is UpdateState.UpToDate -> {
                    Text(
                        text = "У вас установлена последняя версия",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Проверить снова")
                    }
                }

                is UpdateState.UpdateAvailable -> {
                    Text(
                        text = "Доступно обновление: v${state.latestVersion}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onStartUpdate(false) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Обновить сейчас")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { onStartUpdate(true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Загрузить в фоне")
                    }
                }

                is UpdateState.Downloading -> {
                    Text("Загрузка обновления: ${state.progress}%")
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.progress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is UpdateState.Success -> {
                    Text(
                        text = "Обновление загружено",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onStartUpdate(false) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Запустить установку")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Проверить снова")
                    }
                }

                is UpdateState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onStartUpdate(false) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Повторить скачивание")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Проверить обновления")
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun AppUpdateCardUpdateAvailablePreview() {
    AppTheme {
        AppUpdateCard(
            currentVersion = "1.011",
            updateState = UpdateState.UpdateAvailable("1.012", "Solar_invertor"),
            onCheckForUpdates = {},
            onStartUpdate = {}
        )
    }
}

@Preview
@Composable
fun AppUpdateCardUpToDatePreview() {
    AppTheme {
        AppUpdateCard(
            currentVersion = "1.011",
            updateState = UpdateState.UpToDate,
            onCheckForUpdates = {},
            onStartUpdate = {}
        )
    }
}

@Preview
@Composable
fun AppUpdateCardDownloadingPreview() {
    AppTheme {
        AppUpdateCard(
            currentVersion = "1.011",
            updateState = UpdateState.Downloading(65),
            onCheckForUpdates = {},
            onStartUpdate = {}
        )
    }
}

@Preview
@Composable
fun AppUpdateCardDarkPreview() {
    AppTheme(darkTheme = true) {
        AppUpdateCard(
            currentVersion = "1.011",
            updateState = UpdateState.UpdateAvailable("1.012", "Solar_invertor"),
            onCheckForUpdates = {},
            onStartUpdate = {}
        )
    }
}
