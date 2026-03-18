plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.jetbrains.kotlin.android)
    id ("kotlin-parcelize")
    id ("kotlin-kapt")
    id ("dagger.hilt.android.plugin")
    kotlin("kapt")
}

android {
    namespace = "com.tv.inapppurchases"
    compileSdk = 34

    defaultConfig {
        minSdk = 21

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Hilt DI
    implementation ("com.google.dagger:hilt-android:2.50")
    implementation ("androidx.hilt:hilt-navigation-compose:1.1.0")
    implementation ("androidx.hilt:hilt-work:1.1.0")
    kapt ("com.google.dagger:hilt-compiler:2.50")
    implementation ("androidx.work:work-runtime-ktx:2.9.0")

    // OkHttp
    implementation ("com.squareup.okhttp3:okhttp:4.11.0")
    implementation ("com.squareup.okhttp3:okhttp-sse:4.9.3")

    // Retrofit
    val retrofitVersion = "2.9.0"
    api ("com.squareup.retrofit2:retrofit:$retrofitVersion")
    api ("com.squareup.retrofit2:converter-gson:$retrofitVersion")
    api ("com.squareup.okhttp3:logging-interceptor:4.10.0")

    // Data store
    implementation ("androidx.datastore:datastore-preferences:1.0.0")

    // Work manager
    api ("androidx.work:work-runtime-ktx:2.8.1")

    // Amazon new appstore SDK
    implementation ("com.amazon.device:amazon-appstore-sdk:3.0.7")

    implementation ("com.google.guava:guava:31.1-android")
}