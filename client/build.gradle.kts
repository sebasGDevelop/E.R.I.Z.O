plugins {
    id("firewall.java-conventions")
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":application"))
    implementation(project(":infrastructure"))

    implementation(libs.gdx.core)
    implementation(libs.gdx.backend.lwjgl3)
    implementation(libs.gdx.gltf)
    implementation(libs.gdx.freetype)

    runtimeOnly(variantOf(libs.gdx.platform) { classifier("natives-desktop") })
    runtimeOnly(variantOf(libs.gdx.freetype.platform) { classifier("natives-desktop") })
}
