plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
}

group = "io.github.deanalvero.nutshop"
version = "1.0.0"
application {
    mainClass = "io.github.deanalvero.nutshop.server.ApplicationKt"
}

dependencies {
    implementation(project(":core"))
    implementation(libs.logback)
    implementation(libs.ktor.serverCore)
    implementation(libs.ktor.serverNetty)
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.kotlin.testJunit)
}
