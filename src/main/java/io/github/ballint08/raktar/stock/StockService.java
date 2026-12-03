package io.github.ballint08.raktar.stock;

import io.github.ballint08.raktar.common.InsufficientStockException;
import io.github.ballint08.raktar.common.NotFoundException;
import io.github.ballint08.raktar.product.Product;
import io.github.ballint08.raktar.product.ProductRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StockService {

    private final ProductRepository products;
    private final StockMovementRepository movements;
    private final Clock clock;

    public StockService(ProductRepository products, StockMovementRepository movements, Clock clock) {
        this.products = products;
        this.movements = movements;
        this.clock = clock;
    }

    /**
     * Records a movement. An OUT movement that would take the stock below zero is rejected.
     * The product row is locked first, so the check and the insert are safe under concurrency.
     */
    @Transactional
    public MovementResponse addMovement(Long productId, MovementRequest req) {
        Product product = products.findByIdForUpdate(productId)
                .orElseThrow(() -> new NotFoundException("Product " + productId + " not found"));

        if (req.type() == MovementType.OUT) {
            long current = movements.sumQuantityByProductId(productId);
            if (current < req.quantity()) {
                throw new InsufficientStockException(product.getSku(), current, req.quantity());
            }
        }

        StockMovement saved = movements.save(
                new StockMovement(product, req.type(), req.quantity(), req.note(), Instant.now(clock)));
        return MovementResponse.from(saved);
    }

    public List<MovementResponse> history(Long productId) {
        requireProduct(productId);
        return movements.findByProductIdOrderByCreatedAtDescIdDesc(productId).stream()
                .map(MovementResponse::from)
                .toList();
    }

    public StockLevel stockOf(Long productId) {
        Product p = requireProduct(productId);
        long stock = movements.sumQuantityByProductId(productId);
        return new StockLevel(p.getId(), p.getSku(), p.getName(), p.getUnit(), p.getMinStock(), stock);
    }

    public List<StockLevel> allStockLevels() {
        return movements.findAllStockLevels();
    }

    public List<StockLevel> belowMinStock() {
        return movements.findBelowMinStock();
    }

    private Product requireProduct(Long id) {
        return products.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }
}
