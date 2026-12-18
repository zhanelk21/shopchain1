package com.shopchain.domain.repository;

import com.shopchain.domain.entity.BaseEntity;
import com.shopchain.domain.exception.RepositoryException;
import java.util.List;
import java.util.Optional;

/** Жалпы CRUD репозиторийі. Domain қабаты интерфейсті анықтайды, Infrastructure іске асырады. */
public interface Repository<T extends BaseEntity> {
    List<T> findAll() throws RepositoryException;
    Optional<T> findById(long id) throws RepositoryException;
    T save(T entity) throws RepositoryException;
    void deleteById(long id) throws RepositoryException;
}
