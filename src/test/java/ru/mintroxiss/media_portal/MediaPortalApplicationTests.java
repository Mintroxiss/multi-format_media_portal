package ru.mintroxiss.media_portal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Запуск приложения с PostgreSQL")
class MediaPortalApplicationTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @DisplayName("При запуске Flyway создаёт таблицы контента в схеме media")
    void contextLoads() {
        var tables = jdbc.queryForList(
                "select table_name from information_schema.tables where table_schema = 'media'", String.class);

        assertThat(tables).contains("flyway_schema_history", "articles", "videos", "podcasts", "episodes");
        assertThat(jdbc.queryForObject("select current_schema()", String.class)).isEqualTo("media");
    }
}
