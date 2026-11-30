plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.lumaplay"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.lumaplay"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}
dependencies {
    val libs = project.extensions.getByType<VersionCatalogsExtension>().named("libs")
    implementation(libs.findLibrary("androidx-core-ktx").get())
    implementation(libs.findLibrary("androidx-activity-compose").get())
    implementation(libs.findLibrary("androidx-navigation-compose").get())
    implementation(libs.findLibrary("androidx-lifecycle-viewmodel").get())
    implementation(libs.findLibrary("androidx-lifecycle-runtime").get())
    implementation(platform(libs.findLibrary("compose-bom").get()))
    implementation(libs.findLibrary("compose-ui").get())
    implementation(libs.findLibrary("compose-ui-tooling-preview").get())
    implementation(libs.findLibrary("compose-material3").get())
    implementation(libs.findLibrary("compose-material-icons").get())
    implementation(libs.findLibrary("tv-material").get())
    implementation(libs.findLibrary("media3-exoplayer").get())
    implementation(libs.findLibrary("media3-ui-compose").get())
    implementation(libs.findLibrary("media3-datasource-okhttp").get())
    implementation(libs.findLibrary("coil-compose").get())
    implementation(libs.findLibrary("retrofit").get())
    implementation(libs.findLibrary("retrofit-gson").get())
    implementation(libs.findLibrary("okhttp").get())
    implementation(libs.findLibrary("okhttp-logging").get())
    implementation(libs.findLibrary("gson").get())
    implementation(libs.findLibrary("datastore").get())
}