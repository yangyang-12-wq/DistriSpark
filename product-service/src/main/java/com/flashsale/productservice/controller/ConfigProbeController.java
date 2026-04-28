package com.flashsale.productservice.controller;

import com.flashsale.common.response.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RefreshScope
@RestController
@RequestMapping("/api/products/config")
public class ConfigProbeController {

    @Value("${app.nacos.dynamic-message:product-local-message}")
    private String dynamicMessage;

    @GetMapping("/nacos")
    public ApiResponse<Map<String, String>> getNacosConfig() {
        return ApiResponse.success(Map.of("dynamicMessage", dynamicMessage));
    }
}
