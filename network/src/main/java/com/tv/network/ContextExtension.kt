package com.tv.network

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build

fun Context.isTelevision(): Boolean {
    val uiModeManager: UiModeManager = getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
    return uiModeManager.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
}

fun Context.isFireTV(): Boolean {
    return packageManager.hasSystemFeature("amazon.hardware.fire_tv")
}

fun Context.isFireOS(): Boolean {
    val amazon = "amazon"
    val brand = Build.BRAND.lowercase()
    val manufacturer = Build.MANUFACTURER.lowercase()
    return brand == amazon && manufacturer == amazon
}