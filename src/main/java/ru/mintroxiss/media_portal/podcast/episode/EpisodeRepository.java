package ru.mintroxiss.media_portal.podcast.episode;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
interface EpisodeRepository extends JpaRepository<Episode, Long> {

    Optional<Episode> findByIdAndPodcastId(Long id, Long podcastId);
}
