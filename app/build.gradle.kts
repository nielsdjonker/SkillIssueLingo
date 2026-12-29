plugins {
    id("com.android.application")
}

android {
    namespace = "com.skillissuelingo.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.skillissuelingo.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Fully native app (platform Android views only, no WebView,
    // no external dependencies). Curriculum lives in Curriculum.java.
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
