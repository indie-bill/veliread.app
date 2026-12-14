plugins {
    alias(libs.plugins.androidLibrary)
}

android {
    namespace = "mobi.librera.libdepro"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.jvmTarget.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.jvmTarget.get())
    }
}

dependencies {
    // Slimmed for 100% local, zero-account VeliRead: keep only Google Play native In-App Review
    api(libs.review)
}
