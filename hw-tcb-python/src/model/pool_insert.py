from typing import List
from dataclasses import dataclass


@dataclass
class PoolInsert:
    """Model for pool insert request"""
    poolId: int
    poolValues: List[int]
