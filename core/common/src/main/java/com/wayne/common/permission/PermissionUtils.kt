package com.wayne.common.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlin.collections.plusAssign

object PermissionUtils {

    fun missingPermissions(context: Context, typeList: List<PermissionType>): Array<String> {
        val need = linkedSetOf<String>()

        for (type in typeList) {
            when (type) {
                PermissionType.PERMISSION_NOTIFICATIONS -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED
                    ) {
                        need += Manifest.permission.POST_NOTIFICATIONS
                    }
                }
                PermissionType.PERMISSION_LOCATION -> {
                    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                    if (fine != PackageManager.PERMISSION_GRANTED) {
                        need += Manifest.permission.ACCESS_FINE_LOCATION
                    }
                    if (coarse != PackageManager.PERMISSION_GRANTED) {
                        need += Manifest.permission.ACCESS_COARSE_LOCATION
                    }
                }
                PermissionType.PERMISSION_CAMERA -> {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED
                    ) need += Manifest.permission.CAMERA
                }
                PermissionType.PERMISSION_PHOTO -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES)
                            != PackageManager.PERMISSION_GRANTED
                        ) need += Manifest.permission.READ_MEDIA_IMAGES
                    } else {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED
                        ) need += Manifest.permission.READ_EXTERNAL_STORAGE
                    }
                }
                PermissionType.PERMISSION_BLUETOOTH -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN)
                            != PackageManager.PERMISSION_GRANTED
                        ) {
                            need += Manifest.permission.BLUETOOTH_SCAN
                        }
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
                            != PackageManager.PERMISSION_GRANTED
                        ) {
                            need += Manifest.permission.BLUETOOTH_CONNECT
                        }
                    }
                }
            }
        }
        return need.toTypedArray()
    }

    fun joinPermissionDescriptions(permissions: Collection<String>): String =
        permissions.map(::getPermissionDescription).distinct().joinToString("、")

    private fun getPermissionDescription(permission: String): String {
        return when (permission) {
            Manifest.permission.POST_NOTIFICATIONS -> "「通知」"
            Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION -> "「定位」"
            Manifest.permission.CAMERA -> "「相機」"
            Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_EXTERNAL_STORAGE -> "「儲存空間」"
            Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT -> "「藍芽」"
            else -> "「未知權限」"
        }
    }
}