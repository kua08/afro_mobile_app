package com.afrogebeya.ui.webview

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.view.View
import android.webkit.GeolocationPermissions
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.afrogebeya.BuildConfig
import com.afrogebeya.core.security.WebViewDeepLinkHelper

class WebViewConfigurator(
    private val activity: Activity,
    private val webView: WebView,
    private val progressBar: ProgressBar,
    private val swipeRefreshLayout: SwipeRefreshLayout,
    private val onPageLoaded: () -> Unit,
    private val onErrorOccurred: () -> Unit
) {
    companion object {
        private const val TAG = "WebViewConfigurator"
        const val OFFLINE_URL = "file:///android_asset/offline.html"
    }

    val fileUploadHelper = WebViewFileUploadHelper(activity)
    private val deepLinkHelper = WebViewDeepLinkHelper()

    @SuppressLint("SetJavaScriptEnabled")
    fun configure() {
        try {
            WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

            // Setup Pull-to-Refresh color scheme
            swipeRefreshLayout.setColorSchemeColors(
                activity.getColor(android.R.color.holo_blue_dark),
                activity.getColor(android.R.color.holo_green_dark)
            )

            // Pull-to-refresh is only active when viewing the offline fallback screen
            swipeRefreshLayout.isEnabled = (webView.url == OFFLINE_URL)

            swipeRefreshLayout.setOnRefreshListener {
                progressBar.visibility = View.GONE
                if (webView.url == OFFLINE_URL) {
                    webView.loadUrl("https://www.afrogebeya.com")
                } else {
                    swipeRefreshLayout.isRefreshing = false
                }
            }

            webView.apply {
                isNestedScrollingEnabled = true
                isVerticalScrollBarEnabled = true
                isHorizontalScrollBarEnabled = false
                setLayerType(View.LAYER_TYPE_HARDWARE, null)

                val webSettings = settings
                webSettings.javaScriptEnabled = true
                webSettings.domStorageEnabled = true
                webSettings.allowFileAccess = true
                webSettings.cacheMode = WebSettings.LOAD_DEFAULT
                webSettings.userAgentString = "Mozilla/5.0... AfrogebeyaApp/1.0"

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        progressBar.progress = newProgress

                        if (newProgress < 100) {
                            if (!swipeRefreshLayout.isRefreshing && view?.url != OFFLINE_URL) {
                                progressBar.visibility = View.VISIBLE
                            }
                        } else {
                            progressBar.visibility = View.GONE
                            swipeRefreshLayout.isRefreshing = false

                            if (view?.url != OFFLINE_URL) {
                                onPageLoaded()
                            }
                        }
                    }

                    override fun onShowFileChooser(
                        webView: WebView?,
                        filePathCallback: ValueCallback<Array<Uri>>?,
                        fileChooserParams: FileChooserParams?
                    ): Boolean {
                        return fileUploadHelper.handleShowFileChooser(filePathCallback)
                    }

                    override fun onGeolocationPermissionsShowPrompt(
                        origin: String?,
                        callback: GeolocationPermissions.Callback?
                    ) {
                        if (webView.url == OFFLINE_URL) {
                            callback?.invoke(origin, false, false)
                        } else {
                            callback?.invoke(origin, true, false)
                        }
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        // Disable pull-to-refresh while browsing online content normally
                        swipeRefreshLayout.isEnabled = (url == OFFLINE_URL)

                        if (url != OFFLINE_URL && !swipeRefreshLayout.isRefreshing) {
                            progressBar.visibility = View.VISIBLE
                            progressBar.progress = 0
                        }
                    }

                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        return deepLinkHelper.shouldOverrideUrlLoading(view, request?.url.toString())
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        progressBar.visibility = View.GONE
                        swipeRefreshLayout.isRefreshing = false

                        // Ensure pull-to-refresh is strictly disabled when online
                        swipeRefreshLayout.isEnabled = (url == OFFLINE_URL)

                        if (url != OFFLINE_URL) {
                            onPageLoaded()
                        }
                    }

                    override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                        super.onReceivedError(view, request, error)
                        if (request?.isForMainFrame == true) {
                            progressBar.visibility = View.GONE
                            swipeRefreshLayout.isRefreshing = false
                            // Enable pull-to-refresh only when error/offline state occurs so users can retry
                            swipeRefreshLayout.isEnabled = true
                            onErrorOccurred()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "WebView Setup Error", e)
        }
    }
}