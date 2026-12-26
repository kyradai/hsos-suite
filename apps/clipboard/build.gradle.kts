plugins { id("com.android.application") }
android {
 namespace = "com.hsos.clipboard"
 compileSdk { version = release(37) { minorApiLevel = 1 } }
 defaultConfig { applicationId = "com.hsos.clipboard"; minSdk = 26; targetSdk = 36; versionCode = 1; versionName = "0.1.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies { implementation(project(":android:app-host")) }
