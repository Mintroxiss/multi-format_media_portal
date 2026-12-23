package ru.mintroxiss.media_portal.article;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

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
