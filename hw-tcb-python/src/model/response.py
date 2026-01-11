from typing import Any
from dataclasses import dataclass, field
import uuid


@dataclass
class Response:
    """Model for API response"""
    statusCode: int
    message: str
    data: Any = None
    requestId: str = field(default_factory=lambda: str(uuid.uuid4()))
