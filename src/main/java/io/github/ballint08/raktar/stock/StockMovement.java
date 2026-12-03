package io.github.ballint08.raktar.stock;

import io.github.ballint08.raktar.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * One line in the stock ledger. Movements are never updated or deleted, only added,
 * so the history always explains the current stock.
 *
 * <p>{@code quantity} is signed: positive for IN, negative for OUT.
 * That way the current stock is simply {@code SUM(quantity)}.
 */
@Entity
@Table(name = "stock_movement")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private MovementType type;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(length = 255)
    private String note;

    protected StockMovement() {
        // required by JPA
    }

    /**
     * @param amount always positive; the sign is derived from the type
     */
    public StockMovement(Product product, MovementType type, int amount, String note, Instant createdAt) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        this.product = product;
        this.type = type;
        this.quantity = type == MovementType.IN ? amount : -amount;
        this.note = note;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public MovementType getType() { return type; }
    public Instant getCreatedAt() { return createdAt; }
    public String getNote() { return note; }
}
