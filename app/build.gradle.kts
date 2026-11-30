import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Maps SDK key and the WordPress API base URL live only in local.properties
// (gitignored, never committed).
// Maps key: get one from https://console.cloud.google.com/ (enable "Maps SDK for
// Android"), then add "MAPS_API_KEY=<your key>" to local.properties.
// API base URL: defaults to http://groundhopping.local, but Android's mDNS (.local)
// resolution has real gaps — it's excluded over VPN or mobile data, isn't backported to
// Android 10/11, and doesn't work from an emulator's virtual network at all. If the app
// can't reach the site, find the WordPress host's actual LAN IP (e.g. "ipconfig getifaddr
// en0" on the Mac running it) and add "API_BASE_URL=http://192.168.x.x" to local.properties.
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}
val mapsApiKey: String = localProperties.getProperty("MAPS_API_KEY", "")
val apiBaseUrl: String = localProperties.getProperty("API_BASE_URL", "http://groundhopping.local")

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