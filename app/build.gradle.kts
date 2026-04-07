plugins {
    alias(libs.plugins.android.application)

    alias(libs.plugins.kotlin.compose)
    // Sửa dòng id này cho đúng
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.baigiuaki"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.baigiuaki"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    dependencies {
        // Firebase
        implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
        implementation("com.google.firebase:firebase-firestore-ktx")
        implementation("com.google.firebase:firebase-storage-ktx")
        implementation("com.google.firebase:firebase-auth-ktx")

        // Jetpack Compose Navigation
        implementation("androidx.navigation:navigation-compose:2.7.6")

        // Coil (Để hiển thị ảnh từ URL của Firebase)
        implementation("io.coil-kt:coil-compose:2.5.0")
        implementation("androidx.compose.material3:material3:1.2.0")
        implementation("androidx.compose.ui:ui:1.6.1")
    }
}