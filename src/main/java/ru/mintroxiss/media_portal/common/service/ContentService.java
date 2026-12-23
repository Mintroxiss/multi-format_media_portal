package ru.mintroxiss.media_portal.common.service;

import ru.mintroxiss.media_portal.common.ContentDto;

import java.util.List;

public interface ContentService<D extends ContentDto, U> extends CrudService<Long, D, U> {

    D publish(Long id);

    D unpublish(Long id);

    List<D> findAllPublished();

    List<D> findAllUnpublished();
}
