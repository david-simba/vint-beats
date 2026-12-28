plugins {
    id("vint.android.library")
}

android {
    namespace = "com.davidsimba.vintbeats.core.model"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
}
