package de.exory.gamevault.common

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import de.exory.gamevault.MainActivity
import de.exory.gamevault.R


class FirebaseService : FirebaseMessagingService() {

    val CHANNEL_ID = "GameVault"
    val CHANNEL_NAME = "GameVault"
    val NOTIF_ID = 0

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.i("SellerFirebaseService ", "Refreshed token :: $token")
        sendRegistrationToServer(token)
    }

    private fun sendRegistrationToServer(token: String) {
        val auth = FirebaseAuth.getInstance()
        val firestore = FirebaseFirestore.getInstance()

        val user = auth.currentUser
        if (user != null) {
            val userDoc = firestore.collection("users").document(user.uid)
            userDoc.update("fcmToken", token)
                .addOnSuccessListener {
                    Log.d("GameVaultFirebaseService", "Token gespeichert für ${user.uid}")
                }
                .addOnFailureListener { e ->
                    Log.e("GameVaultFirebaseService", "Token speichern fehlgeschlagen", e)
                }
        } else {
            Log.w("GameVaultFirebaseService", "Kein eingeloggter User, Token nicht gespeichert")
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.i("FirebaseService", "Message :: $message")

        val gameId = message.data["gameId"]?.toIntOrNull()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("gameId", gameId)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(message.notification?.title)
            .setContentText(message.notification?.body)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        val notifManager = NotificationManagerCompat.from(this)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        notifManager.notify(NOTIF_ID, notif)
    }
}
