# SmartCart MongoDB Database Schema

Database Name: `smartcart`

All currency fields use Java `BigDecimal` mapped to MongoDB `Decimal128` via `@Field(targetType = FieldType.DECIMAL128)` and `MongoConfig` custom converters so numeric filtering and sorting (`price >= minPrice`, `price <= maxPrice`) work accurately.

## Collections

### 1. `users`
- Indexes: `email` (unique)
```json
{
  "_id": "ObjectId",
  "fullName": "Aarav Sharma",
  "email": "customer@smartcart.com",
  "password": "$2a$10$hashed_bcrypt_password",
  "role": "CUSTOMER",
  "createdAt": "2026-12-04T10:00:00Z"
}
```

### 2. `categories`
- Indexes: `name` (unique), `active`
```json
{
  "_id": "ObjectId",
  "name": "Electronics",
  "description": "Smartphones, tablets, and everyday personal tech devices.",
  "active": true
}
```

### 3. `products`
- Indexes: `name`, `categoryId`, `active`
- Relationship: `categoryId` references `categories._id`
```json
{
  "_id": "ObjectId",
  "name": "AirPulse Wireless Earbuds",
  "description": "Compact TWS Bluetooth 5.3 earbuds...",
  "price": { "$numberDecimal": "1499.00" },
  "stockQuantity": 60,
  "imageUrl": "https://images.unsplash.com/...",
  "categoryId": "category_object_id",
  "featured": true,
  "active": true,
  "createdAt": "2026-12-04T10:00:00Z",
  "updatedAt": "2026-12-04T10:00:00Z"
}
```

### 4. `carts`
- Indexes: `userId` (unique)
- Relationship: `userId` references `users._id`; `items` are embedded documents referencing `products._id`
```json
{
  "_id": "ObjectId",
  "userId": "user_object_id",
  "items": [
    {
      "productId": "product_object_id",
      "quantity": 2
    }
  ],
  "updatedAt": "2026-12-04T10:00:00Z"
}
```

### 5. `orders`
- Indexes: `orderNumber` (unique), `userId`
- Relationship: `userId` references `users._id`; `items` are embedded snapshot documents
```json
{
  "_id": "ObjectId",
  "orderNumber": "ORD123456789",
  "userId": "user_object_id",
  "customerName": "Aarav Sharma",
  "customerEmail": "customer@smartcart.com",
  "contactPhone": "+91 9876543210",
  "paymentMethod": "COD",
  "items": [
    {
      "productId": "product_object_id",
      "productName": "AirPulse Wireless Earbuds",
      "unitPrice": { "$numberDecimal": "1499.00" },
      "quantity": 2,
      "lineTotal": { "$numberDecimal": "2998.00" }
    }
  ],
  "subtotal": { "$numberDecimal": "2998.00" },
  "shippingFee": { "$numberDecimal": "0.00" },
  "total": { "$numberDecimal": "2998.00" },
  "shippingAddress": "123 MG Road, Bengaluru, 560001",
  "status": "PLACED",
  "createdAt": "2026-12-04T10:00:00Z",
  "updatedAt": "2026-12-04T10:00:00Z"
}
```
