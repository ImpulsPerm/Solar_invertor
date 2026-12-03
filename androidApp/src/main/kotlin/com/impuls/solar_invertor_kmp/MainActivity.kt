package com.impuls.solar_invertor_kmp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.edurda77.download_install.utils.EXTRA_OPEN_UPDATE
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.update.AppUpdateManager
import com.impuls.solar_invertor_kmp.utils.initPushServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform.getKoin

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("FCM", "POST_NOTIFICATIONS permission granted")
            try {
                val updateManager: AppUpdateManager = getKoin().get()
                updateManager.checkUpdatesInBackground(forceNotify = false)
            } catch (e: Exception) {
                Log.e("UpdateCheck", "Error triggering background update check", e)
            }
        } else {
            Log.w("FCM", "POST_NOTIFICATIONS permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleIntent(intent)
        askNotificationPermission()

        initPushServices(this)

        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val openUpdate = intent?.getBooleanExtra(EXTRA_OPEN_UPDATE, false) == true
        if (openUpdate) {
            try {
                val updateManager: AppUpdateManager = getKoin().get()
                updateManager.requestOpenUpdateScreen()
                updateManager.checkForUpdates()
            } catch (e: Exception) {
                Log.e("UpdateCheck", "Error handling update notification intent", e)
            }
        }

        val inverterId = intent?.extras?.getString("inverterId")
        if (!inverterId.isNullOrBlank()) {
            Log.d("FCM CHECK", "Push notification clicked for inverterId: $inverterId")
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val tokenRepository: TokenRepository = getKoin().get()
                    tokenRepository.saveSelectedDeviceId(inverterId)
                } catch (e: Exception) {
                    Log.e("FCM CHECK", "Error saving selected inverter from push intent", e)
                }
            }
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
