plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.medatlas.core.di"
    compileSdk { version = release(36) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 29 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":features:authentication"))
    implementation(project(":features:anatomy"))
    implementation(project(":features:courses"))
    implementation(project(":features:chat"))
    implementation(project(":features:profile"))
    implementation(project(":features:quiz"))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
}
