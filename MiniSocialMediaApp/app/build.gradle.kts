plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.minisocialmediaapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.minisocialmediaapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    // Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))

    // 1. Firebase Authentication
    implementation("com.google.firebase:firebase-auth")

    // 2. Cloud Firestore (للمنشورات وبيانات البروفايل)
    implementation("com.google.firebase:firebase-firestore")

    // 3. Firebase Realtime Database (للشات الفوري)
    implementation("com.google.firebase:firebase-database")

    // 4. Firebase Storage (لرفع صور البروفايل)
    implementation("com.google.firebase:firebase-storage")
}