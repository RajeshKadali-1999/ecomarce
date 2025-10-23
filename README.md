Full E-Commerce microservices sample (multi-module Maven).
Services:
- product-service (8081)
- order-service (8082) -> publishes orders.placed to Kafka
- inventory-service (8083) -> consumes orders.placed
- notification-service (8084) -> consumes orders.placed
- auth-service (9090) -> /auth/login returns JWT token (demo/demo123)
- api-gateway (8080) -> routes requests and enforces JWT via simple filter

Requirements to test choreography:
- Docker (to run Kafka via docker-compose.yml)
- JDK 17, Maven

Quick run:
1. Start Kafka: docker compose up -d
2. Build: mvn -DskipTests clean install
3. Start services (each in separate terminals):
   mvn -f product-service spring-boot:run
   mvn -f order-service spring-boot:run
   mvn -f inventory-service spring-boot:run
   mvn -f notification-service spring-boot:run
   mvn -f auth-service spring-boot:run
   mvn -f api-gateway spring-boot:run

Get token:
POST http://localhost:9090/auth/login  {"username":"demo","password":"demo123"}
Use returned token as: Authorization: Bearer <token>
Call via gateway: GET http://localhost:8080/api/products
Place order via gateway: POST http://localhost:8080/api/orders (with JSON body)
