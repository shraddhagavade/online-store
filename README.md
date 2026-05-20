# Online Store API

Spring Boot REST API for managing users and their orders in an online store. The project uses `@JsonView` to expose different JSON representations depending on the endpoint context.

## Features

- CRUD operations for users
- CRUD operations for orders linked to users
- `@JsonView` based responses
  - `UserSummary`: basic user fields only
  - `UserDetails`: user fields plus order details
- Input validation with meaningful error responses
- H2 in-memory database for quick local execution
- Integration tests with MockMvc

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Validation
- H2 Database
- JUnit 5

## API Endpoints

### Users

- `GET /api/users` - list all users without order details
- `GET /api/users/{id}` - get one user with order details
- `POST /api/users` - create a user
- `PUT /api/users/{id}` - update a user
- `DELETE /api/users/{id}` - delete a user

### Orders

- `GET /api/users/{userId}/orders` - list a user's orders
- `POST /api/users/{userId}/orders` - create an order for a user
- `PUT /api/users/{userId}/orders/{orderId}` - update an order
- `DELETE /api/users/{userId}/orders/{orderId}` - delete an order

## Run Locally

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

## Run Tests

```bash
mvn test
```

## Example Requests

### Create user

```json
POST /api/users
{
  "name": "Shraddha Gavade",
  "email": "shraddha@example.com",
  "identifier": "USR-1001"
}
```

### Create order

```json
POST /api/users/1/orders
{
  "products": ["Laptop", "Mouse"],
  "orderTotal": 54999.99,
  "status": "CREATED"
}
```

## GitHub Upload

```bash
git init
git add .
git commit -m "Initial commit for online store API"
git branch -M main
git remote add origin <your-github-repo-url>
git push -u origin main
```
