package ru.mintroxiss.media_portal.article;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.mintroxiss.media_portal.common.entity.Content;

import java.time.Instant;

@Entity
@Table(name = "articles")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class Article extends Content {

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(name = "published_at")
    private Instant publishedAt;
}
