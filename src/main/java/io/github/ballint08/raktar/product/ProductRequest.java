package io.github.ballint08.raktar.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request body for creating or updating a product. */
public record ProductRequest(
        @NotBlank @Size(max = 40) String sku,
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 20) String unit,
        @Min(0) int minStock) {
}
