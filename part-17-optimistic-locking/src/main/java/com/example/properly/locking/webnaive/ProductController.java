package com.example.properly.locking.webnaive;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** An edit form's API: GET the product, PUT the edited fields back. The entity has @Version. */
@RestController
public class ProductController {

    public record ProductView(long id, String name, long pricePence, int stock, long version) { }
    public record ProductEdit(String name, long pricePence) { }

    private final ProductRepository products;
    private final StockService stock;

    public ProductController(ProductRepository products, StockService stock) {
        this.products = products; this.stock = stock;
    }

    @GetMapping("/products/{id}")
    public ProductView get(@PathVariable long id) {
        Product p = products.findById(id).orElseThrow();
        return new ProductView(p.getId(), p.getName(), p.getPricePence(), p.getStock(), p.getVersion());
    }

    @PutMapping("/products/{id}")
    @Transactional
    public ProductView update(@PathVariable long id, @RequestBody ProductEdit edit) {
        Product p = products.findById(id).orElseThrow();    // loaded fresh: always the latest version
        p.setName(edit.name());
        p.setPricePence(edit.pricePence());
        products.flush();
        return new ProductView(p.getId(), p.getName(), p.getPricePence(), p.getStock(), p.getVersion());
    }

    @PostMapping("/products/{id}/buy")
    public void buy(@PathVariable long id) {
        stock.buy(id, 1);
    }
}
