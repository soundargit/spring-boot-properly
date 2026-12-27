package com.example.properly.locking.retry;

import com.example.properly.locking.common.Journal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Saves a whole edited product: the form's values for name and price. */
@Service
public class EditService {

    public record ProductEdit(String name, long pricePence) { }

    private final ProductRepository products;
    private final Journal journal;

    public EditService(ProductRepository products, Journal journal) { this.products = products; this.journal = journal; }

    /** Applies the form only if the product is still at the version the form was loaded from. */
    @Transactional
    public void save(long id, long formVersion, ProductEdit edit) {
        Product p = products.findById(id).orElseThrow();
        if (p.getVersion() != formVersion) {
            journal.add("save(form v" + formVersion + "): product is at v" + p.getVersion() + ", conflict");
            throw new org.springframework.orm.ObjectOptimisticLockingFailureException(Product.class, id);
        }
        p.setName(edit.name());
        p.setPricePence(edit.pricePence());
        journal.add("save(form v" + formVersion + "): name = " + edit.name() + ", price = " + edit.pricePence());
    }

    /** The "retry" that replays the form against the latest version: it overwrites whatever changed. */
    @Transactional
    public void saveIgnoringConflicts(long id, ProductEdit edit) {
        Product p = products.findById(id).orElseThrow();
        journal.add("replay: reloaded v" + p.getVersion() + " (price " + p.getPricePence() + "), writing the form again");
        p.setName(edit.name());
        p.setPricePence(edit.pricePence());
    }
}
