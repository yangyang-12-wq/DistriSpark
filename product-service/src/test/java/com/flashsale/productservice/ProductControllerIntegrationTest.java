package com.flashsale.productservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].productId").value(1));
    }

    @Test
    void shouldGetProductDetailWhenRedisUnavailable() throws Exception {
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.productId").value(1))
                .andExpect(jsonPath("$.data.servedBy").value("product-service-test"))
                .andExpect(jsonPath("$.data.fromCache").value(false));
    }

    @Test
    void shouldUpdateProduct() throws Exception {
        String requestBody = """
                {
                  "productName": "updated-demo-product",
                  "description": "updated by integration test",
                  "price": 5999.00,
                  "seckillPrice": 4999.00,
                  "status": 1,
                  "activityId": 10001,
                  "seckillStartTime": "2026-04-10T20:00:00",
                  "seckillEndTime": "2026-04-10T21:00:00"
                }
                """;

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.productId").value(1))
                .andExpect(jsonPath("$.data.productName").value("updated-demo-product"))
                .andExpect(jsonPath("$.data.fromCache").value(false));
    }

    @Test
    void shouldReturnInstanceStats() throws Exception {
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/products/stats/instance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.instanceId").value("product-service-test"))
                .andExpect(jsonPath("$.data.productDetailRequestCount", greaterThanOrEqualTo(1)));
    }
}
