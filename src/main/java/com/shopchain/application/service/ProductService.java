package com.shopchain.application.service;

import com.shopchain.application.usecase.ProductUseCase;
import com.shopchain.domain.entity.Product;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.exception.ValidationException;
import com.shopchain.domain.repository.ProductRepository;

public class ProductService extends AbstractCrudService<Product> implements ProductUseCase {
    private final ProductRepository products;

    public ProductService(ProductRepository repository) { super(repository); this.products = repository; }

    @Override protected void validate(Product p) throws ShopException {
        Validator.requireText(p.getSku(), "SKU");
        Validator.requireText(p.getName(), "Атауы");
        Validator.requirePositive(p.getPrice(), "Бағасы");
        var existing = products.findBySku(p.getSku());
        if (existing.isPresent() && !existing.get().getId().equals(p.getId()))
            throw new ValidationException("Мұндай SKU бұрын тіркелген: " + p.getSku());
    }
}
