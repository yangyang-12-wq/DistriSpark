package com.flashsale.inventoryservice.config;

import com.flashsale.common.mq.StockConfirmCommand;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableKafka
@EnableConfigurationProperties(InventoryProperties.class)
public class KafkaConfig {

    @Bean
    public NewTopic stockConfirmTopic(InventoryProperties properties) {
        return new NewTopic(
                properties.getStockConfirmTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }

    @Bean
    public NewTopic stockConfirmDltTopic(InventoryProperties properties) {
        return new NewTopic(
                properties.getStockConfirmDltTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }

    @Bean
    public NewTopic stockResultTopic(InventoryProperties properties) {
        return new NewTopic(
                properties.getStockResultTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, StockConfirmCommand> kafkaListenerContainerFactory(
            ConsumerFactory<String, StockConfirmCommand> consumerFactory,
            KafkaTemplate<Object, Object> kafkaTemplate,
            InventoryProperties properties) {
        ConcurrentKafkaListenerContainerFactory<String, StockConfirmCommand> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setConcurrency(properties.getConsumerConcurrency());
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);

        long retryCount = Math.max(0, properties.getRetryMaxAttempts() - 1);
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, ex) -> new TopicPartition(properties.getStockConfirmDltTopic(), record.partition())
        );
        factory.setCommonErrorHandler(new DefaultErrorHandler(
                recoverer,
                new FixedBackOff(properties.getRetryBackoffMs(), retryCount)
        ));
        return factory;
    }
}
