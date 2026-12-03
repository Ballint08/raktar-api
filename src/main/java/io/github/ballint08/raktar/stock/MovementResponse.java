package io.github.ballint08.raktar.stock;

import java.time.Instant;

public record MovementResponse(Long id, Long productId, MovementType type, int quantity,
                               Instant createdAt, String note) {

    public static MovementResponse from(StockMovement m) {
        return new MovementResponse(m.getId(), m.getProduct().getId(), m.getType(),
                m.getQuantity(), m.getCreatedAt(), m.getNote());
    }
}
