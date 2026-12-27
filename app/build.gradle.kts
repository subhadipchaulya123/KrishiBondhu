plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}

val translationUrl = project.findProperty("TRANSLATION_API_BASE_URL") as String? ?: ""
val aiUrl = project.findProperty("AI_API_BASE_URL") as String? ?: ""

android {
    namespace = "in.krishibondhu.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "in.krishibondhu.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.1"
        buildConfigField("String", "AI_API_BASE_URL", "\"$aiUrl\"")
        buildConfigField("String", "TRANSLATION_API_BASE_URL", "\"$translationUrl\"")
        buildConfigField("String", "CLOUDINARY_CLOUD_NAME", "\"x2xtnnnm\"")
        buildConfigField("String", "CLOUDINARY_UPLOAD_PRESET", "\"krishibondhu_upload\"")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.android.gms:play-services-auth:21.3.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
