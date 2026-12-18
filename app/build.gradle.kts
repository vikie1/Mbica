import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.vikie1.github.mbica"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "io.vikie1.github.mbica"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "0.0.1"

        //load the values from .properties files
        val properties = Properties()
        val keystoreFile = project.rootProject.file("secrets.properties")
        properties.load(keystoreFile.inputStream())
        buildConfigField(
            "String",
            "CLOUDINARY_API_KEY",
            "\"${properties.getProperty("CLOUDINARY_API_KEY")}\""
        )
        buildConfigField(
            "String",
            "CLOUDINARY_API_SECRET",
            "\"${properties.getProperty("CLOUDINARY_API_SECRET")}\""
        )
        buildConfigField(
            "String",
            "CLOUDINARY_NAME",
            "\"${properties.getProperty("CLOUDINARY_NAME")}\""
        )
        buildConfigField(
            "String",
            "CLOUDINARY_UPLOAD_PRESET",
            "\"${properties.getProperty("CLOUDINARY_MBICA_UPLOADS")}\""
        )
        buildConfigField(
            "String",
            "CLOUDINARY_URL",
            "\"cloudinary://${properties.getProperty("CLOUDINARY_API_KEY")}" +
                    ":${properties.getProperty("CLOUDINARY_API_SECRET")}" +
                    "@${properties.getProperty("CLOUDINARY_NAME")}\""
        )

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
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.runtime)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.androidx.lifecycle.runtime.navigation)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.material3.adaptive)
    implementation(libs.androidx.material3.adaptive.layout)
    implementation(libs.androidx.material3.adaptive.navigation)
    implementation(libs.androidx.material3.adaptive.navigation.suite)
    implementation(libs.cloudinary)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}