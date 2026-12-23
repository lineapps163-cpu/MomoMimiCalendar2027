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
    signingConfigs {
        create("release") {
            val storePath = providers.gradleProperty("RELEASE_STORE_FILE").orNull
            val storePass = providers.gradleProperty("RELEASE_STORE_PASSWORD").orNull
            val alias = providers.gradleProperty("RELEASE_KEY_ALIAS").orNull
            val keyPass = providers.gradleProperty("RELEASE_KEY_PASSWORD").orNull
            if (!storePath.isNullOrBlank() && !storePass.isNullOrBlank() && !alias.isNullOrBlank() && !keyPass.isNullOrBlank()) {
                storeFile = file(storePath)
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
            }
        }
    }
    buildTypes {
        getByName("release") {
            // Release builds are signed only when all signing properties are supplied.
            // Without them, Gradle produces an unsigned QA build, never a publishable release.
            val signingReady = !providers.gradleProperty("RELEASE_STORE_FILE").orNull.isNullOrBlank() &&
                !providers.gradleProperty("RELEASE_STORE_PASSWORD").orNull.isNullOrBlank() &&
                !providers.gradleProperty("RELEASE_KEY_ALIAS").orNull.isNullOrBlank() &&
                !providers.gradleProperty("RELEASE_KEY_PASSWORD").orNull.isNullOrBlank()
            if (signingReady) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }
    buildFeatures { compose = true }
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
