package com.flashsale.orderservice.config;

import com.flashsale.common.mq.PaymentResultEvent;
import com.flashsale.common.mq.StockResultEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.Map;

@Configuration
@EnableKafka
public class KafkaConfig {

    @Bean
    public NewTopic stockConfirmTopic(OrderProperties properties) {
        return new NewTopic(
                properties.getStockConfirmTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }

    @Bean
    public NewTopic stockResultTopic(OrderProperties properties) {
        return new NewTopic(
                properties.getStockResultTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }

    @Bean
    public NewTopic stockResultDeadLetterTopic(OrderProperties properties) {
        return new NewTopic(
                properties.getStockResultDltTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }

    @Bean
    public NewTopic paymentResultTopic(OrderProperties properties) {
        return new NewTopic(
                properties.getPaymentResultTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }

    @Bean
    public NewTopic paymentResultDeadLetterTopic(OrderProperties properties) {
        return new NewTopic(
                properties.getPaymentResultDltTopic(),
                properties.getTopicPartitions(),
                properties.getTopicReplicas()
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, StockResultEvent> stockResultKafkaListenerContainerFactory(
            KafkaProperties kafkaProperties,
            KafkaTemplate<Object, Object> kafkaTemplate,
            OrderProperties properties) {
        return buildFactory(
                kafkaProperties,
                kafkaTemplate,
                properties,
                StockResultEvent.class,
                properties.getStockResultDltTopic()
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, StockResultEvent> stockResultDeadLetterKafkaListenerContainerFactory(
            KafkaProperties kafkaProperties,
            OrderProperties properties) {
        return buildFactory(kafkaProperties, null, properties, StockResultEvent.class, null);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentResultEvent> paymentResultKafkaListenerContainerFactory(
            KafkaProperties kafkaProperties,
            KafkaTemplate<Object, Object> kafkaTemplate,
            OrderProperties properties) {
        return buildFactory(
                kafkaProperties,
                kafkaTemplate,
                properties,
                PaymentResultEvent.class,
                properties.getPaymentResultDltTopic()
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentResultEvent> paymentResultDeadLetterKafkaListenerContainerFactory(
            KafkaProperties kafkaProperties,
            OrderProperties properties) {
        return buildFactory(kafkaProperties, null, properties, PaymentResultEvent.class, null);
    }

    private <T> ConcurrentKafkaListenerContainerFactory<String, T> buildFactory(
            KafkaProperties kafkaProperties,
            KafkaTemplate<Object, Object> kafkaTemplate,
            OrderProperties properties,
            Class<T> valueType,
            String deadLetterTopic) {
        ConcurrentKafkaListenerContainerFactory<String, T> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(buildConsumerFactory(kafkaProperties, valueType));
        factory.setConcurrency(properties.getConsumerConcurrency());
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);

        if (deadLetterTopic != null && kafkaTemplate != null) {
            long retryCount = Math.max(0, properties.getRetryMaxAttempts() - 1);
            DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                    kafkaTemplate,
                    (record, ex) -> new TopicPartition(deadLetterTopic, record.partition())
            );
            factory.setCommonErrorHandler(new DefaultErrorHandler(
                    recoverer,
                    new FixedBackOff(properties.getRetryBackoffMs(), retryCount)
            ));
        }
        return factory;
    }

    private <T> ConsumerFactory<String, T> buildConsumerFactory(KafkaProperties kafkaProperties, Class<T> valueType) {
        Map<String, Object> consumerProperties = kafkaProperties.buildConsumerProperties(null);
        JsonDeserializer<T> valueDeserializer = new JsonDeserializer<>(valueType);
        valueDeserializer.addTrustedPackages("com.flashsale.common.mq");
        valueDeserializer.setUseTypeHeaders(false);
        return new DefaultKafkaConsumerFactory<>(
                consumerProperties,
                new StringDeserializer(),
                valueDeserializer
        );
    }
}
