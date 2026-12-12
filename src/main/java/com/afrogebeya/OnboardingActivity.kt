package com.afrogebeya

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class OnboardingActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NAME = "AfrogebeyaPrefs"
        private const val KEY_LICENSE_ACCEPTED = "LicenseAccepted"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (isLicenseAccepted()) {
            navigateToMain()
            return
        }

        setContentView(R.layout.activity_onboarding)

        val tvLicenseContent = findViewById<TextView>(R.id.tvLicenseContent)
        val cbAcceptLicense = findViewById<CheckBox>(R.id.cbAcceptLicense)
        val btnAgreeContinue = findViewById<Button>(R.id.btnAgreeContinue)

        // Load the independent license file text
        tvLicenseContent.text = loadLicenseFromAssets()

        cbAcceptLicense.setOnCheckedChangeListener { _, isChecked ->
            btnAgreeContinue.isEnabled = isChecked
            if (isChecked) {
                btnAgreeContinue.backgroundTintList = getColorStateList(android.R.color.holo_blue_dark)
            } else {
                btnAgreeContinue.backgroundTintList = getColorStateList(android.R.color.darker_gray)
            }
        }

        btnAgreeContinue.setOnClickListener {
            setLicenseAccepted(true)
            navigateToMain()
        }
    }

    private fun loadLicenseFromAssets(): String {
        return try {
            val inputStream = assets.open("license_agreement.txt")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val stringBuilder = StringBuilder()
            var line: String? = reader.readLine()
            while (line != null) {
                stringBuilder.append(line).append("\n")
                line = reader.readLine()
            }
            reader.close()
            stringBuilder.toString().trim()
        } catch (e: Exception) {
            "Error loading license agreement. Please check terms of service online at www.afrogebeya.com."
        }
    }

    private fun isLicenseAccepted(): Boolean {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        return prefs.getBoolean(KEY_LICENSE_ACCEPTED, false)
    }

    private fun setLicenseAccepted(accepted: Boolean) {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_LICENSE_ACCEPTED, accepted).apply()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}