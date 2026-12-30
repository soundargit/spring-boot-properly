package com.example.properly.testcache;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository products;
    private final PriceClient prices;
    private final EmailSender email;
    private final int discountPercent;

    ProductService(ProductRepository products, PriceClient prices, EmailSender email,
                   @Value("${shop.discount-percent:0}") int discountPercent) {
        this.products = products;
        this.prices = prices;
        this.email = email;
        this.discountPercent = discountPercent;
    }

    public long pricePence(long productId) {
        return prices.basePricePence(productId) * (100 - discountPercent) / 100;
    }

    public Product add(String name) {
        return products.save(new Product(name));
    }

    public long count() {
        return products.count();
    }

    public void checkout(String customer, long productId) {
        email.send(customer, "You bought product " + productId + " for " + pricePence(productId) + "p");
    }
}
