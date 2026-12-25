import java.io.File
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releasePropsFile = listOf(
    File(System.getProperty("user.home"), ".android/gtask-release.properties"),
    rootProject.file("keystore.properties")
).firstOrNull { it.exists() }

val releaseProps = Properties().apply {
    releasePropsFile?.inputStream()?.use { load(it) }
}

val releaseStoreFilePath: String? =
    System.getenv("GTASK_STORE_FILE")?.takeIf { it.isNotBlank() }
        ?: releaseProps.getProperty("storeFile")?.takeIf { it.isNotBlank() }
val releaseStorePass: String? =
    System.getenv("GTASK_STORE_PASSWORD")?.takeIf { it.isNotBlank() }
        ?: releaseProps.getProperty("storePassword")?.takeIf { it.isNotBlank() }
val releaseKeyAlias: String? =
    System.getenv("GTASK_KEY_ALIAS")?.takeIf { it.isNotBlank() }
        ?: releaseProps.getProperty("keyAlias")?.takeIf { it.isNotBlank() }
val releaseKeyPass: String? =
    System.getenv("GTASK_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
        ?: releaseProps.getProperty("keyPassword")?.takeIf { it.isNotBlank() }
val hasDedicatedReleaseKeystore =
    !releaseStoreFilePath.isNullOrBlank() &&
        File(releaseStoreFilePath).exists() &&
        !releaseStorePass.isNullOrBlank() &&
        !releaseKeyAlias.isNullOrBlank() &&
        !releaseKeyPass.isNullOrBlank()

android {
    namespace = "com.arc.app"
    compileSdk = 37
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.arc.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 34
        versionName = "2.22"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        if (hasDedicatedReleaseKeystore) {
            create("release") {
                storeFile = File(releaseStoreFilePath!!)
                storePassword = releaseStorePass
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPass
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug").apply {
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            signingConfig = if (hasDedicatedReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug").apply {
                    enableV1Signing = true
                    enableV2Signing = true
                    enableV3Signing = true
                }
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

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "org/bouncycastle/pqc/**",
                "org/bouncycastle/x509/**",
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*"
            )
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.02.01")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.work:work-runtime-ktx:2.10.1")
    implementation("com.tom-roush:pdfbox-android:2.0.27.0") {
        exclude(group = "org.bouncycastle", module = "bcpkix-jdk15on")
        exclude(group = "org.bouncycastle", module = "bcprov-jdk15on")
    }

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
