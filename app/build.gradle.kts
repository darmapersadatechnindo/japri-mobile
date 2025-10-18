plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    kotlin("kapt")
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.versi05.japripay"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.versi05.japripay"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "BASE_URL", "\"${project.properties["BASE_URL"] ?: ""}\"")
        buildConfigField("String", "API_KEY", "\"${project.properties["API_KEY"] ?: ""}\"")
        buildConfigField("String", "ORIGIN", "\"${project.properties["ORIGIN"] ?: ""}\"")
        buildConfigField("String", "USER_AGENT", "\"${project.properties["USER_AGENT"] ?: ""}\"")
        buildConfigField("String", "HOST_URL", "\"${project.properties["HOST_URL"] ?: ""}\"")
        buildConfigField("String", "SECRET_KEY", "\"${project.properties["SECRET_KEY"] ?: ""}\"")
        buildConfigField("String", "URL_ONGKIR", "\"${project.properties["URL_ONGKIR"] ?: ""}\"")
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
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
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}
dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.legacy.support.v4)
    implementation(libs.androidx.recyclerview)
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Volley
    implementation(libs.volley)
    //glide
    implementation(libs.glide)
    implementation (libs.glide.transformations)
    //noinspection KaptUsageInsteadOfKsp
    kapt(libs.compiler)
    //ccp
    //ccp
    implementation(libs.ccp)
    //shimmer
    implementation(libs.shimmer)
    implementation(libs.shimmer.recyclerview.x)
    //circle image
    implementation(libs.circleimageview)
    //otpView
    implementation (libs.otpview)
    //
    implementation(libs.androidx.lifecycle.process)
    //cloudinary
    implementation(libs.cloudinary.android)
    //location
    implementation(libs.play.services.location)
    //video
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    //supabase
    implementation(platform("io.github.jan-tennert.supabase:bom:3.2.2"))
    implementation("io.github.jan-tennert.supabase:postgrest-kt")
    implementation("io.github.jan-tennert.supabase:realtime-kt")
    implementation("io.ktor:ktor-client-okhttp:3.2.2")
    implementation("io.ktor:ktor-client-websockets:3.2.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    //refresh
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("org.slf4j:slf4j-simple:2.0.17")
    implementation("androidx.biometric:biometric:1.2.0-alpha05")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
}