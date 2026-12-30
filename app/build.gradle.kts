plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.simbridge"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.simbridge"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.3.0-prototype"
        buildConfigField("String", "DEFAULT_ROLE", "\"GATEWAY\"")
    }
    flavorDimensions += "deviceRole"
    productFlavors {
        create("gateway") {
            dimension = "deviceRole"
            applicationId = "com.simbridge.gateway"
            buildConfigField("String", "DEFAULT_ROLE", "\"GATEWAY\"")
            resValue("string", "app_name", "SIM Bridge Gateway")
        }
        create("client") {
            dimension = "deviceRole"
            applicationId = "com.simbridge.client"
            buildConfigField("String", "DEFAULT_ROLE", "\"CLIENT\"")
            resValue("string", "app_name", "SIM Bridge Client")
        }
    }
    buildFeatures { buildConfig = true }
}
dependencies {
    implementation("com.google.android.gms:play-services-nearby:19.3.0")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
}
