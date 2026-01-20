import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm") version "2.1.0"
    java
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

// Versions
val aspectJVersion = "1.9.20.1"
val allureVersion = "2.24.0"
val restAssuredVersion = "6.0.0"

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.1.0")
    implementation("org.seleniumhq.selenium:selenium-java:4.39.0")
    testImplementation("org.testng:testng:7.11.0")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.20.0")
    testImplementation(platform("io.qameta.allure:allure-bom:$allureVersion"))
    testImplementation("io.qameta.allure:allure-testng")
    testImplementation("io.rest-assured:rest-assured:$restAssuredVersion")
}

val agent = configurations.create("agent") {
    isCanBeConsumed = false
    isCanBeResolved = true
}

dependencies {
    agent("org.aspectj:aspectjweaver:$aspectJVersion")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

tasks.withType<JavaCompile> {
    sourceCompatibility = "21"
    targetCompatibility = "21"
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
        freeCompilerArgs.set(listOf("-Xjvm-default=all"))
    }
}

tasks.withType<Test> {
    useTestNG {
        listeners.add("io.qameta.allure.testng.AllureTestNg")
    }
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    })
}

tasks.register<Test>("signupAndLoginTests") {
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath

    useTestNG {
        includeGroups("signupAndLogin")
        listeners.add("io.qameta.allure.testng.AllureTestNg")
    }


    systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)

    doFirst {
        jvmArgs = listOf("-javaagent:${agent.singleFile}")
    }
}

tasks.register<Test>("smokeTests") {
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath

    useTestNG {
        includeGroups("smoke")
        listeners.add("io.qameta.allure.testng.AllureTestNg")
    }

    systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)
}

tasks.register<Test>("ApiTests") {
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath

    useTestNG {
        includeGroups("ApiTests")
        suites("src/test/resources/testng.xml")
        listeners.add("io.qameta.allure.testng.AllureTestNg")
    }

    systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)
}
