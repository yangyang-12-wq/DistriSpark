package com.flashsale.paymentservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PaymentProperties.class)
public class KafkaConfig {

    @Bean
    public NewTopic paymentResultTopic(PaymentProperties properties) {
        return new NewTopic(
                properties.getPaymentResultTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }
}
