package ru.mintroxiss.media_portal.video;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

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
