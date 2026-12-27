package com.example.properly.locking.unversioned;

import com.example.properly.locking.common.Gate;
import com.example.properly.locking.common.Journal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** One customer buys some kettles: read the stock, check it, write the new value. */
@Service
public class StockService {

    private final ProductRepository products;
    private final Journal journal;
    private final Gate gate;

    public StockService(ProductRepository products, Journal journal, Gate gate) {
        this.products = products; this.journal = journal; this.gate = gate;
    }

    @Transactional
    public void buy(long productId, int quantity) {
        Product product = products.findById(productId).orElseThrow();
        int before = product.getStock();
        journal.add("read stock = " + before);
        gate.waitForTheOthers();                         // the other buyer reads too, before anyone writes
        product.setStock(before - quantity);
        journal.add("set stock = " + (before - quantity) + ", committing");
    }
}
