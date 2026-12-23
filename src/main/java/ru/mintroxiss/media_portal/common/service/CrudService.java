package ru.mintroxiss.media_portal.common.service;

import java.util.List;
import java.util.Optional;

public interface CrudService<ID, D, U> {

    List<D> findAll();

    Optional<D> findById(ID id);

    D create(D dto);

    D update(ID id, U request);

    void delete(ID id);
}
