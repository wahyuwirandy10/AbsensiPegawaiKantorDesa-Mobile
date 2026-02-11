plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.absensipegawaikantordesa"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.absensipegawaikantordesa"
        minSdk = 26
        targetSdk = 35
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

}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Tambahan langsung (manual)
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Room
    implementation("androidx.room:room-runtime:2.5.2")
    annotationProcessor("androidx.room:room-compiler:2.5.2")

    // QR Code ZXing
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // Lokasi
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // Volley untuk koneksi API
    implementation("com.android.volley:volley:1.2.1")

    implementation ("com.google.android.material:material:1.12.0")

    implementation ("com.squareup.okhttp3:okhttp:4.12.0")

    implementation ("com.itextpdf:itext7-core:7.2.2")

}
