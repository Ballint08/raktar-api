package io.github.ballint08.raktar.product;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.ballint08.raktar.common.ConflictException;
import io.github.ballint08.raktar.stock.StockMovementRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository products;
    @Mock
    private StockMovementRepository movements;
    @InjectMocks
    private ProductService service;

    @Test
    void createRejectsDuplicateSku() {
        when(products.existsBySku("CSAV-M6-20")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new ProductRequest("CSAV-M6-20", "Bolt", "pcs", 0)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("CSAV-M6-20");
        verify(products, never()).save(any());
    }

    @Test
    void deleteRejectsProductThatHasMovements() {
        Product bolt = new Product("CSAV-M6-20", "Bolt", "pcs", 0);
        when(products.findById(1L)).thenReturn(Optional.of(bolt));
        when(movements.existsByProductId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ConflictException.class);
        verify(products, never()).delete(any());
    }
}
