package de.exory.gamevault

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import com.google.firebase.messaging.FirebaseMessaging
import de.exory.gamevault.ui.AppStart
import de.exory.gamevault.ui.theme.GameVaultTheme
import org.koin.androidx.viewmodel.ext.android.viewModel
import de.exory.gamevault.ui.viewmodel.IntentViewModel

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class MainActivity : ComponentActivity() {
    private val intentViewModel: IntentViewModel by viewModel()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        intentViewModel.onPermissionResult(granted)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val gameId = intent?.getIntExtra("gameId", -1).takeIf { it != -1 }
        FirebaseMessaging.getInstance().subscribeToTopic("all")
//        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
//            if (task.isSuccessful) {
//                val token = task.result
//                Log.i("FCM-Token", "Token: $token")
//            } else {
//                Log.e("FCM-Token", "Fetching failed", task.exception)
//            }
//        }
        intentViewModel.createNotificationChannel()
        intentViewModel.checkPermission()
        enableEdgeToEdge()
        setContent {
            GameVaultTheme(dynamicColor = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppStart(
                        onRequestNotificationPermission = { permission ->
                            ActivityCompat.requestPermissions(this, arrayOf(permission), 0)
                        },
                        gameId = gameId
                    )
                }
            }
        }
    }
}