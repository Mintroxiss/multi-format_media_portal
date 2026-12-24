package ru.mintroxiss.media_portal.podcast;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

@Repository
interface PodcastRepository extends JpaRepository<Podcast, Long> {

    @NativeQuery("""
        select *
        from podcasts
        where published_at is not null
        """)
    List<Podcast> findAllPublished();

    @NativeQuery("""
        select *
        from podcasts
        where published_at is null
        """)
    List<Podcast> findAllUnpublished();
}
