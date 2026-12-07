plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.buddycare"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.buddycare"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    lint {
        abortOnError = false
        htmlReport = true
        xmlReport = true
        sarifReport = true
        disable += setOf("Overdraw")
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}