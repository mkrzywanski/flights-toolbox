plugins {
    id("java")
}

repositories {
    mavenCentral()
}


tasks.register("prepareKotlinBuildScriptModel"){}

dependencies {
    implementation(libs.okhttp)
    implementation(libs.bundles.jackson)
    implementation(libs.bundles.logging)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.bundles.testing)
    testRuntimeOnly(libs.junit.platform.launcher)

}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.test {
    useJUnitPlatform()
}