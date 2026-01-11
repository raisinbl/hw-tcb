package com.tcb.hw.service;

import com.tcb.hw.exeption.RecordNotFoundException;
import com.tcb.hw.model.PoolInsert;
import com.tcb.hw.model.PoolQuantile;
import com.tcb.hw.model.QuantileResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class PoolService {

    private Map<Long, List<Long>> map;

    public PoolService() {
        // init pool with safe thread for demo
        map = new ConcurrentHashMap<>();
    }

    private List<Long> getPoolById(Long poolId){
        return map.getOrDefault(poolId, new ArrayList<>());
    }

    public String insert(PoolInsert pool){

        List<Long> poolValues = getPoolById(pool.getPoolId());

        if (poolValues.isEmpty()){
            List<Long> sortedPoolValues = sortPoolValues(pool.getPoolValues());
            map.put(pool.getPoolId(), sortedPoolValues);
            return "inserted";
        }else {
            poolValues.addAll(pool.getPoolValues());
            List<Long> sortedPoolValues = sortPoolValues(poolValues);
            map.put(pool.getPoolId(), sortedPoolValues);
            return "appended";
        }
    };

    // MAYDO: dùng lib guava có sẵn hàm tính này.
    public QuantileResponse quantile(PoolQuantile poolQuantile) throws RecordNotFoundException {

        float percentile = poolQuantile.getPercentile();

        List<Long> poolValues = getPoolById(poolQuantile.getPoolId());
        if(poolValues.isEmpty()){
            throw new RecordNotFoundException("PoolId not Found");
        }

        double index = (poolValues.size() - 1)*percentile/100.0;
        double quantile = poolValues.get((int) Math.round(index));

        return new QuantileResponse(poolValues.size(), quantile);

    };

    // MAYDO: viết ctdl để insert + sort hiệu quả (dùng TreeSet không được vì nó không được chứa phần tử trùng, có thể dùng TreeMap ?)
    // MAYDO: nội suy đển tính theo distributed (victoria metric) trade-off: đổi lại độ chính xác
    private List<Long> sortPoolValues(List<Long> poolValues){

        Long[] valuesArray = poolValues.toArray(new Long[0]);
        Arrays.parallelSort(valuesArray);
        List<Long> mutableList = new ArrayList<>(Arrays.asList(valuesArray));
        return mutableList;
    }

    public void clearMap(){
        map.clear();
    }

    public Map<Long, List<Long>> getMap() {
        return map;
    }
}
