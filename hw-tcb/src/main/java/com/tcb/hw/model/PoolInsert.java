package com.tcb.hw.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class PoolInsert {

    // Assume that poolId, pool-values is of type long
    @JsonProperty("poolId")
    Long poolId;
    @JsonProperty("poolValues")
    List<Long> poolValues;

    public PoolInsert(Long poolId, List<Long> poolValues) {
        this.poolId = poolId;
        this.poolValues = poolValues;
    }

    public List<Long> getPoolValues() {
        return poolValues;
    }

    public Long getPoolId() {
        return poolId;
    }
}
