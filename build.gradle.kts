plugins {
    id("java")
    kotlin("jvm")
    application
}

dependencies {
    implementation(project(":phoenix-core"))
    implementation("com.github.ajalt.clikt:clikt:5.2.1")
}

application {
    mainClass.set("me.felek.fenix.runner.RunnerKt")
}

tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
}

kotlin {
    jvmToolchain(17)
}