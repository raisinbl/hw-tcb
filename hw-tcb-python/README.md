# Pool

HTTP service for managing numerical pools and computing quantiles. Built from scratch using Python standard library with focus on performance and thread safety.

## Design Goals

- High performance with optimized data structures
- Thread-safe concurrent operations
- Scalable architecture (stateless design)
- No external dependencies or database
- Built entirely from scratch

## Quick Start

```bash
# Start server
python3 main.py

# Run tests
python3 -m unittest tests/test_pool_service.py -v
```

Server runs on `http://localhost:8080`

## API

### POST /pool
Insert or append values to a pool.

```bash
curl -X POST http://localhost:8080/pool \
  -H "Content-Type: application/json" \
  -d '{"poolId": 1, "poolValues": [10, 20, 30, 40, 50]}'
```

Response: `{"statusCode": 200, "message": "inserted", "data": [], "requestId": "..."}`

- Returns `"inserted"` for new pools
- Returns `"appended"` when adding to existing pools

### POST /quantile
Calculate quantile at specified percentile.

```bash
curl -X POST http://localhost:8080/quantile \
  -H "Content-Type: application/json" \
  -d '{"poolId": 1, "percentile": 50}'
```

Response: `{"statusCode": 200, "message": "success", "data": {"totalElement": 5, "calculatedQuantile": 30.0}, "requestId": "..."}`

Returns 404 if pool doesn't exist.

## Architecture

**Components:**
- `PoolHandler` - HTTP request routing and response formatting
- `PoolService` - Core logic for pool management and quantile calculation
- `Models` - Data classes for requests/responses
- `Exceptions` - Custom error handling

**Key Design Decisions:**

*Performance:*
- In-memory dict storage for O(1) pool lookups
- Sorted lists using Timsort (O(n log n) on insert, O(1) on quantile read)
- No serialization overhead, direct memory ops

*Thread Safety:*
- Lock-based synchronization for data mutations
- All concurrent operations properly protected

*Quantile Algorithm:*
```python
index = (n - 1) * percentile / 100
quantile = sorted_values[round(index)]
```

## Scalability Notes

Current implementation is single-process with thread-based concurrency. For production scale:

- Multiple instances behind load balancer (needs shared state like Redis)
- Shard pool IDs across instances
- Add health check endpoints for monitoring

Stateless design makes horizontal scaling straightforward when needed.

## Trade-offs

Chose simplicity and performance over features:
- No database → zero network latency, simpler deployment
- In-memory only → fast but limited by RAM
- Thread-based → easier to debug than async/multiprocessing
- Standard library only → no dependency management

Data is lost on restart. This is intentional for performance and simplicity.

## Requirements

- Python 3.7+ (for dataclasses)
- No external dependencies

## Project Structure

```
.
├── main.py
├── src/
│   ├── controller/pool_handler.py
│   ├── service/pool_service.py
│   ├── model/
│   └── exception/
└── tests/test_pool_service.py
```
