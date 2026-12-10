package com.stockly.api;

import com.stockly.api.model.Product;
import com.stockly.api.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateProduct() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Mouse","price":89.90,"quantity":20}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.quantity").value(20));
        assertEquals(1, repository.count());
    }

    @Test
    void shouldFindProductsByName() throws Exception {
        createProduct();
        repository.save(new Product("Keyboard", new BigDecimal("150.00"), 8));

        mockMvc.perform(get("/api/products").param("name", "MOU"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Mouse"));
    }

    @Test
    void shouldUpdateProductWithoutChangingStock() throws Exception {
        Product product = createProduct();
        mockMvc.perform(put("/api/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Wireless Mouse","price":99.90}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Wireless Mouse"))
                .andExpect(jsonPath("$.quantity").value(20));
    }

    @Test
    void shouldAddAndRemoveStock() throws Exception {
        Product product = createProduct();
        mockMvc.perform(patch("/api/products/{id}/stock", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"change\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(25));
        mockMvc.perform(patch("/api/products/{id}/stock", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"change\":-10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(15));
    }

    @Test
    void shouldRejectInsufficientStock() throws Exception {
        Product product = createProduct();
        mockMvc.perform(patch("/api/products/{id}/stock", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"change\":-30}"))
                .andExpect(status().isBadRequest());
        assertEquals(20, repository.findById(product.getId()).orElseThrow().getQuantity());
    }

    @Test
    void shouldRejectInvalidProduct() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","price":-1,"quantity":-5}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDeleteProductAndReturnNotFound() throws Exception {
        Product product = createProduct();
        mockMvc.perform(delete("/api/products/{id}", product.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/products/{id}", product.getId()))
                .andExpect(status().isNotFound());
    }

    private Product createProduct() {
        return repository.save(new Product("Mouse", new BigDecimal("89.90"), 20));
    }
}
