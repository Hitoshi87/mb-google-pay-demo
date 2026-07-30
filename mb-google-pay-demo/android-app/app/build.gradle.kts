plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.mbgooglepaydemo"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.mbgooglepaydemo"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0-test"

        // Android Emulator -> backend đang chạy trên máy tính.
        // Với điện thoại thật, thay bằng IP LAN của máy tính, ví dụ http://192.168.1.10:5050
        buildConfigField("String", "BACKEND_BASE_URL", "\"http://10.0.2.2:5050\"")
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.12.0")

    // Không còn phụ thuộc Google Play Services / Wallet API.
    // Bản này mô phỏng token bằng mock, chạy được trên thiết bị không có GMS
    // (ví dụ HarmonyOS nội địa không cài Google Play Services).
}
