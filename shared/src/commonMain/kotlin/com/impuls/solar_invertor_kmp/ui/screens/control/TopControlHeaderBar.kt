package com.impuls.solar_invertor_kmp.ui.screens.control

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.TopBarIcons
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.btn_back
import solar_invertor_kmp.shared.generated.resources.control_tab_logs
import solar_invertor_kmp.shared.generated.resources.control_tab_settings
import solar_invertor_kmp.shared.generated.resources.control_title

@Composable
fun TopControlHeaderBar(
    onBack: () -> Unit,
    selectedTab: ControlTab,
    onTabSelected: (ControlTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxWidth(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = TopBarIcons.CloseIcon,
                        contentDescription = stringResource(Res.string.btn_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = stringResource(Res.string.control_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            PrimaryTabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == ControlTab.SETTINGS,
                    onClick = { onTabSelected(ControlTab.SETTINGS) },
                    text = { Text(stringResource(Res.string.control_tab_settings), fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == ControlTab.LOGS,
                    onClick = { onTabSelected(ControlTab.LOGS) },
                    text = { Text(stringResource(Res.string.control_tab_logs), fontWeight = FontWeight.Bold) }
                )
            }
        }
    }
}

@Preview
@Composable
fun TopControlHeaderBarPreview() {
    AppTheme {
        TopControlHeaderBar(
            onBack = {},
            selectedTab = ControlTab.SETTINGS,
            onTabSelected = {}
        )
    }
}
