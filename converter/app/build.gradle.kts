plugins {
    id("com.android.application")
}

// Signing and version come from -P properties passed by `./raineywrapper converter`.
fun prop(name: String, default: String) = (findProperty(name) as String?) ?: default

val raineywrapperVersionCode = prop("raineywrapperVersionCode", "1").toInt()
val raineywrapperKeystore = findProperty("raineywrapperKeystore") as String?
// A test build can install next to the regular app: its own app ID, name and on-device game-signing key.
val raineywrapperAppIdSuffix = prop("raineywrapperAppIdSuffix", "")
val raineywrapperAppLabel = prop("raineywrapperAppLabel", "@string/app_name")

android {
    namespace = "com.raineywrapper.converter"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.raineywrapper.converter"
        applicationIdSuffix = raineywrapperAppIdSuffix.ifEmpty { null }
        manifestPlaceholders["appLabel"] = raineywrapperAppLabel
        minSdk = 26
        targetSdk = 37
        versionCode = raineywrapperVersionCode
        versionName = "1.4"
    }

    signingConfigs {
        if (raineywrapperKeystore != null) {
            create("raineywrapper") {
                storeFile = file(raineywrapperKeystore)
                storePassword = prop("raineywrapperStorePassword", "")
                keyAlias = prop("raineywrapperKeyAlias", "raineywrapper")
                keyPassword = prop("raineywrapperKeyPassword", "")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (raineywrapperKeystore != null) signingConfig = signingConfigs.getByName("raineywrapper")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        checkReleaseBuilds = false
    }

    androidResources {
        // The player template is read with ZipFile after being copied out; no need to compress it twice.
        noCompress += "apk"
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/versions/**",
                "META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA",
                "META-INF/BCKEY.*",
                "META-INF/LICENSE*", "META-INF/NOTICE*", "META-INF/DEPENDENCIES",
            )
        }
    }
}

dependencies {
    implementation(project(":patcher"))
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    // Creating and reading the signing key (MIT)
    implementation("org.bouncycastle:bcprov-jdk18on:1.86")
    implementation("org.bouncycastle:bcpkix-jdk18on:1.86")
    // .7z archives (Apache-2.0) and LZMA/LZMA2 (0BSD). XZ is optional in Compress but required at runtime for 7z.
    implementation("org.apache.commons:commons-compress:1.28.0")
    implementation("org.tukaani:xz:1.10")
    // .rar / .rar5 extraction. libarchive is BSD-2-Clause; this Android wrapper is Apache-2.0.
    // junrar is UnRAR-licensed and is not GPL-3.0 compatible, so it is not used.
    implementation("me.zhanghai.android.libarchive:library:1.1.6")
}
