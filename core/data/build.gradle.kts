plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.poswal.noor.core.data"
    compileSdk {
        version =
            release(libs.versions.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
            }
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(project(":core:model"))
    implementation(project(":core:database"))
    implementation(project(":core:network"))
    api(project(":core:prayer"))
    api(libs.datastore.preferences)
    implementation(libs.work.runtime)
    coreLibraryDesugaring(libs.desugar)
    testImplementation(libs.junit)
}
