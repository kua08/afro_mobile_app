package com.afrogebeya

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.WebView
import android.widget.ProgressBar
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.afrogebeya.core.location.LocationPermissionHelper
import com.afrogebeya.core.network.NetworkManager
import com.afrogebeya.core.notifications.NotificationPermissionHelper
import com.afrogebeya.core.security.SecurityManager
import com.afrogebeya.core.update.AppUpdateHelper
import com.afrogebeya.ui.webview.BackNavigationManager
import com.afrogebeya.ui.webview.WebViewConfigurator
import com.afrogebeya.ui.webview.WebViewConfigurator.Companion.OFFLINE_URL
import com.afrogebeya.ui.webview.WebViewFileUploadHelper

class MainActivity : AppCompatActivity() {

    private var webView: WebView? = null
    private var progressBar: ProgressBar? = null
    private var swipeRefreshLayout: SwipeRefreshLayout? = null
    private var splashOverlay: View? = null

    private lateinit var networkManager: NetworkManager
    private lateinit var securityManager: SecurityManager
    private lateinit var webViewConfigurator: WebViewConfigurator
    private lateinit var appUpdateHelper: AppUpdateHelper
    private lateinit var notificationPermissionHelper: NotificationPermissionHelper

    companion object {
        private const val TAG = "Afrogebeya"
        private const val HOME_URL = "https://www.afrogebeya.com"
        private const val UPDATE_REQUEST_CODE = 999
        private const val PREFS_NAME = "AfrogebeyaPrefs"
        private const val KEY_LICENSE_ACCEPTED = "LicenseAccepted"
        private var isSplashDismissed = false
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if license was accepted. If not, redirect to OnboardingActivity.
        if (!isLicenseAccepted()) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        try {
            setContentView(R.layout.activity_main)
            configureSystemBars()
            bindViews()

            securityManager = SecurityManager(this)
            networkManager = NetworkManager(this)
            appUpdateHelper = AppUpdateHelper(this, UPDATE_REQUEST_CODE)
            notificationPermissionHelper = NotificationPermissionHelper(this)

            // Request permissions now that onboarding is complete
            if (!notificationPermissionHelper.hasNotificationPermission()) {
                notificationPermissionHelper.requestNotificationPermission()
            }
            if (!LocationPermissionHelper.hasLocationPermission(this)) {
                LocationPermissionHelper.requestLocationPermission(this)
            }

            webViewConfigurator = WebViewConfigurator(
                activity = this,
                webView = webView!!,
                progressBar = progressBar!!,
                swipeRefreshLayout = swipeRefreshLayout!!,
                onPageLoaded = { dismissSplash() },
                onErrorOccurred = { showOfflineState() }
            )

            securityManager.checkDeviceIntegrity()
            securityManager.checkWebViewVersion()
            appUpdateHelper.checkForUpdates(TAG)

            webViewConfigurator.configure()
            BackNavigationManager.setup(this, webView)
            setupNetworkObserver()

            if (networkManager.isOnline()) {
                safeLoadUrl(HOME_URL)
            } else {
                showOfflineState()
            }

        } catch (e: Exception) {
            Log.e(TAG, "Initialization Error", e)
            showOfflineState()
        }
    }

    private fun isLicenseAccepted(): Boolean {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        return prefs.getBoolean(KEY_LICENSE_ACCEPTED, false)
    }

    private fun configureSystemBars() {
        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.show(WindowInsetsCompat.Type.statusBars())
        windowInsetsController.isAppearanceLightStatusBars = true
    }

    private fun bindViews() {
        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        splashOverlay = findViewById(R.id.splashOverlay)
    }

    private fun setupNetworkObserver() {
        networkManager.registerObserver(
            onAvailable = {
                runOnUiThread {
                    if (webView?.url == OFFLINE_URL || webView?.url == null || webView?.url == "about:blank") {
                        safeLoadUrl(HOME_URL)
                    }
                }
            },
            onLost = {
                runOnUiThread { showOfflineState() }
            }
        )
    }

    private fun dismissSplash() {
        if (isSplashDismissed) return
        isSplashDismissed = true

        runOnUiThread {
            splashOverlay?.animate()
                ?.alpha(0f)
                ?.setDuration(400)
                ?.withEndAction {
                    splashOverlay?.visibility = View.GONE
                }
        }
    }

    private fun safeLoadUrl(url: String) {
        try {
            webView?.loadUrl(url)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load URL: $url", e)
            showOfflineState()
        }
    }

    private fun showOfflineState() {
        runOnUiThread {
            splashOverlay?.visibility = View.GONE
            swipeRefreshLayout?.isRefreshing = false
            swipeRefreshLayout?.isEnabled = true
            safeLoadUrl(OFFLINE_URL)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        networkManager.unregisterObserver()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == WebViewFileUploadHelper.FILE_CHOOSER_REQUEST_CODE) {
            webViewConfigurator.fileUploadHelper.handleActivityResult(resultCode, data)
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NotificationPermissionHelper.NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Notification permission granted.")
            } else {
                Log.w(TAG, "Notification permission denied.")
            }
        }
    }
}