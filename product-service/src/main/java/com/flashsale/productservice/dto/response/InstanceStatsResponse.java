package com.flashsale.productservice.dto.response;

public class InstanceStatsResponse {

    private String instanceId;
    private long productDetailRequestCount;
    private long productListRequestCount;

    public InstanceStatsResponse(String instanceId, long productDetailRequestCount, long productListRequestCount) {
        this.instanceId = instanceId;
        this.productDetailRequestCount = productDetailRequestCount;
        this.productListRequestCount = productListRequestCount;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public long getProductDetailRequestCount() {
        return productDetailRequestCount;
    }

    public void setProductDetailRequestCount(long productDetailRequestCount) {
        this.productDetailRequestCount = productDetailRequestCount;
    }

    public long getProductListRequestCount() {
        return productListRequestCount;
    }

    public void setProductListRequestCount(long productListRequestCount) {
        this.productListRequestCount = productListRequestCount;
    }
}
