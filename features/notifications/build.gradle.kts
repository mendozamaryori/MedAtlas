plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.medatlas.features.notifications"
    compileSdk { version = release(36) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 29 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.androidx.work.runtime)
    implementation(libs.kotlinx.coroutines.android)
}
