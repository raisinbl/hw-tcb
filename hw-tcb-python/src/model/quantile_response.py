from dataclasses import dataclass


@dataclass
class QuantileResponse:
    """Model for quantile response"""
    totalElement: int
    calculatedQuantile: float
