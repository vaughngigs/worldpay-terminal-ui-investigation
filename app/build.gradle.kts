plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.worldpay_terminal_ui_test"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.worldpay_terminal_ui_test"
        minSdk = 29
        targetSdk = 31
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt"
            )
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Required for Terminal UI SDK
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")

    // Terminal UI AAR libraries
    implementation(files("libs/terminalui-release.aar"))
    implementation(files("libs/retail-types-release-22.01.06.01-0010.aar"))
    implementation(files("libs/ux-server-release-22.01.06.01-0010.aar"))
    implementation(files("libs/triposmobilesdk-release.aar"))
    implementation(files("libs/roamreaderunifiedapi-2.5.3.100-release.aar"))
    implementation(files("libs/rba_sdk.aar"))
    implementation(files("libs/PclServiceLib_2.21.02.aar"))
    implementation(files("libs/PclUtilities_2.21.02.aar"))
    implementation(files("libs/iPclBridge.aar"))

    // Apache Log4j dependencies required by triPOS SDK
    implementation("org.apache.logging.log4j:log4j-api:2.20.0")
    implementation("org.apache.logging.log4j:log4j-core:2.20.0")

    // Dagger dependency injection required by triPOS SDK
    implementation("com.google.dagger:dagger:2.48")
    annotationProcessor("com.google.dagger:dagger-compiler:2.48")

    // Apache Commons Lang3 required by triPOS SDK
    implementation("org.apache.commons:commons-lang3:3.13.0")

    // Simple XML framework required by triPOS SDK
    implementation("org.simpleframework:simple-xml:2.7.1")

    // Realm Java database required by triPOS SDK for store and forward
    implementation("io.realm:realm-android-library:10.15.1")

    // AndroidX WorkManager required by triPOS SDK
    // Version 2.7.1 supports Android S+ (API 31) PendingIntent requirements
    implementation("androidx.work:work-runtime-ktx:2.7.1")

    // Multidex support
    implementation("androidx.multidex:multidex:2.0.1")


    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}