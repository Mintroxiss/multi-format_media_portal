plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation(libs.qualityErrorpronePluginMarker)
    implementation(libs.qualitySpotlessPluginMarker)
}
