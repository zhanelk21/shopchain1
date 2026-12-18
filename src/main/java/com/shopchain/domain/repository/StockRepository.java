package com.shopchain.domain.repository;

import com.shopchain.domain.entity.StockItem;
import com.shopchain.domain.exception.RepositoryException;
import java.util.List;
import java.util.Optional;

public interface StockRepository {
    List<StockItem> findAll() throws RepositoryException;
    Optional<StockItem> find(long branchId, long productId) throws RepositoryException;
    /** Жазба бар болса жаңартады, болмаса қосады (upsert). */
    void save(StockItem item) throws RepositoryException;
}
