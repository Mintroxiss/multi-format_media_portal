package ru.mintroxiss.media_portal.podcast;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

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
