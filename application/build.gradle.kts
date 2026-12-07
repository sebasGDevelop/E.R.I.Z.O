plugins {
    id("firewall.java-conventions")
    `java-test-fixtures`
}

dependencies {
    implementation(project(":domain"))
    testFixturesApi(project(":domain"))
}
