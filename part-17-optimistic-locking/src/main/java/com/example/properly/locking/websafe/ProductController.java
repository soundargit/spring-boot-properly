package com.example.properly.locking.websafe;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** The same API, with the version sent to the client as an ETag and checked on PUT. */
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
    public ResponseEntity<ProductView> get(@PathVariable long id) {
        Product p = products.findById(id).orElseThrow();
        return ResponseEntity.ok().eTag("\"" + p.getVersion() + "\"").body(view(p));
    }

    @PutMapping("/products/{id}")
    @Transactional
    public ResponseEntity<ProductView> update(@PathVariable long id, @RequestBody ProductEdit edit,
            @RequestHeader(name = "If-Match", required = false) String ifMatch) {
        if (ifMatch == null) {
            return ResponseEntity.status(HttpStatus.PRECONDITION_REQUIRED).build();          // 428
        }
        Product p = products.findById(id).orElseThrow();
        String current = "\"" + p.getVersion() + "\"";
        if (!current.equals(ifMatch)) {
            return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED).eTag(current).build(); // 412
        }
        p.setName(edit.name());
        p.setPricePence(edit.pricePence());
        products.flush();
        return ResponseEntity.ok().eTag("\"" + p.getVersion() + "\"").body(view(p));
    }

    @PostMapping("/products/{id}/buy")
    public void buy(@PathVariable long id) {
        stock.buy(id, 1);
    }

    private static ProductView view(Product p) {
        return new ProductView(p.getId(), p.getName(), p.getPricePence(), p.getStock(), p.getVersion());
    }
}
