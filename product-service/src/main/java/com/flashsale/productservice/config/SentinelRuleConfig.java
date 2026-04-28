package com.flashsale.productservice.config;

import com.alibaba.csp.sentinel.annotation.aspectj.SentinelResourceAspect;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SentinelRuleConfig {

    @Value("${app.sentinel.product-detail-qps:5}")
    private double productDetailQps;

    @Value("${app.sentinel.product-list-qps:10}")
    private double productListQps;

    @PostConstruct
    public void loadRules() {
        FlowRule productDetailRule = new FlowRule("productDetail")
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(productDetailQps);
        FlowRule productListRule = new FlowRule("productList")
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(productListQps);
        FlowRuleManager.loadRules(List.of(productDetailRule, productListRule));
    }

    @Bean
    public SentinelResourceAspect sentinelResourceAspect() {
        return new SentinelResourceAspect();
    }
}
