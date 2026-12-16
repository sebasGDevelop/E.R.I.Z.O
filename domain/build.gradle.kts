plugins {
    id("firewall.java-conventions")
    alias(libs.plugins.pitest)
}

// Pure domain. No dependencies other than the test libraries provided
// by the convention plugin.

pitest {
    pitestVersion.set(libs.versions.pitest.asProvider().get())
    junit5PluginVersion.set(libs.versions.pitest.junit5.get())
    targetClasses.set(listOf("dev.erizo.firewall.*"))
    threads.set(4)
    outputFormats.set(listOf("HTML", "XML"))
    timestampedReports.set(false)
    mutationThreshold.set(0)
}
