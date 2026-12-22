# Разработка

Spring Boot 4.2.1 / Gradle 9.9.4 / Java 25.
Java 25 — целевая версия (`javac --release 25`), а не требование установить именно эту JDK. Для запуска Gradle, компиляции, линтеров и тестов используйте одну JDK 25 или новее, совместимую с Gradle и плагинами (Temurin рекомендуется). На JDK 21 нужен патч 21.0.8+ для JSpecify. Java Toolchain и автоскачивание JDK не настраиваются. Укажите JAVA_HOME в терминале и Gradle JVM в IntelliJ IDEA. Тесты запускаются на фактической JDK; совместимость приложения с целевым runtime при необходимости проверяйте отдельно.

## Команды

| Команда | Назначение |
|---|---|
| `./gradlew bootRun` | Запуск приложения |
| `./gradlew bootTestRun` | Запуск с тестовой конфигурацией (если сгенерирована) |
| `./gradlew spotlessApply` | Автоматическое форматирование |
| `./gradlew spotlessCheck` | Проверка форматирования |
| `./gradlew compileJava` | Error Prone и NullAway |
| `./gradlew checkstyleMain checkstyleTest` | Checkstyle |
| `./gradlew test` | Тесты |
| `./gradlew jacocoTestReport` | HTML, XML, CSV отчёты |
| `./gradlew printCoverage` | Покрытие инструкций и строк |
| `./gradlew --no-configuration-cache --continue assemble check printCoverage` | Полная проверка |

Windows: замените `./gradlew` на `.\gradlew.bat`. Если включили configuration cache самостоятельно, для задач с TestListener используйте `--no-configuration-cache`.

После первичной установки выполните `spotlessApply`. Если используете Testcontainers, запустите Docker. Отчёты: `build/reports/`, `build/test-results/`. Порог покрытия не установлен.

## Настройки

- `gradle/libs.versions.toml`: версии и зависимости. Spring Boot BOM по-прежнему управляет зависимостями без версии.
- `build-logic/src/main/kotlin/`: локальные convention plugins (quality, formatting, testing).
- NullAway работает только при `compileJava`, с JSpecify и базовым пакетом `ru.mintroxiss.media_portal`. Аннотация `@NullMarked` не наследуется подпакетами; добавляйте `package-info.java` в новые пакеты для явного контракта JSpecify.
- Checkstyle не ограничивает число параметров конструктора; в тестах есть точечные исключения. Предпочитайте локальные `@SuppressWarnings` вместо отключения правил глобально.
- Для JPA-сущностей учитывайте контракты инициализации полей; не подавляйте NullAway без анализа.
- Существующие PostgreSQL tags сохраняются. Синхронизируйте тестовую версию с production.
- Если GitHub Actions включён, CI выполняет проверки, но не деплоит приложение.

Установщик после настройки не нужен для сборки. Его manifest `.spring-boot-setup.json` хранится в Git; резервные копии исключены из Git.
