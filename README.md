# Koerber-Pharma-assignment

There are two Spring Boot modules: inventory-service (manages product batches, reservation strategies and REST API) and
order-service (accepts orders and calls InventoryClient to reserve inventory).
Both are standard Maven Spring Boot apps with JUnit5 + Mockito tests and can be built/run independently

## How to build, test and run each module

1. Build both modules (from project root)
    - mvn clean package
2. Run unit + integration tests for a single module  (from project root)
    - mvn test
3. Run a module using Maven (Spring Boot plugin)  
    - inventory-service:
       - mvn spring-boot:run
    - order-service:
      - mvn spring-boot:run
4. To do a full install to package and run the tests for both modules (from project root)
    - mvn clean install
---
Note: inventory-service runs on port 8081, order-service on port 8080 by default, as it is mentioned in application.yaml files
---

## API Endpoints
### inventory-service
- POST /inventory/update - update the inventory with new product for new orders being created
- GET /inventory/{productId} - Return list of batches for a given productId

### order-service
- POST /orders - create a new order and reserve the inventory by calling inventory service

Swagger UI for both services is available at:
- inventory-service: http://localhost:8081/swagger-ui/index.html
- order-service: http://localhost:8080/swagger-ui/index.html

H2 console for both services is available at:
- inventory-service: http://localhost:8081/h2-console
  - Input for login:
    - Driver Class: org.h2.Driver
    - JDBC URL: jdbc:h2:mem:inventorydb
    - User Name: sa
    - Password: (leave blank)
- order-service: http://localhost:8080/h2-console
  - Input for login:
     - Driver Class: org.h2.Driver
     - JDBC URL: jdbc:h2:mem:orderdb
     - User Name: sa
     - Password: (leave blank)

## Testing instructions
1. Start Both Applications
   - Start inventory-service first (port 8081)
   - Then start order-service (port 8080)
2. Use Postman or swagger-ui to test the endpoints
   - Refer below sections for sample requests/response
3. To verify if the order is created and inventory is reserved, check the H2 console for both services
4. Verify Order Creation
   - After placing an order, check the H2 console of order-service to see if the order is created successfully.
   - Query: `SELECT * FROM orders where product_id = '<productIdFromRequest>;`
5. Verify Inventory Update
   - After placing an order, check the H2 console of inventory-service to see if the inventory is updated successfully.
   - Query: `SELECT * FROM inventory_batch where product_id = '<productIdFromRequest>';`

## Sample Requests and Responses
### inventory-service
#### GET /inventory/{productId}
- Response Body (Successfully retrieved inventory for productId 123): 
- HttpStatus: 200 OK
```json
{
   "productId": 123,
   "productName": "Headphones",
   "batches": [
      {
         "batchId": 2,
         "quantity": 10,
         "expiryDate": "2025-12-21"
      },
      {
         "batchId": 5,
         "quantity": 27,
         "expiryDate": "2026-02-21"
      }
   ]
}
```
- Response Body (Product not found for productId 123):
- HttpStatus: 404 NOT FOUND
```json
{
   "productId": 123,
   "error": "Product with id 123 not found."
}
```
#### POST /inventory/update
- Request Body:
```json
{
   "productId": 123,
   "quantity": 50
}
```
- Response Body (Successfully updated inventory):
- HttpStatus: 200 OK
```json
{
  "productId": 123,
  "productName": "Headphones",
  "reservedFromBatchIds": [
    2,4,6
  ],
  "message": "Inventory reserved"
}
```
- Response Body (Product not found for productId 123):
- HttpStatus: 404 NOT FOUND
```json
{
   "productId": 123,
   "error": "Product with id 123 not found."
}
```
- Response Body (Insufficient inventory):
- HttpStatus: 409 CONFLICT
```json
{
  "productId": 1001,
  "error": "Insufficient inventory"
}
```

### order-service
#### POST /orders
- Request Body:
```json
{
   "productId": 123,
   "quantity": 30
}
```
- Response Body (Successfully created order):
- HttpStatus: 201 CREATED
```json
{
  "orderId": 111,
  "productId": 123,
  "productName": "Headphones",
  "quantity": 30,
  "status": "PLACED",
  "reservedFromBatchIds": [
    2,4,5
  ],
  "message": "Order placed. Inventory reserved."
}
```
- Response Body (Product not found for productId 123):
- HttpStatus: 404 NOT FOUND
```json
{
   "productId": 123,
   "error": "Product with id 123 not found."
}
```
- Response Body (Insufficient inventory):
- HttpStatus: 409 CONFLICT
```json
{
  "productId": 1001,
  "error": "Insufficient inventory"
}
```

For more details, please refer to the API documentation available in the Swagger UI for each service.