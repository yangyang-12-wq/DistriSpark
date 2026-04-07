package com.flashsale.inventoryservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.inventory")
public class InventoryProperties {

    private String stockKeyPrefix;
    private String userLimitKeyPrefix;
    private int purchaseLimit = 1;
    private long stockCacheTtlHours = 24;
    private String stockConfirmTopic;
    private String stockConfirmDltTopic;
    private String stockResultTopic;
    private int topicPartitions = 3;
    private short topicReplicas = 1;
    private int consumerConcurrency = 1;
    private long retryMaxAttempts = 3;
    private long retryBackoffMs = 1000;
    private int resultRetryBatchSize = 20;
    private long resultRetryDelayMs = 10000;

    public String getStockKeyPrefix() {
        return stockKeyPrefix;
    }

    public void setStockKeyPrefix(String stockKeyPrefix) {
        this.stockKeyPrefix = stockKeyPrefix;
    }

    public String getUserLimitKeyPrefix() {
        return userLimitKeyPrefix;
    }

    public void setUserLimitKeyPrefix(String userLimitKeyPrefix) {
        this.userLimitKeyPrefix = userLimitKeyPrefix;
    }

    public int getPurchaseLimit() {
        return purchaseLimit;
    }

    public void setPurchaseLimit(int purchaseLimit) {
        this.purchaseLimit = purchaseLimit;
    }

    public long getStockCacheTtlHours() {
        return stockCacheTtlHours;
    }

    public void setStockCacheTtlHours(long stockCacheTtlHours) {
        this.stockCacheTtlHours = stockCacheTtlHours;
    }

    public String getStockConfirmTopic() {
        return stockConfirmTopic;
    }

    public void setStockConfirmTopic(String stockConfirmTopic) {
        this.stockConfirmTopic = stockConfirmTopic;
    }

    public String getStockConfirmDltTopic() {
        return stockConfirmDltTopic;
    }

    public void setStockConfirmDltTopic(String stockConfirmDltTopic) {
        this.stockConfirmDltTopic = stockConfirmDltTopic;
    }

    public String getStockResultTopic() {
        return stockResultTopic;
    }

    public void setStockResultTopic(String stockResultTopic) {
        this.stockResultTopic = stockResultTopic;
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

    public int getResultRetryBatchSize() {
        return resultRetryBatchSize;
    }

    public void setResultRetryBatchSize(int resultRetryBatchSize) {
        this.resultRetryBatchSize = resultRetryBatchSize;
    }

    public long getResultRetryDelayMs() {
        return resultRetryDelayMs;
    }

    public void setResultRetryDelayMs(long resultRetryDelayMs) {
        this.resultRetryDelayMs = resultRetryDelayMs;
    }
}
