from http.server import HTTPServer
from src.controller.pool_handler import PoolHandler


def main():
    """Main entry point for the application"""
    server_address = ('', 8080)
    httpd = HTTPServer(server_address, PoolHandler)
    
    print("Server is running on http://localhost:8080")
    print("Endpoints:")
    print("  POST /pool - Insert or append values to a pool")
    print("  POST /quantile - Calculate quantile for a pool")
    
    try:
        httpd.serve_forever()
    except KeyboardInterrupt:
        print("\nShutting down server...")
        httpd.shutdown()


if __name__ == "__main__":
    main()
