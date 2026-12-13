plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.serialization")
}
android {
    namespace = "mx.ipn.escom.p9.mobile"
    compileSdk = 36
    defaultConfig {
        applicationId = "mx.ipn.escom.p9.mobile"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures { buildConfig = true }
}
dependencies {
    implementation(project(":shared"))
}
