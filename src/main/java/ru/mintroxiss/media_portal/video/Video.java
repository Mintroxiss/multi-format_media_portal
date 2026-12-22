package ru.mintroxiss.media_portal.video;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.mintroxiss.media_portal.common.entity.Content;

@Entity
@Table(name = "videos")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class Video extends Content {

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(nullable = false)
    private int durationSeconds;
}
