package com.flashsale.orderservice.config;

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

    @Value("${app.sentinel.submit-order-qps:3}")
    private double submitOrderQps;

    @PostConstruct
    public void loadRules() {
        FlowRule submitOrderRule = new FlowRule("submitSeckillOrder")
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(submitOrderQps);
        FlowRuleManager.loadRules(List.of(submitOrderRule));
    }

    @Bean
    public SentinelResourceAspect sentinelResourceAspect() {
        return new SentinelResourceAspect();
    }
}
