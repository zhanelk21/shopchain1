package com.shopchain.domain.repository;

import com.shopchain.domain.entity.Sale;
import com.shopchain.domain.exception.RepositoryException;
import com.shopchain.domain.exception.ShopException;
import java.util.List;

public interface SaleRepository {
    List<Sale> findAll() throws RepositoryException;

    /** Сатылымды сақтайды және қойма қалдығын бір транзакцияда азайтады. */
    Sale checkout(Sale sale) throws ShopException;
}
