plugins {
    id("com.android.application")
}

android {
    enableKotlin = false
    namespace = "com.example.bvtnviewweb"
    // GeckoView 162 yêu cầu compile với Android API 37.2
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.example.bvtnviewweb"
        // GeckoView không hỗ trợ Android quá cũ; box X96 chạy Android 11 (API 30)
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "2.0-gecko"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Chỉ đóng gói thư viện native cho chip ARM (box TV) để APK nhỏ hơn.
        // Bỏ x86/x86_64 => giảm ~1/2 dung lượng.
        ndk {
            abiFilters.addAll(listOf("arm64-v8a", "armeabi-v7a"))
        }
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Engine Firefox nhúng vào app – thay cho WebView hệ thống (bản 83 trên box quá cũ).
    // "+" = lấy bản phát hành mới nhất. Sau khi build được, nên ghi cố định số phiên bản
    // (xem trong External Libraries của Android Studio) để các lần build sau giống nhau.
    implementation("org.mozilla.geckoview:geckoview:162.0.20261204170453")

    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.8.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
