class RecordNotFoundException(Exception):
    """Exception raised when a pool record is not found"""
    def __init__(self, message: str):
        self.message = message
        super().__init__(self.message)
