package ru.mintroxiss.media_portal.common;

import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public interface EntityMapper<E, D> {

    D toDto(E entity);

    E toEntity(D dto);

    List<D> toDtoList(List<E> entities);
}
