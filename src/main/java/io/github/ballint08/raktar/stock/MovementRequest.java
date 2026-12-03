package io.github.ballint08.raktar.stock;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request body for a stock movement. The quantity is always positive:
 * the direction comes from {@code type}, so a client cannot send "OUT -5" by mistake.
 */
public record MovementRequest(
        @NotNull MovementType type,
        @NotNull @Positive Integer quantity,
        @Size(max = 255) String note) {
}
