package com.shopchain.application.usecase;

import com.shopchain.domain.entity.StockItem;
import com.shopchain.domain.exception.ShopException;
import java.util.List;

public interface StockUseCase {
    List<StockItem> findAll() throws ShopException;
    List<StockItem> lowStock() throws ShopException;
    /** Тауар қабылдау (кіріс): қалдыққа amount қосады. */
    void receive(long branchId, long productId, int amount) throws ShopException;
    void setLevels(long branchId, long productId, int quantity, int minLevel) throws ShopException;
}
