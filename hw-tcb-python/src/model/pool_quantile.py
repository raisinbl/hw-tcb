from dataclasses import dataclass


@dataclass
class PoolQuantile:
    """Model for pool quantile request"""
    poolId: int
    percentile: float
