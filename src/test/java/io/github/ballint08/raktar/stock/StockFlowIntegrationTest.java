package io.github.ballint08.raktar.stock;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * End-to-end through every layer: HTTP -> controller -> service -> JPA -> H2 database.
 * {@code @Transactional} rolls the database back after each test, so tests don't see each other's data.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StockFlowIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void stockIsTheSumOfMovements() throws Exception {
        long id = createProduct("TEST-1", 5);

        move(id, "IN", 10).andExpect(status().isCreated());
        move(id, "OUT", 3)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(-3));

        mvc.perform(get("/api/products/{id}/stock", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(7));
    }

    @Test
    void outMovementBeyondStockIsRejectedWith409AndStockIsUnchanged() throws Exception {
        long id = createProduct("TEST-2", 0);
        move(id, "IN", 2);

        move(id, "OUT", 5)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Insufficient stock"))
                .andExpect(jsonPath("$.available").value(2))
                .andExpect(jsonPath("$.requested").value(5));

        mvc.perform(get("/api/products/{id}/stock", id))
                .andExpect(jsonPath("$.stock").value(2));
    }

    @Test
    void lowStockListsOnlyProductsBelowTheirMinimum() throws Exception {
        long ok = createProduct("A-ENOUGH", 5);
        move(ok, "IN", 5);                       // 5 >= 5 -> not low
        long low = createProduct("B-LOW", 10);
        move(low, "IN", 3);                      // 3 < 10 -> low
        createProduct("C-NEVER-STOCKED", 1);     // no movements: 0 < 1 -> low

        mvc.perform(get("/api/stock/low"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].sku", contains("B-LOW", "C-NEVER-STOCKED")));
    }

    private long createProduct(String sku, int minStock) throws Exception {
        String body = """
                {"sku": "%s", "name": "Test product", "unit": "pcs", "minStock": %d}
                """.formatted(sku, minStock);
        String json = mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private org.springframework.test.web.servlet.ResultActions move(long productId, String type, int qty)
            throws Exception {
        String body = """
                {"type": "%s", "quantity": %d}
                """.formatted(type, qty);
        return mvc.perform(post("/api/products/{id}/movements", productId)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
