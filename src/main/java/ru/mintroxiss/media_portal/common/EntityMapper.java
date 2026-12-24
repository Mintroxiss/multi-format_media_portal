package ru.mintroxiss.media_portal.common;

import java.util.List;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface EntityMapper<E, D> {

    D toDto(E entity);

    E toEntity(D dto);

    List<D> toDtoList(List<E> entities);
}
