package io.github.ballint08.raktar.product;

public record ProductResponse(Long id, String sku, String name, String unit, int minStock) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getUnit(), p.getMinStock());
    }
}
