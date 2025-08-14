pluginManagement {
    includeBuild("node_modules/@react-native/gradle-plugin")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        maven { url = uri("https://repo.maven.apache.org/maven2") }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
//    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()

        maven(url = "https://jitpack.io")
        maven { url = uri("https://repo.maven.apache.org/maven2") }

        maven {
            url = uri("/node_modules/react-native/android")
        }
    }
}

rootProject.name = "react-native-without-dependency"
include(":app")
include(":async-storage")
project(":async-storage").projectDir = file("node_modules/@react-native-async-storage/async-storage/android")

include(":react-native-safe-area-context")
project(":react-native-safe-area-context").projectDir = file("node_modules/react-native-safe-area-context/android")

include(":react-native-linear-gradient")
project(":react-native-linear-gradient").projectDir = file("node_modules/react-native-linear-gradient/android")

include(":react-native-screens")
project(":react-native-screens").projectDir = file("node_modules/react-native-screens/android")

include(":react-native-svg")
project(":react-native-svg").projectDir = file("node_modules/react-native-svg/android")

include(":react-native-vector-icons")
project(":react-native-vector-icons").projectDir = file("node_modules/react-native-vector-icons/android")