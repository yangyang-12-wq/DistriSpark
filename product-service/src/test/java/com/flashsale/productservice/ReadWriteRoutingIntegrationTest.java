package com.flashsale.productservice;

import com.flashsale.productservice.dto.request.UpdateProductRequest;
import com.flashsale.productservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
@DirtiesContext
class ReadWriteRoutingIntegrationTest {

    @Autowired
    private ProductService productService;

    @Test
    void shouldLogReadAndWriteRouting(CapturedOutput output) {
        productService.listProducts();

        UpdateProductRequest request = new UpdateProductRequest();
        request.setProductName("routing-check-product");
        request.setDescription("routing-check");
        request.setPrice(new BigDecimal("123.00"));
        request.setSeckillPrice(new BigDecimal("100.00"));
        request.setStatus(1);
        productService.updateProduct(1L, request);

        assertThat(output.getOut()).contains("Route data source -> SLAVE");
        assertThat(output.getOut()).contains("listProducts");
        assertThat(output.getOut()).contains("Route data source -> MASTER");
        assertThat(output.getOut()).contains("updateProduct");
    }
}
