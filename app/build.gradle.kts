plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.zaatar.researchbank"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zaatar.researchbank"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    flavorDimensions += "security"
    productFlavors {
        create("vulnerable") {
            dimension = "security"
            applicationIdSuffix = ".vulnerable"
            versionNameSuffix = "-vulnerable"
            buildConfigField("String", "SECURITY_MODE", "\"vulnerable\"")
            manifestPlaceholders["isDebuggable"] = "true"
            manifestPlaceholders["allowBackup"] = "true"
        }
        create("secure") {
            dimension = "security"
            applicationIdSuffix = ".secure"
            versionNameSuffix = "-secure"
            buildConfigField("String", "SECURITY_MODE", "\"secure\"")
            manifestPlaceholders["isDebuggable"] = "false"
            manifestPlaceholders["allowBackup"] = "false"
        }
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
        }
        getByName("release") {
            isMinifyEnabled = false
            // Research-only lab certificate. Never use this for a real financial product.
            signingConfig = signingConfigs.getByName("debug")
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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.06.00"))
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.1")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
