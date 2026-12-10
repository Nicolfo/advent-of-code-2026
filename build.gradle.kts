plugins {
    kotlin("jvm") version "2.2.20"
}

group = "com.tonicminds"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.ejml:ejml-simple:0.46.1")
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}

// Stack più grande per le soluzioni ricorsive (vale per i main lanciati da IntelliJ tramite Gradle)
tasks.withType<JavaExec>().configureEach {
    jvmArgs("-Xss1g","-Xmx32g")
}