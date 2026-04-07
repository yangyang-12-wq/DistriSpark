package com.flashsale.productservice.dto.response;

import com.flashsale.productservice.domain.Product;

public class CachedProductResult {

    private final Product product;
    private final boolean fromCache;

    public CachedProductResult(Product product, boolean fromCache) {
        this.product = product;
        this.fromCache = fromCache;
    }

    public Product getProduct() {
        return product;
    }

    public boolean isFromCache() {
        return fromCache;
    }
}
