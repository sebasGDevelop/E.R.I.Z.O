plugins {
    id("firewall.java-conventions")
}

dependencies {
    implementation(project(":application"))
    implementation(project(":domain"))
    implementation(libs.jackson.databind)
    compileOnly(platform(libs.spring.boot.dependencies))
    compileOnly(libs.spring.boot.starter.data.jpa)
    testImplementation(platform(libs.spring.boot.dependencies))
    testImplementation(libs.spring.boot.starter.data.jpa)
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.okhttp.tls)
    testRuntimeOnly(libs.h2)
}