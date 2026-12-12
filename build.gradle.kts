plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.afrogebeya"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }

        buildFeatures {
            buildConfig = true // <-- Add this line
        }
    }

    defaultConfig {
        applicationId = "com.afrogebeya"
        minSdk = 24
        targetSdk = 36
        versionCode = 4
        versionName = "1.0.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Root detection library
    implementation("com.scottyab:rootbeer-lib:0.1.1")
    // Google Play In-App Updates
    implementation(libs.app.update)
    implementation("com.google.android.play:app-update-ktx:2.1.0")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.swiperefreshlayout)
}
