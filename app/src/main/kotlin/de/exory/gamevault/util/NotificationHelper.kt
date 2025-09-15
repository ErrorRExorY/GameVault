package de.exory.gamevault.util

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import de.exory.gamevault.MainActivity
import de.exory.gamevault.R

class NotificationHelper(private val context: Context) {
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showNotification(title: String, message: String, gameId: Int? = null) {
        val intent = Intent(context, MainActivity::class.java).apply {
            gameId?.let { putExtra("gameId", it) }
            Log.i("Game Deeplink:", "$gameId")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            gameId ?: 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, "GameVault")
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.mipmap.logo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
    }
}
