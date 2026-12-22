import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    java
    checkstyle
    id("net.ltgt.errorprone")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
val basePackage = "ru.mintroxiss.media_portal"
val targetJava = catalog.findVersion("java").get().requiredVersion.toInt()
val minimumJdk = maxOf(targetJava, catalog.findVersion("qualityRuntimeJava").get().requiredVersion.toInt())
val currentJdk = Runtime.version()

if (currentJdk.feature() < minimumJdk || (currentJdk.feature() == 21 && currentJdk.update() < 8)) {
    throw GradleException(
        "Для Java $targetJava нужен JDK $minimumJdk или новее (для JDK 21 — минимум 21.0.8). " +
            "Сейчас Gradle использует JDK $currentJdk: ${System.getProperty("java.home")}. " +
            "Укажите подходящий JAVA_HOME или Gradle JVM в IntelliJ IDEA.",
    )
}

// Use the Gradle JVM for compilation, targeting the application release.
dependencies {
    add("errorprone", catalog.findLibrary("qualityErrorproneCore").get())
    add("errorprone", catalog.findLibrary("qualityNullaway").get())
    add("implementation", catalog.findLibrary("qualityJspecify").get())
}

val errorProneErrors = listOf(
    "MissingOverride", "BadImport", "MissingCasesInEnumSwitch", "FutureReturnValueIgnored",
    "ReturnValueIgnored", "EqualsIncompatibleType", "FormatStringAnnotation", "ImmutableEnumChecker",
    "CollectionIncompatibleType", "InvalidPatternSyntax", "MustBeClosedChecker", "StreamResourceLeak",
    "GuardedBy", "SynchronizeOnNonFinalField",
)
val errorProneWarnings = listOf(
    "UnnecessaryParentheses", "EmptyBlockTag", "MissingSummary", "UnnecessaryAnonymousClass",
    "PreferJavaTimeOverload", "UnusedVariable", "UnusedMethod",
)
val errorProneOff = listOf("StringCaseLocaleUsage", "PreferDurationOverload", "StringSplitter")
val errorProneOffInTests = listOf("UnusedVariable", "UnusedMethod", "MissingSummary")

tasks.withType<JavaCompile>().configureEach {
    val isMainCompile = name == "compileJava"
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing,-serial", "-parameters"))
    options.release.set(targetJava)
    // Error Prone/NullAway need this flag on JDK 21, not on newer compilers.
    if (currentJdk.feature() == 21) {
        options.compilerArgs.add("-XDaddTypeAnnotationsToSymbol=true")
    }
    options.errorprone {
        disableWarningsInGeneratedCode.set(true)
        errorProneErrors.forEach { check(it, CheckSeverity.ERROR) }
        errorProneWarnings.forEach { check(it, CheckSeverity.WARN) }
        errorProneOff.forEach { check(it, CheckSeverity.OFF) }
        if (isMainCompile) {
            check("NullAway", CheckSeverity.ERROR)
            option("NullAway:AnnotatedPackages", basePackage)
            option("NullAway:JSpecifyMode", "true")
        } else {
            disable("NullAway")
            errorProneOffInTests.forEach { check(it, CheckSeverity.OFF) }
        }
    }
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

checkstyle {
    toolVersion = catalog.findVersion("qualityCheckstyle").get().requiredVersion
    configFile = file("config/checkstyle/checkstyle.xml")
    configDirectory = layout.projectDirectory.dir("config/checkstyle")
    isIgnoreFailures = false
    maxWarnings = 0
}
