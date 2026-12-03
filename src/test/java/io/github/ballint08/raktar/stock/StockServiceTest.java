package io.github.ballint08.raktar.stock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.ballint08.raktar.common.InsufficientStockException;
import io.github.ballint08.raktar.common.NotFoundException;
import io.github.ballint08.raktar.product.Product;
import io.github.ballint08.raktar.product.ProductRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Plain unit tests: no Spring context, no database, the repositories are Mockito mocks. */
@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

    @Mock
    private ProductRepository products;
    @Mock
    private StockMovementRepository movements;

    private StockService service;
    private final Product bolt = new Product("CSAV-M6-20", "Hex bolt M6x20", "pcs", 100);

    @BeforeEach
    void setUp() {
        service = new StockService(products, movements, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private void saveReturnsItsArgument() {
        when(movements.save(any(StockMovement.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void inMovementIsStoredWithPositiveQuantityAndCurrentTime() {
        when(products.findByIdForUpdate(1L)).thenReturn(Optional.of(bolt));
        saveReturnsItsArgument();

        MovementResponse result = service.addMovement(1L, new MovementRequest(MovementType.IN, 50, "Delivery"));

        assertThat(result.quantity()).isEqualTo(50);
        assertThat(result.type()).isEqualTo(MovementType.IN);
        assertThat(result.createdAt()).isEqualTo(NOW);
        // An IN movement can never make stock negative, so the stock is not even queried.
        verify(movements, never()).sumQuantityByProductId(anyLong());
    }

    @Test
    void outMovementIsStoredWithNegativeQuantity() {
        when(products.findByIdForUpdate(1L)).thenReturn(Optional.of(bolt));
        when(movements.sumQuantityByProductId(1L)).thenReturn(10L);
        saveReturnsItsArgument();

        MovementResponse result = service.addMovement(1L, new MovementRequest(MovementType.OUT, 4, null));

        assertThat(result.quantity()).isEqualTo(-4);
    }

    @Test
    void outMovementMayTakeStockExactlyToZero() {
        when(products.findByIdForUpdate(1L)).thenReturn(Optional.of(bolt));
        when(movements.sumQuantityByProductId(1L)).thenReturn(4L);
        saveReturnsItsArgument();

        MovementResponse result = service.addMovement(1L, new MovementRequest(MovementType.OUT, 4, null));

        assertThat(result.quantity()).isEqualTo(-4);
    }

    @Test
    void outMovementLargerThanStockIsRejectedAndNotSaved() {
        when(products.findByIdForUpdate(1L)).thenReturn(Optional.of(bolt));
        when(movements.sumQuantityByProductId(1L)).thenReturn(3L);

        assertThatThrownBy(() -> service.addMovement(1L, new MovementRequest(MovementType.OUT, 5, null)))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("available 3")
                .hasMessageContaining("requested 5");
        verify(movements, never()).save(any());
    }

    @Test
    void movementForUnknownProductThrowsNotFound() {
        when(products.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addMovement(99L, new MovementRequest(MovementType.IN, 1, null)))
                .isInstanceOf(NotFoundException.class);
    }
}
