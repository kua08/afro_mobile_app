package com.afrogebeya.core.security // or com.afrogebeya.ui.webview

import android.content.Intent
import android.net.Uri
import android.webkit.WebView

class WebViewDeepLinkHelper {

    companion object {
        private const val TRUSTED_DOMAIN = "www.afrogebeya.com"
        private const val TRUSTED_DOMAIN1 = "afrogebeya.com"
        private const val ALT_TRUSTED_DOMAIN = "seller.afrogebeya.com"
        private const val ALT_TRUSTED_DOMAIN1 = "auth.afrogebeya.com"
    }

    /**
     * Evaluates whether a URL should be loaded inside the WebView or dispatched
     * as an external Intent (e.g., payment gateways like Chapa/Telebirr, external links).
     *
     * @return true if the URL was intercepted and handled externally, false to keep in WebView.
     */
    fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
        if (url == null) return false

        val uri = Uri.parse(url)
        val host = uri.host

        // Check if the URL belongs to your trusted e-commerce domain
        if (host == TRUSTED_DOMAIN || host == TRUSTED_DOMAIN1 || host == ALT_TRUSTED_DOMAIN || host ==ALT_TRUSTED_DOMAIN1) {
            // Keep navigation inside the WebView
            return false
        }

        // For external links (payment apps, deep links, social shares), launch safely
        try {
            val context = view?.context ?: return false
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
            return true
        } catch (e: Exception) {
            // Fallback if no app handles the intent
            return false
        }
    }
}