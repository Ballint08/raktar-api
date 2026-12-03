package io.github.ballint08.raktar.stock;

/** Read model: a product together with its current stock. */
public record StockLevel(Long productId, String sku, String name, String unit, int minStock, long stock) {
}
