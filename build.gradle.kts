plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.android.library) apply false
}

allprojects {
    group = "co.smrtbooking"
    version = "1.0.0"
}
