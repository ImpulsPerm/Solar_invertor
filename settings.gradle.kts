rootProject.name = "Solar_invertor_kmp"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        maven { url = java.net.URI("https://developer.huawei.com/repo/") }
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven { url = java.net.URI("https://developer.huawei.com/repo/") }
        maven { url = java.net.URI("https://jitpack.io") }
    }
}

include(":androidApp")
include(":shared")
include(":webApp")
