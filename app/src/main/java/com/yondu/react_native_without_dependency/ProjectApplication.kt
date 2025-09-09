package com.yondu.react_native_without_dependency

import android.app.Application
import com.BV.LinearGradient.LinearGradientPackage
import com.facebook.react.ReactApplication
import com.facebook.react.ReactNativeHost
import com.facebook.react.ReactPackage
import com.facebook.react.shell.MainReactPackage
import com.facebook.react.soloader.OpenSourceMergedSoMapping
import com.facebook.soloader.SoLoader
import com.horcrux.svg.SvgPackage
import com.oblador.vectoricons.VectorIconsPackage
import com.reactnativecommunity.asyncstorage.AsyncStoragePackage
import com.swmansion.rnscreens.RNScreensPackage
import com.th3rdwave.safeareacontext.SafeAreaContextPackage

class ProjectApplication : Application(), ReactApplication {

    private val mReactNativeHost = object : ReactNativeHost(this) {

        override fun getUseDeveloperSupport(): Boolean = false

        override fun getPackages(): List<ReactPackage> = listOf(
            MainReactPackage(), AsyncStoragePackage(), SafeAreaContextPackage(),
            LinearGradientPackage(), SvgPackage(), VectorIconsPackage(), RNScreensPackage()
            // add other packages here
        )

        /*
        *     implementation(project(":async-storage"))
    implementation(project(":react-native-safe-area-context"))
    implementation(project(":react-native-linear-gradient"))
    implementation(project(":react-native-modern-datepicker"))
    implementation(project(":react-native-svg"))
    implementation(project(":react-native-vector-icons"))
    implementation(project(":react-native-calendars"))
        *
        * */

        override fun getJSBundleFile(): String? {
            return "assets://testmain.jsbundle"
        }

//        override fun getJSBundleFile(): String? {
//            return "assets/testmain.jsbundle"
//        }

    }

    override val reactNativeHost: ReactNativeHost
        get() = mReactNativeHost

    override fun onCreate() {
        super.onCreate()

        SoLoader.init(this, OpenSourceMergedSoMapping)
    }
}