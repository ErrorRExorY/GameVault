package de.exory.gamevault.util

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale
import androidx.core.content.ContextCompat

object PermissionHelper {

    fun handleActionWithPermission(
        context: Context,
        requestSinglePermissionLauncher: ActivityResultLauncher<String>,
        permission: String,
        action: () -> Unit,
        showRationale: () -> Unit
    ) {
        when {
            // 1. Fall - Berechtigung besteht
            ContextCompat.checkSelfPermission(context, permission)
                    == PackageManager.PERMISSION_GRANTED -> {
                // permission wurde bereits erteilt -> action ausführen zB standort abrufen
                action()
            }

            // 2. Fall - Keine Berechtigung, Erklärung anzeigen (Rational)
            (context as? Activity)?.let {
                // wir fragen vom system ab ob wir eine erklärung anzeigen soll
                shouldShowRequestPermissionRationale(
                    it, permission
                )
            } == true -> {
                // Erklärung anzeigen
                showRationale()
            }

            // 3. Fall - Nach Berechtigung fragen
            else -> {
                // zeigt den System Dialog zum erteilen der permission
                requestSinglePermissionLauncher.launch(permission)
            }
        }
    }

}