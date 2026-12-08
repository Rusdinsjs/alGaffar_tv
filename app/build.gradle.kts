import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "id.algaffar.jwstv"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.algaffar.jwstv"
        minSdk = 26
        targetSdk = 35
        versionCode = 10
        versionName = "2.2.10-stb"

        val configuredRecoverySecret = (keystoreProps.getProperty("recoveryMasterSecret")
            ?: System.getenv("JWS_RECOVERY_SECRET"))
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "ALGAFFAR-TV-RECOVERY-V1-9F4C2E8A71B0"
        val escapedSecret = configuredRecoverySecret
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("String", "RECOVERY_MASTER_SECRET", "\"$escapedSecret\"")
    }

    signingConfigs {
        if (keystorePropsFile.exists() && keystoreProps.getProperty("storeFile") != null) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val allowDebugReleaseSigning = (findProperty("allowDebugReleaseSigning") as? String)
                ?.equals("true", ignoreCase = true) == true
            val releaseSigning = signingConfigs.findByName("release")
            signingConfig = releaseSigning ?: if (allowDebugReleaseSigning) {
                signingConfigs.getByName("debug")
            } else {
                null
            }
            if (releaseSigning == null && !allowDebugReleaseSigning) {
                gradle.taskGraph.whenReady {
                    val runningReleaseBuild = allTasks.any { task ->
                        task.name.contains("Release") &&
                            (task.name.startsWith("assemble") ||
                                task.name.startsWith("bundle") ||
                                task.name.startsWith("package"))
                    }
                    if (runningReleaseBuild) {
                        throw GradleException(
                            "Release build blocked: keystore.properties is missing or incomplete at " +
                                "${keystorePropsFile.absolutePath}. Configure storeFile/storePassword/keyAlias/keyPassword " +
                                "for production signing, or pass -PallowDebugReleaseSigning=true explicitly for local testing."
                        )
                    }
                }
            }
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
            excludes += "/META-INF/INDEX.LIST"
            excludes += "/META-INF/io.netty.versions.properties"
        }
    }

    applicationVariants.all {
        val variant = this
        variant.outputs
            .map { it as com.android.build.gradle.internal.api.BaseVariantOutputImpl }
            .forEach { output ->
                output.outputFileName = if (variant.buildType.name == "release") {
                    "alGaffar-tv-jws.apk"
                } else {
                    "alGaffar-tv-jws-${variant.buildType.name}.apk"
                }
            }
    }
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.tv.foundation)
    implementation(libs.androidx.tv.material)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.androidx.media3.ui)

    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.cio)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)

    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.adhan)
    implementation(libs.zxing.core)
    implementation(libs.fastexcel.reader)
    implementation(libs.fastexcel.writer)
    implementation(libs.usb.serial)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
