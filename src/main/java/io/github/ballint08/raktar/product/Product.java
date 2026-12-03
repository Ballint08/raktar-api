package io.github.ballint08.raktar.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * An item kept in the warehouse (a "cikk" in ERP terms).
 * The current stock is NOT stored here: it is always the sum of the item's stock movements.
 */
@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 200)
    private String name;

    /** Unit of measure, e.g. "pcs", "kg", "box". */
    @Column(nullable = false, length = 20)
    private String unit;

    /** Reorder level: below this the product shows up in the low-stock list. */
    @Column(name = "min_stock", nullable = false)
    private int minStock;

    protected Product() {
        // required by JPA
    }

    public Product(String sku, String name, String unit, int minStock) {
        this.sku = sku;
        this.name = name;
        this.unit = unit;
        this.minStock = minStock;
    }

    public void update(String sku, String name, String unit, int minStock) {
        this.sku = sku;
        this.name = name;
        this.unit = unit;
        this.minStock = minStock;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getUnit() { return unit; }
    public int getMinStock() { return minStock; }
}
