package com.afrogebeya.ui.webview

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.webkit.ValueCallback
import android.widget.Toast

class WebViewFileUploadHelper(private val activity: Activity) {

    companion object {
        const val FILE_CHOOSER_REQUEST_CODE = 1001
    }

    private var filePathCallback: ValueCallback<Array<Uri>>? = null

    /**
     * Handles the file chooser request triggered by the WebChromeClient.
     */
    fun handleShowFileChooser(filePathCallback: ValueCallback<Array<Uri>>?): Boolean {
        this.filePathCallback?.onReceiveValue(null)
        this.filePathCallback = filePathCallback

        val contentIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*" // Change to specific MIME types if needed (e.g., "image/*")
        }

        val chooserIntent = Intent.createChooser(contentIntent, "Select File")

        try {
            activity.startActivityForResult(chooserIntent, FILE_CHOOSER_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            this.filePathCallback = null
            Toast.makeText(activity, "Cannot open file chooser", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    /**
     * Processes the result from MainActivity's onActivityResult and passes it back to the WebView.
     */
    fun handleActivityResult(resultCode: Int, data: Intent?) {
        if (filePathCallback == null) return

        val results = if (resultCode == Activity.RESULT_OK && data != null) {
            val dataString = data.dataString
            if (dataString != null) {
                arrayOf(Uri.parse(dataString))
            } else {
                data.clipData?.let { clipData ->
                    Array(clipData.itemCount) { i -> clipData.getItemAt(i).uri }
                }
            }
        } else {
            null
        }

        filePathCallback?.onReceiveValue(results)
        filePathCallback = null
    }
}