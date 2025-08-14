package com.yondu.react_native_without_dependency

import android.os.Bundle
import android.os.PersistableBundle
import com.BV.LinearGradient.LinearGradientPackage
import com.facebook.react.ReactActivity
import com.facebook.react.ReactInstanceManager
import com.facebook.react.ReactRootView
import com.facebook.react.common.LifecycleState
import com.facebook.react.shell.MainReactPackage
import com.horcrux.svg.SvgPackage
import com.oblador.vectoricons.VectorIconsPackage
import com.reactnativecommunity.asyncstorage.AsyncStoragePackage
import com.swmansion.rnscreens.RNScreensPackage
import com.th3rdwave.safeareacontext.SafeAreaContextPackage
import java.io.File


class MainActivity : ReactActivity() {

    private lateinit var reactRootView: ReactRootView
    private lateinit var reactInstanceManager: ReactInstanceManager

    override fun getMainComponentName(): String? {
        return "BpiMiniDevApp"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val bundleName = "main.jsbundle"
        val destDir = File(this.filesDir, "assets")
        val destFile = File(destDir, bundleName)

        reactInstanceManager = ReactInstanceManager.builder()
            .setApplication(application)
            .setCurrentActivity(this) // Load from assets (packaged in APK)
            // .setBundleAssetName("main.jsbundle")
            // OR load from local file (OTA bundle)
            .setJSBundleFile("assets://main.jsbundle")
//            .setJSMainModulePath("index") // For dev mode
            .addPackage(MainReactPackage())
            .addPackage(AsyncStoragePackage())
            .addPackage(SafeAreaContextPackage())
            .addPackage(LinearGradientPackage())
            .addPackage(SvgPackage())
            .addPackage(VectorIconsPackage())
            .addPackage(RNScreensPackage())
            .setUseDeveloperSupport(false)
            .setInitialLifecycleState(LifecycleState.RESUMED)
            .build()

//        MainReactPackage(), AsyncStoragePackage(), SafeAreaContextPackage(),
//            LinearGradientPackage(), SvgPackage(), VectorIconsPackage()

//        reactInstanceManager = (application as ProjectApplication).reactNativeHost.reactInstanceManager
//        reactInstanceManager.recreateReactContextInBackground()

        // Create the ReactRootView
        reactRootView = ReactRootView(this)
//
//        // Start the React application with the name of your App registered in JS
        reactRootView.startReactApplication(
            reactInstanceManager, // This must match AppRegistry.registerComponent in JS
            "BpiMiniDevApp",
            null // Optional initial props
        )
//
//        // Set the content view to the ReactRootView
            setContentView(reactRootView)
    }

    override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
        super.onCreate(savedInstanceState, persistentState)

        // Get the ReactInstanceManager from your application

    }

    override fun onPause() {
        super.onPause()
        reactInstanceManager.onHostPause(this)
    }

    override fun onResume() {
        super.onResume()
        reactInstanceManager.onHostResume(this) { /* callback if needed */ }
    }

    override fun onDestroy() {
        super.onDestroy()
        reactInstanceManager.onHostDestroy(this)
        reactRootView.unmountReactApplication()
    }
}
