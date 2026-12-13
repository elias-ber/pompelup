package com.example.pompelup

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat


const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"

private const val LOCAL_NETWORK_MIN_SDK = 37

fun hasLocalNetworkPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < LOCAL_NETWORK_MIN_SDK ||
            ContextCompat.checkSelfPermission(
                context,
                LOCAL_NETWORK_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED
