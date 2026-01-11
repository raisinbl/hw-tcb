1. requirement

1.1. Functional
- 2 API POST trả về các thông tin theo yêu cầu
- Giới hạn:  

1.2. Non-Functional
- high performance, resilency, HA, scalability
- no database, no connection, keep simple, clean

2. Architecture

User ==> LB ==> Instance1,2..

Khả năng mở rộng
- Có thể mở rộng bằng cách thêm instance và chia tải từ LB theo các PoolID
- Có thể thêm cache cho giá trị của các pool tuy nhiên không cần đánh giá về tần xuất thay đổi values của các pool


3. API spec

```commandline
curl -X POST http://localhost:8080/pool \
  -H "Content-Type: application/json" \
  -d '{
    "poolId": 123,
    "poolValues": [1, 2, 3, 4, 5]
  }'
```