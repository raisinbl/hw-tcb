package com.tcb.hw;

import com.tcb.hw.exeption.RecordNotFoundException;
import com.tcb.hw.model.PoolInsert;
import com.tcb.hw.model.PoolQuantile;
import com.tcb.hw.model.QuantileResponse;
import com.tcb.hw.service.PoolService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class PoolServiceTest {

    private PoolService poolService;

    @BeforeEach
    public void setUp(){
        poolService = new PoolService();
    }

    @Test
    public void testInsert_NewPool_ShouldInsert()  {
        PoolInsert poolInsert = new PoolInsert(1L, Arrays.asList(5L, 2L, 9L));
        String result = poolService.insert(poolInsert);

        assertEquals("inserted", result);
        assertEquals(Arrays.asList(2L, 5L, 9L), poolService.getMap().get(1L));
    }

    @Test
    public void testInsert_ExistingPool_ShouldAppend() {
        poolService
                .getMap()
                .put(1L, new ArrayList<>(Arrays.asList(1L, 3L)));

        PoolInsert poolInsert = new PoolInsert(1L, Arrays.asList(2L, 6L));
        String result = poolService.insert(poolInsert);

        assertEquals("appended", result);
        assertEquals(Arrays.asList(1L, 2L, 3L, 6L), poolService.getMap().get(1L));
    }

    @Test
    public void testQuantile_ValidRequest_ShouldReturnCorrectQuantile() throws Exception {
        poolService
                .getMap()
                .put(2L, Arrays.asList(10L, 20L, 30L, 40L, 50L));

        PoolQuantile poolQuantile = new PoolQuantile(2L, 50); // median
        QuantileResponse response = poolService.quantile(poolQuantile);

        assertEquals(5, response.getTotalElement());
        assertEquals(30.0, response.getCalculatedQuantile());
    }

    @Test
    public void testQuantile_PoolNotFound_ShouldThrowException() {
        PoolQuantile poolQuantile = new PoolQuantile(3L, 75);

        assertThrows(RecordNotFoundException.class, () -> poolService.quantile(poolQuantile));
    }
}
