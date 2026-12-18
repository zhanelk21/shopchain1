package com.shopchain.application.usecase;

import com.shopchain.domain.entity.BaseEntity;
import com.shopchain.domain.exception.ShopException;
import java.util.List;

public interface CrudUseCase<T extends BaseEntity> {
    List<T> findAll() throws ShopException;
    T get(long id) throws ShopException;
    T save(T entity) throws ShopException;
    void delete(long id) throws ShopException;
}
