package com.flashsale.paymentservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.payment")
public class PaymentProperties {

    private String paymentResultTopic;
    private int topicPartitions = 3;
    private short topicReplicas = 1;
    private int notifyRetryBatchSize = 20;
    private long notifyRetryDelayMs = 10000;

    public String getPaymentResultTopic() {
        return paymentResultTopic;
    }

    public void setPaymentResultTopic(String paymentResultTopic) {
        this.paymentResultTopic = paymentResultTopic;
    }

    public int getTopicPartitions() {
        return topicPartitions;
    }

    public void setTopicPartitions(int topicPartitions) {
        this.topicPartitions = topicPartitions;
    }

    public short getTopicReplicas() {
        return topicReplicas;
    }

    public void setTopicReplicas(short topicReplicas) {
        this.topicReplicas = topicReplicas;
    }

    public int getNotifyRetryBatchSize() {
        return notifyRetryBatchSize;
    }

    public void setNotifyRetryBatchSize(int notifyRetryBatchSize) {
        this.notifyRetryBatchSize = notifyRetryBatchSize;
    }

    public long getNotifyRetryDelayMs() {
        return notifyRetryDelayMs;
    }

    public void setNotifyRetryDelayMs(long notifyRetryDelayMs) {
        this.notifyRetryDelayMs = notifyRetryDelayMs;
    }
}
