from http.server import BaseHTTPRequestHandler
import json
from src.model.pool_insert import PoolInsert
from src.model.pool_quantile import PoolQuantile
from src.model.response import Response
from src.service.pool_service import PoolService
from src.exception.record_not_found_exception import RecordNotFoundException


class PoolHandler(BaseHTTPRequestHandler):
    """HTTP request handler for pool operations"""
    
    # Class-level pool service (shared across all handler instances)
    pool_service = PoolService()
    
    def _set_headers(self, status_code: int):
        """Set response headers"""
        self.send_response(status_code)
        self.send_header('Content-Type', 'application/json')
        self.end_headers()
    
    def _build_response(self, response: Response, code: int):
        """Build and send JSON response"""
        try:
            self._set_headers(code)
            # Convert dataclass to dict for JSON serialization
            response_dict = {
                'statusCode': response.statusCode,
                'message': response.message,
                'data': response.data,
                'requestId': response.requestId
            }
            json_response = json.dumps(response_dict)
            self.wfile.write(json_response.encode('utf-8'))
        except Exception as e:
            print(f"Error building response: {e}")
    
    def do_POST(self):
        """Handle POST requests"""
        if self.path == '/pool':
            self.handle_pool()
        elif self.path == '/quantile':
            self.handle_quantile()
        else:
            response = Response(404, "Not Found", [])
            self._build_response(response, 404)
    
    def handle_pool(self):
        """Handle /pool endpoint"""
        try:
            # Read request body
            content_length = int(self.headers['Content-Length'])
            post_data = self.rfile.read(content_length)
            
            # Parse JSON
            data = json.loads(post_data.decode('utf-8'))
            pool = PoolInsert(
                poolId=data['poolId'],
                poolValues=data['poolValues']
            )
            
            # Process request
            result = self.pool_service.insert(pool)
            
            # Send response
            response = Response(200, result, [])
            self._build_response(response, 200)
            
        except Exception as e:
            print(f"Error in handle_pool: {e}")
            response = Response(500, str(e), [])
            self._build_response(response, 500)
    
    def handle_quantile(self):
        """Handle /quantile endpoint"""
        try:
            # Read request body
            content_length = int(self.headers['Content-Length'])
            post_data = self.rfile.read(content_length)
            
            # Parse JSON
            data = json.loads(post_data.decode('utf-8'))
            pool_quantile = PoolQuantile(
                poolId=data['poolId'],
                percentile=data['percentile']
            )
            
            # Process request
            result = self.pool_service.quantile(pool_quantile)
            
            # Convert result to dict
            result_dict = {
                'totalElement': result.totalElement,
                'calculatedQuantile': result.calculatedQuantile
            }
            
            # Send response
            response = Response(200, "success", result_dict)
            self._build_response(response, 200)
            
        except RecordNotFoundException as e:
            print(f"Record not found: {e}")
            response = Response(404, str(e), [])
            self._build_response(response, 404)
            
        except Exception as e:
            print(f"Error in handle_quantile: {e}")
            response = Response(500, str(e), [])
            self._build_response(response, 500)
    
    def log_message(self, format, *args):
        """Override to customize logging"""
        print(f"{self.address_string()} - {format % args}")
