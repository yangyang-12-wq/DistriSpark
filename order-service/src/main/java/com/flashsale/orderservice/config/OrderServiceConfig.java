package com.flashsale.orderservice.config;

import com.flashsale.orderservice.support.SnowflakeIdGenerator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(OrderProperties.class)
public class OrderServiceConfig {

    @Bean
    public SnowflakeIdGenerator snowflakeIdGenerator(OrderProperties properties) {
        return new SnowflakeIdGenerator(
                properties.getSnowflake().getWorkerId(),
                properties.getSnowflake().getDatacenterId()
        );
    }
}
