plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.momomimi.calendar2027"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.momomimi.calendar2027"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0"
    }
    signingConfigs {\n        create("release") {\n            val storePath = providers.gradleProperty("RELEASE_STORE_FILE").orNull\n            val storePass = providers.gradleProperty("RELEASE_STORE_PASSWORD").orNull\n            val alias = providers.gradleProperty("RELEASE_KEY_ALIAS").orNull\n            val keyPass = providers.gradleProperty("RELEASE_KEY_PASSWORD").orNull\n            if (!storePath.isNullOrBlank() && !storePass.isNullOrBlank() && !alias.isNullOrBlank() && !keyPass.isNullOrBlank()) {\n                storeFile = file(storePath)\n                storePassword = storePass\n                keyAlias = alias\n                keyPassword = keyPass\n            }\n        }\n    }\n    buildTypes {\n        getByName("release") {\n            signingConfig = signingConfigs.getByName("release")\n            isMinifyEnabled = false\n        }\n    }\n    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
