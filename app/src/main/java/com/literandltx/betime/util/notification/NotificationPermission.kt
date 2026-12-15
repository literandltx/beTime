package com.literandltx.betime.util.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.edit

private const val PREFS_NAME = "permission_prefs"
private const val KEY_NOTIFICATION_PERMISSION_ASKED = "notification_permission_asked"

fun Context.needsNotificationPermissionRequest(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED

@Composable
fun RequestNotificationPermissionOnFirstLaunch() {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_NOTIFICATION_PERMISSION_ASKED, false)) return@LaunchedEffect

        prefs.edit { putBoolean(KEY_NOTIFICATION_PERMISSION_ASKED, true) }

        if (context.needsNotificationPermissionRequest()) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

    }

}
