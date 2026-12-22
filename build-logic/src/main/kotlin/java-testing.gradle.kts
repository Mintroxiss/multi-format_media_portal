import java.util.Locale
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.TestDescriptor
import org.gradle.api.tasks.testing.TestListener
import org.gradle.api.tasks.testing.TestResult

plugins {
    java
    jacoco
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
val utf8JvmArgs = listOf("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    jvmArgs(utf8JvmArgs)
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = TestExceptionFormat.FULL
        showCauses = true
        showStackTraces = true
    }
    addTestListener(object : TestListener {
        override fun beforeSuite(suite: TestDescriptor) = Unit
        override fun beforeTest(test: TestDescriptor) = Unit
        override fun afterTest(test: TestDescriptor, result: TestResult) = Unit
        override fun afterSuite(suite: TestDescriptor, result: TestResult) {
            if (suite.parent != null) return
            logger.lifecycle(
                "\nТесты: ${result.testCount} всего, ${result.successfulTestCount} прошло, " +
                    "${result.failedTestCount} упало, ${result.skippedTestCount} пропущено.",
            )
        }
    })
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
}

jacoco {
    toolVersion = catalog.findVersion("qualityJacoco").get().requiredVersion
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        html.required = true
        xml.required = true
        csv.required = true
    }
}

// Только отчёты: минимального порога покрытия нет.
tasks.register("printCoverage") {
    group = "verification"
    description = "Print JaCoCo instruction and line coverage"
    dependsOn(tasks.jacocoTestReport)
    val csvReport = layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.csv")
    doLast {
        val file = csvReport.get().asFile
        if (!file.isFile) {
            logger.lifecycle("Отчёт о покрытии не найден — тесты не запускались.")
            return@doLast
        }
        val rows = file.readLines().filter { it.isNotBlank() }
        if (rows.isEmpty()) {
            logger.lifecycle("Отчёт о покрытии пуст.")
            return@doLast
        }
        val header = rows.first().split(",")
        val data = rows.drop(1).map { it.split(",") }
        fun coverage(counter: String): Double {
            val missedIndex = header.indexOf("${counter}_MISSED")
            val coveredIndex = header.indexOf("${counter}_COVERED")
            val missed = data.sumOf { it[missedIndex].toLong() }
            val covered = data.sumOf { it[coveredIndex].toLong() }
            val total = missed + covered
            return if (total == 0L) 0.0 else covered * 100.0 / total
        }
        logger.lifecycle(String.format(Locale.ROOT, "Покрытие инструкций: %.1f%%", coverage("INSTRUCTION")))
        logger.lifecycle(String.format(Locale.ROOT, "Покрытие строк: %.1f%%", coverage("LINE")))
    }
}
