plugins {
    kotlin("jvm") version "2.3.21"
    kotlin("plugin.serialization") version "2.3.21"
    // The Storm plugin imports the BOM, adds storm-kotlin and storm-core, applies KSP and wires
    // the metamodel processor to it, and selects the compiler-plugin variant matching Kotlin.
    // KSP comes with the plugin from Kotlin 2.3 on.
    id("st.orm") version "1.16.0"
    application
}

group = "com.example"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

val ktorVersion = "3.4.3"

dependencies {
    implementation("io.ktor:ktor-server-core:$ktorVersion")
    implementation("io.ktor:ktor-server-netty:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    // Ktor's built-in dependency injection: the Storm plugin registers the ORMTemplate and every
    // repository it finds, so the services resolve their repositories from the container.
    implementation("io.ktor:ktor-server-di:$ktorVersion")
    implementation("io.ktor:ktor-server-status-pages:$ktorVersion")

    implementation("st.orm:storm-ktor")
    // The Storm plugin builds the connection pool from application.conf with HikariCP.
    implementation("com.zaxxer:HikariCP:6.2.1")

    implementation("org.flywaydb:flyway-core:11.4.0")
    runtimeOnly("ch.qos.logback:logback-classic:1.5.18")

    // The application runs on H2 out of the box and switches to PostgreSQL through
    // application.conf alone, so both dialect modules and both drivers are on the runtime path.
    runtimeOnly("st.orm:storm-h2")
    runtimeOnly("com.h2database:h2:2.3.232")
    runtimeOnly("st.orm:storm-postgresql")
    runtimeOnly("org.postgresql:postgresql:42.7.5")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // @StormTest runs each test on a database of its own and rolls it back afterwards.
    testImplementation("st.orm:storm-test")
    testRuntimeOnly("st.orm:storm-h2")
    testRuntimeOnly("com.h2database:h2:2.3.232")
}

application {
    // Ktor's EngineMain reads application.conf (ktor.application.modules) to locate the module.
    mainClass = "io.ktor.server.netty.EngineMain"
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
    }
}
