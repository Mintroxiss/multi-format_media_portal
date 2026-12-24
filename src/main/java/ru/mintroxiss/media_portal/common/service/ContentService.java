package ru.mintroxiss.media_portal.common.service;

import java.util.List;
import ru.mintroxiss.media_portal.common.ContentDto;

public interface ContentService<D extends ContentDto, U> extends CrudService<Long, D, U> {

    D publish(Long id);

    D unpublish(Long id);

    List<D> findAllPublished();

    List<D> findAllUnpublished();
}
