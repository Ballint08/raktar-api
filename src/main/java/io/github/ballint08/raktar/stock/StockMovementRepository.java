package io.github.ballint08.raktar.stock;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    boolean existsByProductId(Long productId);

    List<StockMovement> findByProductIdOrderByCreatedAtDescIdDesc(Long productId);

    /** Current stock of one product: the sum of its signed movements (0 if it has none). */
    @Query("select coalesce(sum(m.quantity), 0) from StockMovement m where m.product.id = :productId")
    long sumQuantityByProductId(@Param("productId") Long productId);

    /**
     * Stock level of every product in one query. LEFT JOIN, so products
     * with no movements yet still appear, with stock 0.
     */
    @Query("""
            select new io.github.ballint08.raktar.stock.StockLevel(
                p.id, p.sku, p.name, p.unit, p.minStock, coalesce(sum(m.quantity), 0))
            from Product p left join StockMovement m on m.product = p
            group by p.id, p.sku, p.name, p.unit, p.minStock
            order by p.sku
            """)
    List<StockLevel> findAllStockLevels();

    /** Same as above, but only the products whose stock is below their minimum. */
    @Query("""
            select new io.github.ballint08.raktar.stock.StockLevel(
                p.id, p.sku, p.name, p.unit, p.minStock, coalesce(sum(m.quantity), 0))
            from Product p left join StockMovement m on m.product = p
            group by p.id, p.sku, p.name, p.unit, p.minStock
            having coalesce(sum(m.quantity), 0) < p.minStock
            order by p.sku
            """)
    List<StockLevel> findBelowMinStock();
}
