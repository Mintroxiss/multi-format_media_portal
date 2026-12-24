package ru.mintroxiss.media_portal.video;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
interface VideoRepository extends JpaRepository<Video, Long> {

    @NativeQuery("""
        select *
        from videos
        where published_at is not null
        """)
    List<Video> findAllPublished();

    @NativeQuery("""
        select *
        from videos
        where published_at is null
        """)
    List<Video> findAllUnpublished();
}
