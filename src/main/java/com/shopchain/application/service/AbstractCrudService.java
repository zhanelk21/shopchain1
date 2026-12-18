package com.shopchain.application.service;

import com.shopchain.application.usecase.CrudUseCase;
import com.shopchain.domain.entity.BaseEntity;
import com.shopchain.domain.exception.NotFoundException;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.repository.Repository;
import java.util.List;

/** Template Method паттерні: save/delete алгоритмі бекітілген, тексеру қадамдарын ұрпақтар анықтайды. */
public abstract class AbstractCrudService<T extends BaseEntity> implements CrudUseCase<T> {
    protected final Repository<T> repository;

    protected AbstractCrudService(Repository<T> repository) { this.repository = repository; }

    @Override public List<T> findAll() throws ShopException { return repository.findAll(); }

    @Override public T get(long id) throws ShopException {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Жазба табылмады: №" + id));
    }
    @Override public T save(T entity) throws ShopException {
        validate(entity);
        return repository.save(entity);
    }
    @Override public void delete(long id) throws ShopException {
        beforeDelete(id);
        repository.deleteById(id);
    }
    protected abstract void validate(T entity) throws ShopException;
    protected void beforeDelete(long id) throws ShopException { }
}
