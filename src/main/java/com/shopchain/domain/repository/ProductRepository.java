package com.shopchain.domain.repository;

import com.shopchain.domain.entity.Product;
import com.shopchain.domain.exception.RepositoryException;
import java.util.Optional;

public interface ProductRepository extends Repository<Product> {
    Optional<Product> findBySku(String sku) throws RepositoryException;
}
