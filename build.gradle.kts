import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.allure)
}

// Bytecode 17, as in the work blueprint; runs on any newer JDK (local: 25, CI: 21).
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    testImplementation(libs.testng)
    testImplementation(libs.selenide.appium)
    testImplementation(libs.assertj)
    testImplementation(libs.owner)
    testImplementation(libs.allure.testng)
    testRuntimeOnly(libs.slf4j.simple)
}

allure {
    version.set(libs.versions.allureReport)
    adapter {
        allureJavaVersion.set(libs.versions.allureJava)
        aspectjWeaver.set(true) // makes @Step on screen methods show up as report steps
        frameworks {
            testng { autoconfigureListeners.set(true) }
        }
    }
}

// Failure categories (crash/ANR, session, element, check) must sit next to the raw results.
// Copied explicitly: the plugin's own copyCategories copies nothing in this setup (allure-gradle 4.3.1).
val copyAllureCategories by tasks.registering(Copy::class) {
    from("src/test/resources/allure/categories.json")
    into(layout.buildDirectory.dir("allure-results"))
}

// ./gradlew allureReport -> build/reports/allure-report/allureReport/index.html (overwrites the previous report)
tasks.allureReport {
    dependsOn(copyAllureCategories)
    clean.set(true)
}

// Run parameters forwarded from `-D<key>=<value>` into the test JVM (read by RunConfig).
val forwardedProperties = listOf(
    "app_android_path", "device_udid", "appium_url", "launch_budget_ms", "max_retry_count",
)

tasks.test {
    // ./gradlew test                         -> suites/regression.xml
    // ./gradlew test -Psuite=known-bugs      -> suites/known-bugs.xml
    // ./gradlew test -PsingleTest --tests 'qa.interviewapp.tests.LaunchTests'  (no XML, so --tests works)
    val suite = providers.gradleProperty("suite").getOrElse("regression")
    val singleTest = providers.gradleProperty("singleTest").isPresent
    useTestNG {
        if (!singleTest) suites("src/test/resources/suites/$suite.xml")
        configFailurePolicy = "continue" // a failed session start of one test does not skip the rest
    }

    forwardedProperties.forEach { key ->
        providers.systemProperty(key).orNull?.let { systemProperty(key, it) }
    }

    // UI tests depend on the device, not only on the code: never skip them as "up to date".
    outputs.upToDateWhen { false }

    testLogging {
        events("started", "passed", "failed", "skipped")
        exceptionFormat = TestExceptionFormat.FULL
        showStandardStreams = false
    }
}