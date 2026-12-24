plugins {
	java
	alias(libs.plugins.springBoot)
	alias(libs.plugins.springDependencyManagement)
	// spring-boot-setup: conventions
	id("java-quality")
	id("java-formatting")
	id("java-testing")
}

group = "ru.mintroxiss"
version = "0.0.1-SNAPSHOT"

repositories {
	mavenCentral()
}

dependencies {
	implementation(libs.springBootStarterDataJpa)
	implementation(libs.springBootStarterFlyway)
	implementation(libs.springBootStarterWebmvc)
	implementation(libs.flywayDatabasePostgresql)
	implementation(libs.springdocOpenapiStarterWebmvcUi)
    implementation(libs.mapstruct)
    implementation(libs.springBootStarterValidation)
    compileOnly(libs.lombok)
	runtimeOnly(libs.postgresql)
	annotationProcessor(libs.lombok)
    annotationProcessor(libs.mapstructProcessor)
    annotationProcessor(libs.lombokMapstructBinding)
	testImplementation(libs.springBootStarterDataJpaTest)
	testImplementation(libs.springBootStarterFlywayTest)
	testImplementation(libs.springBootStarterWebmvcTest)
	testImplementation(libs.springBootTestcontainers)
	testImplementation(libs.testcontainersJunitJupiter)
	testImplementation(libs.testcontainersPostgresql)
	testCompileOnly(libs.lombok)
	testRuntimeOnly(libs.junitPlatformLauncher)
	testAnnotationProcessor(libs.lombok)
}

tasks.withType<Test> {
	useJUnitPlatform()
}

tasks.register("resolveBuildDependencies") {
    val classpaths = listOf("compileClasspath", "runtimeClasspath", "annotationProcessor")
        .map { configurations.getByName(it) }

    doLast {
        classpaths.forEach { it.resolve() }
    }
}
