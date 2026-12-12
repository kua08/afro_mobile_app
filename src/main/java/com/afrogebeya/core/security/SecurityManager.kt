package com.afrogebeya.core.security

import android.content.Context
import android.os.Build
import android.util.Log
import android.webkit.WebView
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.scottyab.rootbeer.RootBeer

class SecurityManager(private val context: Context) {
    companion object {
        private const val TAG = "SecurityManager"
    }

    fun checkDeviceIntegrity() {
        try {
            val rootBeer = RootBeer(context)
            if (rootBeer.isRooted) {
                Log.w(TAG, "Security Warning: Device is rooted.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Root check failed", e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun checkWebViewVersion() {
        try {
            val webViewPackage = WebView.getCurrentWebViewPackage()
            if (webViewPackage != null) {
                Log.d(TAG, "WebView Version: ${webViewPackage.versionName}")
            } else {
                Log.e(TAG, "WebView provider missing or disabled.")
                Toast.makeText(context, "Please update Afrogebeya App in Play Store.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to verify WebView version", e)
        }
    }
}