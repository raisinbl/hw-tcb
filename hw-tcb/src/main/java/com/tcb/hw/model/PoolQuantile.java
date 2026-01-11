package com.tcb.hw.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PoolQuantile {

    @JsonProperty("poolId")
    Long poolId;
    @JsonProperty("percentile")
    float percentile;

    public PoolQuantile(Long poolId, float percentile) {
        this.poolId = poolId;
        this.percentile = percentile;
    }

    public float getPercentile() {
        return percentile;
    }

    public Long getPoolId() {
        return poolId;
    }
}
