import unittest
from src.service.pool_service import PoolService
from src.model.pool_insert import PoolInsert
from src.model.pool_quantile import PoolQuantile
from src.exception.record_not_found_exception import RecordNotFoundException


class PoolServiceTest(unittest.TestCase):
    """Test cases for PoolService"""
    
    def setUp(self):
        """Set up test fixtures"""
        self.pool_service = PoolService()
    
    def test_insert_new_pool_should_insert(self):
        """Test inserting a new pool"""
        pool_insert = PoolInsert(poolId=1, poolValues=[5, 2, 9])
        result = self.pool_service.insert(pool_insert)
        
        self.assertEqual("inserted", result)
        self.assertEqual([2, 5, 9], self.pool_service.get_map()[1])
    
    def test_insert_existing_pool_should_append(self):
        """Test appending to an existing pool"""
        # Pre-populate the pool
        self.pool_service.get_map()[1] = [1, 3]
        
        pool_insert = PoolInsert(poolId=1, poolValues=[2, 6])
        result = self.pool_service.insert(pool_insert)
        
        self.assertEqual("appended", result)
        self.assertEqual([1, 2, 3, 6], self.pool_service.get_map()[1])
    
    def test_quantile_valid_request_should_return_correct_quantile(self):
        """Test calculating quantile with valid request"""
        # Pre-populate the pool
        self.pool_service.get_map()[2] = [10, 20, 30, 40, 50]
        
        pool_quantile = PoolQuantile(poolId=2, percentile=50)  # median
        response = self.pool_service.quantile(pool_quantile)
        
        self.assertEqual(5, response.totalElement)
        self.assertEqual(30.0, response.calculatedQuantile)
    
    def test_quantile_pool_not_found_should_throw_exception(self):
        """Test quantile calculation when pool is not found"""
        pool_quantile = PoolQuantile(poolId=3, percentile=75)
        
        with self.assertRaises(RecordNotFoundException):
            self.pool_service.quantile(pool_quantile)
    
    def test_clear_map(self):
        """Test clearing the map"""
        self.pool_service.get_map()[1] = [1, 2, 3]
        self.pool_service.clear_map()
        
        self.assertEqual({}, self.pool_service.get_map())


if __name__ == '__main__':
    unittest.main()
