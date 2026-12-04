# SmartCart REST API Reference

Base URL: `http://localhost:8080/api`  
Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Protected endpoints expect:
```http
Authorization: Bearer <jwt_token>
```

---

## 1. Authentication (`/api/auth`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a new `CUSTOMER` account and return JWT |
| `POST` | `/api/auth/login` | Public | Authenticate user and return JWT |
| `GET` | `/api/auth/me` | Authenticated | Return current authenticated user profile |

### Example: `POST /api/auth/register`
```json
{
  "fullName": "Aarav Sharma",
  "email": "aarav@example.com",
  "password": "Password@123",
  "confirmPassword": "Password@123"
}
```

---

## 2. Products & Categories (`/api/products`, `/api/categories`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/categories` | Public | List all active categories |
| `GET` | `/api/products` | Public | Paginated & filtered active products (`query`, `categoryId`, `minPrice`, `maxPrice`, `sort`, `page`, `size`) |
| `GET` | `/api/products/search` | Public | Alias for product search (`q` or `query`) |
| `GET` | `/api/products/featured` | Public | Featured active products |
| `GET` | `/api/products/latest` | Public | Latest active products |
| `GET` | `/api/products/{id}` | Public | Single active product details |

---

## 3. Shopping Cart (`/api/cart`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/cart` | Authenticated | Get current user's cart and backend-computed totals |
| `POST` | `/api/cart/items` | Authenticated | Add product to cart (`{ "productId": "...", "quantity": 1 }`) |
| `PATCH` | `/api/cart/items/{productId}` | Authenticated | Update quantity (`{ "quantity": 2 }`) |
| `DELETE` | `/api/cart/items/{productId}` | Authenticated | Remove item from cart |

---

## 4. Customer Orders (`/api/orders`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/orders/checkout` | Authenticated | Validate stock, reserve inventory, calculate totals, place order, clear cart |
| `GET` | `/api/orders/my` | Authenticated | List current customer's orders |
| `GET` | `/api/orders/{id}` | Authenticated | View order details (ownership verified) |

### Example: `POST /api/orders/checkout`
```json
{
  "shippingAddress": "123 MG Road, Bengaluru, Karnataka 560001",
  "contactPhone": "+91 9876543210",
  "paymentMethod": "COD"
}
```
Allowed demo `paymentMethod` values: `COD`, `DEMO_CARD`, `DEMO_UPI`.

---

## 5. Admin Management (`/api/admin`) — Requires `ROLE_ADMIN`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/admin/dashboard` | Store metrics (products, customers, orders, total sales, recent orders) |
| `GET` | `/api/admin/customers` | List registered users |
| `GET` | `/api/admin/categories` | List all categories (active & inactive) |
| `POST` | `/api/admin/categories` | Create a category |
| `PUT` | `/api/admin/categories/{id}` | Update a category |
| `PATCH` | `/api/admin/categories/{id}/status?active=true\|false` | Activate or deactivate a category |
| `GET` | `/api/admin/products` | Paginated list of all products |
| `GET` | `/api/admin/products/{id}` | Get product details for editing |
| `POST` | `/api/admin/products` | Create a product |
| `PUT` | `/api/admin/products/{id}` | Update a product |
| `PATCH` | `/api/admin/products/{id}/stock` | Update product stock quantity |
| `PATCH` | `/api/admin/products/{id}/status?active=true\|false` | Activate or deactivate a product |
| `DELETE` | `/api/admin/products/{id}` | Soft-deactivate a product |
| `GET` | `/api/admin/orders` | Paginated list of all customer orders |
| `GET` | `/api/admin/orders/{id}` | Get any order details |
| `PATCH` | `/api/admin/orders/{id}/status` | Update order status (`PLACED -> CONFIRMED -> PROCESSING -> SHIPPED -> DELIVERED`, or `CANCELLED` before shipping/delivery) |

---

## 6. AI Shopping Assistant (`/api/ai`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/ai/assistant` | Public | Natural-language product search, recommendations, comparisons, and store policy answers |

### Example Request & Response
```json
// POST /api/ai/assistant
{
  "message": "Suggest a laptop bag under 2000 rupees"
}
```
```json
{
  "answer": "Here are the matching products currently available in SmartCart...",
  "referencedProductIds": ["..."],
  "products": [
    {
      "id": "...",
      "name": "UrbanShield 15.6-inch Laptop Backpack",
      "categoryName": "Travel & Bags",
      "price": 1699.00,
      "stockQuantity": 55,
      "imageUrl": "https://..."
    }
  ],
  "aiModelUsed": true
}
```
