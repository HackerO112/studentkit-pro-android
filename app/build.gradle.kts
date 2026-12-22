plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releaseStoreFile = System.getenv("ZITE_KEYSTORE")?.takeIf { it.isNotBlank() } ?: "keystore/studentkit-release.jks"
val releaseStorePassword = System.getenv("ZITE_STORE_PASSWORD")
val releaseKeyAlias = System.getenv("ZITE_KEY_ALIAS")?.takeIf { it.isNotBlank() } ?: "studentkit_key"
val releaseKeyPassword = System.getenv("ZITE_KEY_PASSWORD")
val hasReleaseSigningCredentials = !releaseStorePassword.isNullOrBlank() || !releaseKeyPassword.isNullOrBlank()
val releaseSigningConfigured = !releaseStorePassword.isNullOrBlank() && !releaseKeyPassword.isNullOrBlank()

if (hasReleaseSigningCredentials && !releaseSigningConfigured) {
    throw GradleException("Set both ZITE_STORE_PASSWORD and ZITE_KEY_PASSWORD to sign a release")
}
if (releaseSigningConfigured && !project.file(releaseStoreFile).isFile) {
    throw GradleException("ZITE_KEYSTORE does not point to an existing file")
}

android {
    namespace = "org.studentkit.proplus"
    compileSdk = 36

    defaultConfig {
        applicationId = "org.studentkit.proplus"
        minSdk = 26
        targetSdk = 36
        versionCode = 4
        versionName = "1.1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        resourceConfigurations += listOf("en", "hi")
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = releaseStorePassword!!
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword!!
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            isDebuggable = true
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi"
        )
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    androidResources {
        // Keep .mjs, .js, .wasm, .json uncompressed or readable cleanly by AssetManager
        noCompress += listOf("mjs", "wasm", "tflite")
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.profileinstaller:profileinstaller:1.4.0")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("androidx.navigation:navigation-compose:2.8.3")

    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")

    testImplementation("junit:junit:4.13.2")
}
