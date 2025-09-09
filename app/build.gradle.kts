
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)

    id("com.facebook.react")
}

android {
    namespace = "com.yondu.react_native_without_dependency"
    compileSdk = 36

//    externalNativeBuild {
//        cmake {
//            path = file("node_modules/react-native-screens/android/CMakeLists.txt")
//            version = "3.22.1"
//        }
//    }

    defaultConfig {
        applicationId = "com.yondu.react_native_without_dependency"
        minSdk = 25
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }

//        externalNativeBuild {
//            cmake {
//                version = "3.22.1"
//
//                arguments(
//                    "-DRNS_NEW_ARCH_ENABLED=false",
//                    "-DReactAndroid_DIR=${rootDir}/node_modules/react-native/ReactAndroid"
//                )
//            }
//        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        dataBinding = true
        viewBinding = true
        buildConfig = true
    }
}

react {
    root.set(file("${rootDir}")) // points to reactnativewithoutdependency (where package.json is)
    reactNativeDir.set(file("${rootDir}/node_modules/react-native"))
    cliFile.set(file("${rootDir}/node_modules/react-native/cli.js"))
    nodeExecutableAndArgs.set(listOf("/Users/rorden/.nvm/versions/node/v22.18.0/bin/node"))

    cliFile.setAuto
}


dependencies {
    implementation(project(":async-storage"))
    implementation(project(":react-native-safe-area-context"))
    implementation(project(":react-native-linear-gradient"))
    implementation(project(":react-native-svg"))
    implementation(project(":react-native-vector-icons"))
    implementation(project(":react-native-screens"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("com.facebook.react:react-android:0.80.0")
    implementation("com.facebook.react:hermes-android:0.80.0")

//    implementation(libs.react.native.async.storage)
//    implementation("com.facebook.react:react-devsupport:0.80.0")

    implementation(libs.kotlin.appcompat)
    implementation(libs.google.material)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

tasks.matching {
    it.name.contains("generateAutolinking") || it.name.contains("generateReactNativeEntryPoint")
}.configureEach {
    enabled = false
}