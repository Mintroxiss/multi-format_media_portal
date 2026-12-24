package ru.mintroxiss.media_portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.mintroxiss.media_portal.support.ContentFixtures.PODCAST;
import static ru.mintroxiss.media_portal.support.ContentFixtures.PODCASTS;
import static ru.mintroxiss.media_portal.support.ContentFixtures.episode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@DisplayName("Эпизоды подкаста в PostgreSQL")
class EpisodeApiIntegrationTest extends ApiIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @DisplayName("Эпизоды выводятся по номеру и сохраняются при переименовании подкаста")
    void episodesAreOrderedAndSurvivePodcastUpdate() throws Exception {
        String podcast = PODCASTS + "/" + create(PODCASTS, PODCAST);
        String episodes = podcast + "/episodes";
        long second = create(episodes, episode(2));
        long first = create(episodes, episode(1));

        mvc.perform(patch(podcast).contentType(APPLICATION_JSON).content("""
                {"title":"Новое название подкаста"}
                """)).andExpect(status().isOk());

        mvc.perform(get(episodes))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(first))
                .andExpect(jsonPath("$[1].id").value(second));
    }

    @Test
    @DisplayName("При смене номера и ссылки сохраняются заголовок и длительность эпизода")
    void partialUpdateKeepsOtherEpisodeFields() throws Exception {
        String episodes = createPodcastEpisodesPath();
        String item = episodes + "/" + create(episodes, episode(1));
        String update = """
                {"number":3,"url":"https://example.com/new.mp3","durationSeconds":null}
                """;

        mvc.perform(patch(item).contentType(APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(3));

        mvc.perform(get(item))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(3))
                .andExpect(jsonPath("$.title").value("Выпуск 1"))
                .andExpect(jsonPath("$.url").value("https://example.com/new.mp3"))
                .andExpect(jsonPath("$.durationSeconds").value(1800));
    }

    @Test
    @DisplayName("Одинаковые номера допустимы в разных подкастах")
    void differentPodcastsCanReuseNumbers() throws Exception {
        String first = createPodcastEpisodesPath();
        String second = createPodcastEpisodesPath();

        long firstId = create(first, episode(1));
        long secondId = create(second, episode(1));

        assertThat(firstId).isNotEqualTo(secondId);
        mvc.perform(get(second))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(secondId));
    }

    @Test
    @DisplayName("Повторный номер в одном подкасте возвращает 409 при создании эпизода")
    void duplicateEpisodeNumberIsRejectedOnCreation() throws Exception {
        String episodes = createPodcastEpisodesPath();
        long original = create(episodes, episode(1));

        expectProblem(post(episodes).contentType(APPLICATION_JSON).content(episode(1)), CONFLICT)
                .andExpect(jsonPath("$.detail").value("Episode number already exists in this podcast"));

        mvc.perform(get(episodes))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(original));
    }

    @Test
    @DisplayName("Конфликт номеров при редактировании откатывает все изменения эпизода")
    void conflictingUpdateIsRolledBack() throws Exception {
        String episodes = createPodcastEpisodesPath();
        create(episodes, episode(1));
        String second = episodes + "/" + create(episodes, episode(2));
        String update = """
                {"number":1,"title":"Новое название"}
                """;

        expectProblem(patch(second).contentType(APPLICATION_JSON).content(update), CONFLICT);

        mvc.perform(get(second)).andExpect(status().isOk()).andExpect(content().json(episode(2)));
    }

    @Test
    @DisplayName("Эпизод нельзя прочитать, изменить или удалить через другой подкаст")
    void anotherPodcastCannotAccessEpisode() throws Exception {
        String owner = createPodcastEpisodesPath();
        long id = create(owner, episode(1));
        String foreignItem = createPodcastEpisodesPath() + "/" + id;

        expectProblem(get(foreignItem), NOT_FOUND);
        expectProblem(patch(foreignItem).contentType(APPLICATION_JSON).content(episode(2)), NOT_FOUND);
        expectProblem(delete(foreignItem), NOT_FOUND);

        mvc.perform(get(owner + "/" + id))
                .andExpect(status().isOk())
                .andExpect(content().json(episode(1)));
    }

    @Test
    @DisplayName("После удаления одного эпизода сохраняются подкаст и остальные эпизоды")
    void deletingEpisodeKeepsItsSiblings() throws Exception {
        String episodes = createPodcastEpisodesPath();
        String first = episodes + "/" + create(episodes, episode(1));
        long second = create(episodes, episode(2));

        mvc.perform(delete(first)).andExpect(status().isNoContent());

        expectProblem(get(first), NOT_FOUND);
        mvc.perform(get(episodes))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(second));
    }

    @Test
    @DisplayName("Удаление подкаста удаляет из базы все его эпизоды")
    void deletingPodcastRemovesItsEpisodes() throws Exception {
        long id = create(PODCASTS, PODCAST);
        String podcast = PODCASTS + "/" + id;
        String episodes = podcast + "/episodes";
        create(episodes, episode(1));
        create(episodes, episode(2));

        mvc.perform(delete(podcast)).andExpect(status().isNoContent());

        Integer remaining =
                jdbc.queryForObject("select count(*) from media.episodes where podcast_id = ?", Integer.class, id);
        assertThat(remaining).isZero();
        expectProblem(get(episodes), NOT_FOUND);
        expectProblem(post(episodes).contentType(APPLICATION_JSON).content(episode(3)), NOT_FOUND);
    }

    private String createPodcastEpisodesPath() throws Exception {
        return PODCASTS + "/" + create(PODCASTS, PODCAST) + "/episodes";
    }
}
