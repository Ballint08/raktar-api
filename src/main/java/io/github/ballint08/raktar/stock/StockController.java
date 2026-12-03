package io.github.ballint08.raktar.stock;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StockController {

    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @PostMapping("/api/products/{id}/movements")
    @ResponseStatus(HttpStatus.CREATED)
    public MovementResponse addMovement(@PathVariable Long id, @Valid @RequestBody MovementRequest req) {
        return service.addMovement(id, req);
    }

    @GetMapping("/api/products/{id}/movements")
    public List<MovementResponse> history(@PathVariable Long id) {
        return service.history(id);
    }

    @GetMapping("/api/products/{id}/stock")
    public StockLevel stock(@PathVariable Long id) {
        return service.stockOf(id);
    }

    @GetMapping("/api/stock")
    public List<StockLevel> allStock() {
        return service.allStockLevels();
    }

    @GetMapping("/api/stock/low")
    public List<StockLevel> lowStock() {
        return service.belowMinStock();
    }
}
