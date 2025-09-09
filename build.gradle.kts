// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}

ext {
    extra["compileSdkVersion"] = 36
    extra["buildToolsVersion"] = "36.0.0"
    extra["minSdkVersion"] = 24
    extra["targetSdkVersion"] = 36
    extra["ndkVersion"] = "27.1.12297006"
}
