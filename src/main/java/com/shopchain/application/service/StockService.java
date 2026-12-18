package com.shopchain.application.service;

import com.shopchain.application.usecase.StockUseCase;
import com.shopchain.domain.entity.StockItem;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.exception.ValidationException;
import com.shopchain.domain.repository.StockRepository;
import java.util.List;

public class StockService implements StockUseCase {
    private final StockRepository stock;

    public StockService(StockRepository stock) { this.stock = stock; }

    @Override public List<StockItem> findAll() throws ShopException { return stock.findAll(); }

    @Override public List<StockItem> lowStock() throws ShopException {
        return stock.findAll().stream().filter(StockItem::isLow).toList();
    }
    @Override public void receive(long branchId, long productId, int amount) throws ShopException {
        if (amount <= 0) throw new ValidationException("Саны нөлден үлкен болуы керек");
        StockItem item = stock.find(branchId, productId).orElse(new StockItem(branchId, productId, 0, 10));
        item.setQuantity(item.getQuantity() + amount);
        stock.save(item);
    }
    @Override public void setLevels(long branchId, long productId, int quantity, int minLevel) throws ShopException {
        if (quantity < 0 || minLevel < 0) throw new ValidationException("Мәндер теріс болмауы керек");
        stock.save(new StockItem(branchId, productId, quantity, minLevel));
    }
}
