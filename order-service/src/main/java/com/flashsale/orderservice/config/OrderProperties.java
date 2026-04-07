package com.flashsale.orderservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.order")
public class OrderProperties {

    private String productServiceBaseUrl;
    private String inventoryServiceBaseUrl;
    private String paymentServiceBaseUrl;
    private Integer purchaseLimit = 1;
    private String stockConfirmTopic;
    private String stockResultTopic;
    private String stockResultDltTopic;
    private String paymentResultTopic;
    private String paymentResultDltTopic;
    private int topicPartitions = 3;
    private short topicReplicas = 1;
    private int consumerConcurrency = 1;
    private long retryMaxAttempts = 3;
    private long retryBackoffMs = 1000;
    private SnowflakeProperties snowflake = new SnowflakeProperties();

    public String getProductServiceBaseUrl() {
        return productServiceBaseUrl;
    }

    public void setProductServiceBaseUrl(String productServiceBaseUrl) {
        this.productServiceBaseUrl = productServiceBaseUrl;
    }

    public String getInventoryServiceBaseUrl() {
        return inventoryServiceBaseUrl;
    }

    public void setInventoryServiceBaseUrl(String inventoryServiceBaseUrl) {
        this.inventoryServiceBaseUrl = inventoryServiceBaseUrl;
    }

    public String getPaymentServiceBaseUrl() {
        return paymentServiceBaseUrl;
    }

    public void setPaymentServiceBaseUrl(String paymentServiceBaseUrl) {
        this.paymentServiceBaseUrl = paymentServiceBaseUrl;
    }

    public Integer getPurchaseLimit() {
        return purchaseLimit;
    }

    public void setPurchaseLimit(Integer purchaseLimit) {
        this.purchaseLimit = purchaseLimit;
    }

    public String getStockConfirmTopic() {
        return stockConfirmTopic;
    }

    public void setStockConfirmTopic(String stockConfirmTopic) {
        this.stockConfirmTopic = stockConfirmTopic;
    }

    public String getStockResultTopic() {
        return stockResultTopic;
    }

    public void setStockResultTopic(String stockResultTopic) {
        this.stockResultTopic = stockResultTopic;
    }

    public String getStockResultDltTopic() {
        return stockResultDltTopic;
    }

    public void setStockResultDltTopic(String stockResultDltTopic) {
        this.stockResultDltTopic = stockResultDltTopic;
    }

    public String getPaymentResultTopic() {
        return paymentResultTopic;
    }

    public void setPaymentResultTopic(String paymentResultTopic) {
        this.paymentResultTopic = paymentResultTopic;
    }

    public String getPaymentResultDltTopic() {
        return paymentResultDltTopic;
    }

    public void setPaymentResultDltTopic(String paymentResultDltTopic) {
        this.paymentResultDltTopic = paymentResultDltTopic;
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

    public int getConsumerConcurrency() {
        return consumerConcurrency;
    }

    public void setConsumerConcurrency(int consumerConcurrency) {
        this.consumerConcurrency = consumerConcurrency;
    }

    public long getRetryMaxAttempts() {
        return retryMaxAttempts;
    }

    public void setRetryMaxAttempts(long retryMaxAttempts) {
        this.retryMaxAttempts = retryMaxAttempts;
    }

    public long getRetryBackoffMs() {
        return retryBackoffMs;
    }

    public void setRetryBackoffMs(long retryBackoffMs) {
        this.retryBackoffMs = retryBackoffMs;
    }

    public SnowflakeProperties getSnowflake() {
        return snowflake;
    }

    public void setSnowflake(SnowflakeProperties snowflake) {
        this.snowflake = snowflake;
    }

    public static class SnowflakeProperties {

        private long workerId = 1L;
        private long datacenterId = 1L;

        public long getWorkerId() {
            return workerId;
        }

        public void setWorkerId(long workerId) {
            this.workerId = workerId;
        }

        public long getDatacenterId() {
            return datacenterId;
        }

        public void setDatacenterId(long datacenterId) {
            this.datacenterId = datacenterId;
        }
    }
}
