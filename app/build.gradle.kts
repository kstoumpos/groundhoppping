import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Maps SDK key and the WordPress API base URL live only in local.properties
// (gitignored, never committed).
// Maps key: get one from https://console.cloud.google.com/ (enable "Maps SDK for
// Android"), then add "MAPS_API_KEY=<your key>" to local.properties.
// API base URL: defaults to the live site, https://groundhopping.gr. Override with
// "API_BASE_URL=..." in local.properties to point at a local dev install instead (e.g.
// http://groundhopping.local, or a LAN IP if mDNS resolution doesn't work from the
// device/emulator you're testing with -- it has real gaps: excluded over VPN or mobile
// data, not backported to Android 10/11, and unsupported on an emulator's virtual network).
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}
val mapsApiKey: String = localProperties.getProperty("MAPS_API_KEY", "")
val apiBaseUrl: String = localProperties.getProperty("API_BASE_URL", "https://groundhopping.gr")

android {
    namespace = "gr.groundhoppping.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "gr.groundhoppping.app"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["mapsApiKey"] = mapsApiKey
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        // Exposed to Java too (not just the manifest meta-data) so the app can detect at
        // runtime that no key was ever set and say so clearly, instead of just showing a
        // blank map with no indication why.
        buildConfigField("boolean", "HAS_MAPS_API_KEY", if (mapsApiKey.isNotBlank()) "true" else "false")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.viewpager2)
    implementation(libs.recyclerview)
    implementation(libs.play.services.maps)
    implementation(libs.swiperefreshlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation(libs.swiperefreshlayout.v120)
}