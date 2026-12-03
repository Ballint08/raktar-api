package io.github.ballint08.raktar.product;

import io.github.ballint08.raktar.common.ConflictException;
import io.github.ballint08.raktar.common.NotFoundException;
import io.github.ballint08.raktar.stock.StockMovementRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository products;
    private final StockMovementRepository movements;

    public ProductService(ProductRepository products, StockMovementRepository movements) {
        this.products = products;
        this.movements = movements;
    }

    public List<ProductResponse> findAll() {
        return products.findAll().stream().map(ProductResponse::from).toList();
    }

    public ProductResponse findById(Long id) {
        return ProductResponse.from(getProduct(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        if (products.existsBySku(req.sku())) {
            throw new ConflictException("A product with SKU '" + req.sku() + "' already exists");
        }
        Product saved = products.save(new Product(req.sku(), req.name(), req.unit(), req.minStock()));
        return ProductResponse.from(saved);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        Product product = getProduct(id);
        if (products.existsBySkuAndIdNot(req.sku(), id)) {
            throw new ConflictException("A product with SKU '" + req.sku() + "' already exists");
        }
        // No save() needed: the entity is managed, JPA writes the change at commit ("dirty checking").
        product.update(req.sku(), req.name(), req.unit(), req.minStock());
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = getProduct(id);
        if (movements.existsByProductId(id)) {
            // Deleting it would silently rewrite stock history, like an ERP we refuse that.
            throw new ConflictException("Product " + id + " has stock movements and cannot be deleted");
        }
        products.delete(product);
    }

    private Product getProduct(Long id) {
        return products.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }
}
