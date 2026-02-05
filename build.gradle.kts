plugins {
    kotlin("jvm") version "2.1.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("ai.koog:koog-agents:0.6.0")
}

application {
    mainClass.set("_02_basic_agentKt")
}

kotlin {
    jvmToolchain(17)
}
