plugins {
    // Kotlin for the JVM
    kotlin("jvm") version "2.2.20"

    // Lets @Serializable turn classes into JSON
    kotlin("plugin.serialization") version "2.2.20"

    // Makes the project runnable with ./gradlew run
    application
}

group = "com.chits"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    // Ktor web server
    implementation("io.ktor:ktor-server-core:3.1.0")
    implementation("io.ktor:ktor-server-netty:3.1.0")
    implementation("io.ktor:ktor-server-content-negotiation:3.1.0")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.1.0")

    // Database
    implementation("org.jetbrains.exposed:exposed-core:0.57.0")
    implementation("org.jetbrains.exposed:exposed-jdbc:0.57.0")
    implementation("org.xerial:sqlite-jdbc:3.47.1.0")

    // Logging (shows server messages in the Run panel)
    implementation("ch.qos.logback:logback-classic:1.5.12")
}

kotlin {
    jvmToolchain(21)
}

application {
    // Package "timetableapp", file "App.kt" → compiled class "AppKt"
    mainClass = "timetableapp.AppKt"
}
