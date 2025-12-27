plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.chuoc_do"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.chuoc_do"
        minSdk = 24 // minSdk 24 cần desugaring cho java.time
        targetSdk = 34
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
        isCoreLibraryDesugaringEnabled = true // <-- Cú pháp Kotlin DSL (property)
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // <-- Cú pháp Kotlin DSL (function call)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.3") // Hoặc phiên bản mới nhất nếu có

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}