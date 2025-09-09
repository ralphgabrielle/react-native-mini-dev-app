package com.yondu.react_native_without_dependency

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.net.URL
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray


class StartActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView

    private var totalFiles = 0
    private var completedFiles = 0

    private val lock = Any() // to safely increment completedFiles

    private val PREF_NAME = "MiniDevApp.Pref"
    private val KEY_PATHS = "downloaded_paths"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.main_activity)

        progressBar = findViewById(R.id.progressBar)
        statusText = findViewById(R.id.statusText)

        // delete all existing files before downloading first
        clearOldDownloads()

        // check current version first
        checkAndroidBlock()
    }

    private fun clearOldDownloads() {
        val prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val savedPaths = prefs.getStringSet(KEY_PATHS, emptySet()) ?: emptySet()

        savedPaths.forEach { path ->
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }

        prefs.edit { remove(KEY_PATHS) }

        val baseDir = File(filesDir, "downloadedAssets")

        if (baseDir.exists()) {
            baseDir.deleteRecursively()
        }
    }

    private fun startDownload(module: ModuleVersion) {
        val prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val githubBase = "https://raw.githubusercontent.com/ralphgabrielle/app-bundle/main/v5"
        val githubApiBase = "https://api.github.com/repos/ralphgabrielle/app-bundle/contents/v5"



        CoroutineScope(Dispatchers.IO).launch {
            val fileList = mutableListOf<Pair<String, File>>()

            val bundleFile = File(filesDir, "downloadedAssets/main.jsbundle")
            fileList.add("$githubBase/main.jsbundle" to bundleFile)

            val rawDir = File(filesDir, "downloadedAssets/raw").apply { mkdirs() }
            val instructionFile = File(rawDir, "keep.xml")
            downloadFile("$githubBase/raw/keep.xml", instructionFile)
            savePath(prefs, instructionFile)

            try {
                val apiResponse = URL(githubApiBase).readText()
                val jsonArray = JSONArray(apiResponse)

                for (i in 0 until jsonArray.length()) {
                    val itemObj = jsonArray.getJSONObject(i)
                    val itemName = itemObj.getString("name")

                    if (itemObj.getString("type") == "dir" && itemName.startsWith("drawable-")) {
                        val drawableApiUrl = itemObj.getString("url") // API URL for that folder
                        val localDrawableDir = File(filesDir, "downloadedAssets/$itemName").apply { mkdirs() }

                        val drawableResponse = URL(drawableApiUrl).readText()
                        val drawableFiles = JSONArray(drawableResponse)

                        for (j in 0 until drawableFiles.length()) {
                            val fileObj = drawableFiles.getJSONObject(j)
                            if (fileObj.getString("type") == "file") {
                                val fileName = fileObj.getString("name")
                                val downloadUrl = fileObj.getString("download_url")

                                val targetFile = File(localDrawableDir, fileName)
                                fileList.add(downloadUrl to targetFile)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            totalFiles = fileList.size

            fileList.forEach { (url, target) ->
                downloadFile(url, target)
                savePath(prefs, target)

                completedFiles++

                withContext(Dispatchers.Main) {
                    progressBar.progress = (completedFiles * 100) / totalFiles
                    statusText.text = buildString {
                        append("Downloading ")
                        append(completedFiles)
                        append("/")
                        append(totalFiles)
                    }
                }
            }

            withContext(Dispatchers.Main) {
                openNextActivity()
            }
        }
    }

    private fun savePath(prefs: SharedPreferences, file: File) {
        val setList = prefs.getStringSet(KEY_PATHS, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        setList.add(file.absolutePath)
        prefs.edit { putStringSet(KEY_PATHS, setList) }
    }

    private fun downloadFile(url: String, targetFile: File) {
        URL(url).openStream().use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output )
            }
        }
    }

    private fun checkAndroidBlock() {
        val apiUrl = "https://6896e059250b078c20405ac1.mockapi.io/api/v1/version"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = URL(apiUrl).readText()
                val jsonArray = JSONArray(response)

                if (jsonArray.length() > 0) {
                    val firstObj = jsonArray.getJSONObject(0)
                    val androidArray = firstObj.getJSONArray("android")

                    // Parse into a List<ModuleVersion>
                    val androidList = mutableListOf<ModuleVersion>()
                    for (i in 0 until androidArray.length()) {
                        val obj = androidArray.getJSONObject(i)
                        androidList.add(
                            ModuleVersion(
                                moduleName = obj.getString("moduleName"),
                                currentVersion = obj.getString("currentVersion"),
                                fallbackVersion = obj.getString("fallbackVersion")
                            )
                        )
                    }

                    withContext(Dispatchers.Main) {
                        if (androidList.isNotEmpty()) {
                            val module = androidList.first()

                            statusText.text = buildString {
                                append("Current version - ")
                                append(module.moduleName)
                                append(" - ")
                                append(module.currentVersion)
                            }

                            delay(2000)
                            startDownload(module)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun openNextActivity() {
        val bundlePath = File(filesDir, "downloadedAssets/main.jsbundle").absolutePath
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("bundle_path", bundlePath)
        startActivity(intent)
        finish()
    }

    data class ModuleVersion(
        val moduleName: String,
        val currentVersion: String,
        val fallbackVersion: String
    )
}
