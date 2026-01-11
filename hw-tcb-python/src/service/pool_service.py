from typing import Dict, List
from threading import Lock
from src.model.pool_insert import PoolInsert
from src.model.pool_quantile import PoolQuantile
from src.model.quantile_response import QuantileResponse
from src.exception.record_not_found_exception import RecordNotFoundException


class PoolService:
    """Service for managing pools and calculating quantiles"""
    
    def __init__(self):
        # Thread-safe dictionary for storing pools
        self._map: Dict[int, List[int]] = {}
        self._lock = Lock()
    
    def _get_pool_by_id(self, pool_id: int) -> List[int]:
        """Get pool by ID, return empty list if not found"""
        return self._map.get(pool_id, [])
    
    def insert(self, pool: PoolInsert) -> str:
        """
        Insert or append values to a pool
        
        Args:
            pool: PoolInsert object containing poolId and poolValues
            
        Returns:
            "inserted" if new pool was created, "appended" if values were added to existing pool
        """
        with self._lock:
            pool_values = self._get_pool_by_id(pool.poolId)
            
            if not pool_values:
                sorted_pool_values = self._sort_pool_values(pool.poolValues)
                self._map[pool.poolId] = sorted_pool_values
                return "inserted"
            else:
                pool_values.extend(pool.poolValues)
                sorted_pool_values = self._sort_pool_values(pool_values)
                self._map[pool.poolId] = sorted_pool_values
                return "appended"
    
    def quantile(self, pool_quantile: PoolQuantile) -> QuantileResponse:
        """
        Calculate quantile for a pool
        
        Args:
            pool_quantile: PoolQuantile object containing poolId and percentile
            
        Returns:
            QuantileResponse with totalElement and calculatedQuantile
            
        Raises:
            RecordNotFoundException: if poolId is not found
        """
        percentile = pool_quantile.percentile
        
        with self._lock:
            pool_values = self._get_pool_by_id(pool_quantile.poolId)
            
            if not pool_values:
                raise RecordNotFoundException("PoolId not Found")
            
            # Calculate quantile using the same algorithm as Java version
            index = (len(pool_values) - 1) * percentile / 100.0
            quantile_value = pool_values[round(index)]
            
            return QuantileResponse(
                totalElement=len(pool_values),
                calculatedQuantile=float(quantile_value)
            )
    
    def _sort_pool_values(self, pool_values: List[int]) -> List[int]:
        """
        Sort pool values
        
        Args:
            pool_values: List of values to sort
            
        Returns:
            Sorted list of values
        """
        return sorted(pool_values)
    
    def clear_map(self):
        """Clear all pools (for testing)"""
        with self._lock:
            self._map.clear()
    
    def get_map(self) -> Dict[int, List[int]]:
        """Get the internal map (for testing)"""
        return self._map
