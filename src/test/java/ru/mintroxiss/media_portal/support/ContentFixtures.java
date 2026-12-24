package ru.mintroxiss.media_portal.support;

public final class ContentFixtures {

    public static final String ARTICLES = "/api/v1/content/articles";
    public static final String VIDEOS = "/api/v1/content/videos";
    public static final String PODCASTS = "/api/v1/content/podcasts";

    public static final String ARTICLE = """
            {
                "title": "Как работает JVM",
                "author": "Анна",
                "text": "Виртуальная машина исполняет байткод."
            }
            """;

    public static final String VIDEO = """
            {
                "title": "Сборка проекта",
                "author": "Анна",
                "url": "https://example.com/build.mp4",
                "durationSeconds": 900
            }
            """;

    public static final String PODCAST = """
            {
                "title": "Внутри JVM",
                "author": "Анна"
            }
            """;

    private ContentFixtures() {}

    public static String episode(int number) {
        return """
                {
                    "number": %d,
                    "title": "Выпуск %d",
                    "url": "https://example.com/audio/%d.mp3",
                    "durationSeconds": 1800
                }
                """.formatted(number, number, number);
    }
}
