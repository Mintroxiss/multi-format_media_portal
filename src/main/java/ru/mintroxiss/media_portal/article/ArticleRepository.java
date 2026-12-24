package ru.mintroxiss.media_portal.article;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

@Repository
interface ArticleRepository extends JpaRepository<Article, Long> {

    @NativeQuery("""
        select *
        from articles
        where published_at is not null
        """)
    List<Article> findAllPublished();

    @NativeQuery("""
        select *
        from articles
        where published_at is null
        """)
    List<Article> findAllUnpublished();
}
