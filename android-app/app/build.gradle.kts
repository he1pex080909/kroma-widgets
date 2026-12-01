/*
 * KROMA Widgets Studio — Android Build Configuration
 * Digital Signature: created by he1pex
 */
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val he1pexKeystoreFile = rootProject.file("keystore/he1pex-release.jks")

android {
    namespace = "app.kroma.widgets"
    compileSdk = 34

    defaultConfig {
        applicationId = "app.kroma.widgets"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        // Compiled into app.kroma.widgets.BuildConfig bytecode (invisible in UI)
        buildConfigField("String", "CREATED_BY", "\"by he1pex\"")
        buildConfigField("String", "DIGITAL_SIGNATURE_DN", "\"CN=by he1pex, OU=he1pex Studio, O=created by he1pex\"")

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        if (he1pexKeystoreFile.exists()) {
            create("he1pexRelease") {
                storeFile = he1pexKeystoreFile
                storePassword = System.getenv("KROMA_KEYSTORE_PASSWORD") ?: "he1pex2026"
                keyAlias = System.getenv("KROMA_KEY_ALIAS") ?: "he1pex"
                keyPassword = System.getenv("KROMA_KEY_PASSWORD") ?: "he1pex2026"
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            if (he1pexKeystoreFile.exists()) {
                signingConfig = signingConfigs.getByName("he1pexRelease")
            }
        }
        release {
            isMinifyEnabled = false
            signingConfig = if (he1pexKeystoreFile.exists()) {
                signingConfigs.getByName("he1pexRelease")
            } else {
                signingConfigs.getByName("debug")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.11"
    }

    lint {
        checkReleaseBuilds = false
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.04.01")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
}
