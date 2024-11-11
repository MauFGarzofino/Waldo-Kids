package com.example.waldo_kids.permission

import android.app.Activity
import android.util.Log
import androidx.annotation.RequiresApi

class PermissionsHandler(private val activity: Activity) {

    private val permissionManager = PermissionManager(activity)

    @RequiresApi(26)
    fun requestPermissionsIfNeeded(onPermissionsGranted: () -> Unit) {
        if (!permissionManager.hasLocationPermission()) {
            permissionManager.requestLocationPermission(activity, 100)
        } else if (!permissionManager.hasNotificationPermission()) {
            permissionManager.requestNotificationPermission(activity, 101)
        } else {
            onPermissionsGranted()
        }
    }

    fun handlePermissionsResult(requestCode: Int, onGranted: () -> Unit) {
        if (requestCode == 100 && permissionManager.hasLocationPermission() ||
            requestCode == 101 && permissionManager.hasNotificationPermission()) {
            onGranted()
        } else {
            Log.e("PermissionsHandler", "Permission denied for request code $requestCode")
        }
    }
}
