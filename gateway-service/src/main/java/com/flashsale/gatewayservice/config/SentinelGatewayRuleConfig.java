package com.flashsale.gatewayservice.config;

import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayFlowRule;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayRuleManager;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class SentinelGatewayRuleConfig {

    @Value("${app.gateway.flow.product-count:20}")
    private int productCount;

    @Value("${app.gateway.flow.order-count:10}")
    private int orderCount;

    @PostConstruct
    public void initGatewayRules() {
        Set<GatewayFlowRule> rules = new HashSet<>();
        rules.add(new GatewayFlowRule("product-service").setCount(productCount).setIntervalSec(1));
        rules.add(new GatewayFlowRule("order-service").setCount(orderCount).setIntervalSec(1));
        GatewayRuleManager.loadRules(rules);
    }
}
