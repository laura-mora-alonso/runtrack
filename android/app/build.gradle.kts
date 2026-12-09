plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "es.lauramora.runtrack"
    compileSdk = 34
    defaultConfig {
        applicationId = "es.lauramora.runtrack"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { testImplementation("junit:junit:4.13.2") }
