plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)

    alias(libs.plugins.serialization)
}

android {
    namespace = "app.gdt.csgocaseopeningsim"

    defaultConfig {
        applicationId = "app.gdt.csgocaseopeningsim"

        versionCode = 1
        versionName = "1.0.0"

        minSdk = 24
        targetSdk = 37
    }

    compileSdk { version = release(37) }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildTypes {
        release {
            optimization {
                enable = true

                packageScope =
                    setOf(
                        "androidx.**",

                        "kotlin.**",
                        "kotlinx.**"
                    )
            }
        }
    }
}

dependencies {
    implementation("androidx.paging:paging-compose:3.3.2") // Check for latest 3.x version

    implementation(libs.kotlinx.collections.immutable)

    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.coil.compose)
    implementation(libs.coil.network)

    implementation(libs.google.material)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.appcompat)

    implementation(libs.favre.bcrypt)
    implementation(libs.serialization.json)

    implementation(libs.ui.tooling.preview)

    debugImplementation(libs.ui.tooling)
}
