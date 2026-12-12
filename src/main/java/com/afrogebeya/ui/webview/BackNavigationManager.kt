package com.afrogebeya.ui.webview

import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import android.webkit.WebView
import com.afrogebeya.ui.webview.WebViewConfigurator.Companion.OFFLINE_URL

object BackNavigationManager {
    fun setup(activity: ComponentActivity, webView: WebView?) {
        activity.onBackPressedDispatcher.addCallback(activity, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView != null && webView.canGoBack() && webView.url != OFFLINE_URL) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    activity.onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }
}