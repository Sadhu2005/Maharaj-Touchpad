package com.example.bluetoothtouchpad.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * A helper object to handle the complex logic of Android Bluetooth permissions.
 * It automatically decides which permissions to ask for based on the Android version.
 */
object PermissionsHelper {

    /**
     * Returns the exact list of permissions this phone needs.
     * - Android 12+ (S): Needs BLUETOOTH_SCAN and BLUETOOTH_CONNECT.
     * - Android 10/11: Needs ACCESS_FINE_LOCATION (to find devices).
     * - Older: Needs standard BLUETOOTH permissions.
     */
    fun getRequiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12, 13, 14+
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            // Android 11 and below (Location is required to scan for Bluetooth devices)
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }
    }

    /**
     * Checks if the app currently has all necessary permissions.
     */
    fun hasAllPermissions(context: Context): Boolean {
        val permissions = getRequiredPermissions()
        return permissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }
}