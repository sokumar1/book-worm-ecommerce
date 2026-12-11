# Book Worm E-Commerce API – OpenAPI Contract

This document is the authoritative API contract for the **Book Worm** e-bookstore platform.
The OpenAPI 3.0.3 definition below is the source the Spring Boot implementation is generated from.

## Conventions

| Topic | Rule |
|---|---|
| Base path | `/api/v1` |
| Auth | `Authorization: Bearer <JWT>` (stateless, HS256). Endpoints marked `security: []` are public. |
| Content type | `application/json`; errors are `application/problem+json` (RFC 7807) |
| Request header | `X-Request-Id` (optional, <= 64 chars). Echoed on every response; generated if absent. |
| Money | JSON numbers with 2 decimals (currency-agnostic units) |
| Timestamps | ISO-8601 UTC (`Instant`) |
| Pagination | `page` (0-based, default 0) and `size` (1..100, default 20); responses use `PageResponse` |
| Sorting (`/books`) | `sort` = `RELEVANCE` (default), `PRICE_ASC`, `PRICE_DESC`, `RATING`, `NEWEST` |
| Cancellation policy | An order can be cancelled only while `PENDING`/`CONFIRMED` **and** within 48 hours of creation |
| "Bestsellers this month" | Units sold in the last 30 days (non-cancelled orders), topped up with top-rated books |

### Business error codes (`code` field of the problem payload)

| HTTP | code | Meaning |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Bean validation failure (`errors[]` lists field violations) |
| 400 | `INVALID_PRICE_RANGE` | `minPrice` > `maxPrice` |
| 400 | `PAYMENT_DETAILS_INVALID` | Payment instrument details missing for chosen method |
| 401 | `UNAUTHORIZED` / `INVALID_CREDENTIALS` | Missing/invalid JWT or bad login |
| 402 | `PAYMENT_DECLINED` | Mock gateway declined the payment |
| 403 | `FORBIDDEN` | Authenticated but not allowed |
| 404 | `NOT_FOUND` | Resource does not exist (or is not owned by caller) |
| 409 | `EMAIL_ALREADY_REGISTERED`, `REVIEW_ALREADY_EXISTS`, `ORDER_NOT_CANCELLABLE`, `ORDER_NOT_PAYABLE`, `CONCURRENT_MODIFICATION`, `DATA_CONFLICT` | State conflicts |
| 422 | `EMPTY_CART`, `OUT_OF_STOCK`, `INVALID_COUPON`, `INSUFFICIENT_GIFT_POINTS`, `GIFT_POINTS_EXCEED_PAYABLE`, `CANCELLATION_WINDOW_EXPIRED`, `QUANTITY_LIMIT_EXCEEDED` | Business-rule violations |
| 500 | `INTERNAL_ERROR` | Unexpected error |

### Pricing algorithm

```
subtotal       = sum(unitPrice * quantity)
couponDiscount = subtotal * couponPercent / 100            (HALF_UP, 2dp)
pointsDiscount = pointsToRedeem * pointValue                (default 1 point = 0.10)
taxable        = subtotal - couponDiscount - pointsDiscount (must be >= 0)
taxAmount      = taxable * taxRate                          (default 8%, HALF_UP, 2dp)
total          = taxable + taxAmount
pointsEarned   = floor(total / spendPerPoint)               (default 10; awarded when payment succeeds)
```

## OpenAPI definition

```yaml
openapi: 3.0.3
info:
  title: Book Worm E-Commerce API
  version: 1.0.0
  description: REST API for the Book Worm e-bookstore (catalog, discovery, cart, orders, payments).
servers:
  - url: http://localhost:8080
    description: Local
tags:
  - name: Auth
  - name: Catalog
  - name: Discovery
  - name: Cart
  - name: Orders
  - name: Payments
security:
  - bearerAuth: []

paths:
  /api/v1/auth/register:
    post:
      tags: [Auth]
      operationId: register
      summary: Register a new customer
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/RegisterRequest' }
      responses:
        '201':
          description: Account created
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/AuthResponse' }
        '400': { $ref: '#/components/responses/ValidationError' }
        '409': { $ref: '#/components/responses/Conflict' }

  /api/v1/auth/login:
    post:
      tags: [Auth]
      operationId: login
      summary: Authenticate and obtain a JWT
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/LoginRequest' }
      responses:
        '200':
          description: Authenticated
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/AuthResponse' }
        '400': { $ref: '#/components/responses/ValidationError' }
        '401': { $ref: '#/components/responses/Unauthorized' }

  /api/v1/auth/me:
    get:
      tags: [Auth]
      operationId: currentUser
      summary: Current authenticated user
      parameters:
        - $ref: '#/components/parameters/RequestId'
      responses:
        '200':
          description: Current user
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/UserResponse' }
        '401': { $ref: '#/components/responses/Unauthorized' }

  /api/v1/categories:
    get:
      tags: [Catalog]
      operationId: listCategories
      summary: List all categories (genres)
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
      responses:
        '200':
          description: Categories ordered by name
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema:
                type: array
                items: { $ref: '#/components/schemas/CategoryResponse' }

  /api/v1/books:
    get:
      tags: [Catalog]
      operationId: searchBooks
      summary: Search and filter the catalog
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - { name: q, in: query, description: Keyword matched against title, author name and ISBN, schema: { type: string, maxLength: 100 } }
        - { name: category, in: query, description: Category (genre) slug, schema: { type: string } }
        - { name: language, in: query, description: Language name (case-insensitive), schema: { type: string } }
        - { name: format, in: query, schema: { $ref: '#/components/schemas/BookFormat' } }
        - { name: minPrice, in: query, schema: { type: number, minimum: 0 } }
        - { name: maxPrice, in: query, schema: { type: number, minimum: 0 } }
        - name: sort
          in: query
          schema: { type: string, enum: [RELEVANCE, PRICE_ASC, PRICE_DESC, RATING, NEWEST], default: RELEVANCE }
        - $ref: '#/components/parameters/Page'
        - $ref: '#/components/parameters/Size'
      responses:
        '200':
          description: A page of matching books
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/BookSummaryPage' }
        '400': { $ref: '#/components/responses/ValidationError' }

  /api/v1/books/{bookId}:
    get:
      tags: [Catalog]
      operationId: getBook
      summary: Book detail
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/BookId'
      responses:
        '200':
          description: Book detail
          headers:
            X-Request-Id: { $ref: '#/components/headers/RequestId' }
            Cache-Control: { description: 'public, max-age=60', schema: { type: string } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/BookDetailResponse' }
        '404': { $ref: '#/components/responses/NotFound' }

  /api/v1/books/{bookId}/related:
    get:
      tags: [Catalog]
      operationId: relatedBooks
      summary: Books related to this one (shared category)
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/BookId'
        - $ref: '#/components/parameters/Limit'
      responses:
        '200':
          description: Related books
          headers:
            X-Request-Id: { $ref: '#/components/headers/RequestId' }
            Cache-Control: { description: 'public, max-age=60', schema: { type: string } }
          content:
            application/json:
              schema:
                type: array
                items: { $ref: '#/components/schemas/BookSummaryResponse' }
        '404': { $ref: '#/components/responses/NotFound' }

  /api/v1/books/{bookId}/reviews:
    get:
      tags: [Catalog]
      operationId: listReviews
      summary: Reviews for a book (newest first)
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/BookId'
        - $ref: '#/components/parameters/Page'
        - $ref: '#/components/parameters/Size'
      responses:
        '200':
          description: A page of reviews
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/ReviewPage' }
        '404': { $ref: '#/components/responses/NotFound' }
    post:
      tags: [Catalog]
      operationId: createReview
      summary: Review a book (one review per user per book)
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/BookId'
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/ReviewRequest' }
      responses:
        '201':
          description: Review created
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/ReviewResponse' }
        '400': { $ref: '#/components/responses/ValidationError' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '404': { $ref: '#/components/responses/NotFound' }
        '409': { $ref: '#/components/responses/Conflict' }

  /api/v1/home/recommended:
    get:
      tags: [Discovery]
      operationId: recommendedForYou
      summary: Recommended for You (based on purchase history; falls back to top rated)
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/Limit'
      responses:
        '200':
          description: Recommended books
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema:
                type: array
                items: { $ref: '#/components/schemas/BookSummaryResponse' }
        '401': { $ref: '#/components/responses/Unauthorized' }

  /api/v1/home/bestsellers:
    get:
      tags: [Discovery]
      operationId: bestsellersThisMonth
      summary: Bestsellers this month
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/Limit'
      responses:
        '200':
          description: Bestselling books
          headers:
            X-Request-Id: { $ref: '#/components/headers/RequestId' }
            Cache-Control: { description: 'public, max-age=60', schema: { type: string } }
          content:
            application/json:
              schema:
                type: array
                items: { $ref: '#/components/schemas/BookSummaryResponse' }

  /api/v1/home/new-launches:
    get:
      tags: [Discovery]
      operationId: newLaunches
      summary: New launches (most recently published first)
      security: []
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/Limit'
      responses:
        '200':
          description: Newly published books
          headers:
            X-Request-Id: { $ref: '#/components/headers/RequestId' }
            Cache-Control: { description: 'public, max-age=60', schema: { type: string } }
          content:
            application/json:
              schema:
                type: array
                items: { $ref: '#/components/schemas/BookSummaryResponse' }

  /api/v1/cart:
    get:
      tags: [Cart]
      operationId: getCart
      summary: Get the active cart with a priced preview
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - { name: couponCode, in: query, description: Coupon to preview, schema: { type: string, maxLength: 40 } }
        - { name: pointsToRedeem, in: query, description: Gift points to preview, schema: { type: integer, minimum: 0, default: 0 } }
      responses:
        '200':
          description: Cart
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/CartResponse' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '422': { $ref: '#/components/responses/Unprocessable' }
    delete:
      tags: [Cart]
      operationId: clearCart
      summary: Remove all items from the cart
      parameters:
        - $ref: '#/components/parameters/RequestId'
      responses:
        '204': { description: Cart cleared }
        '401': { $ref: '#/components/responses/Unauthorized' }

  /api/v1/cart/items:
    post:
      tags: [Cart]
      operationId: addCartItem
      summary: Add a book (quantities merge when the book is already in the cart)
      parameters:
        - $ref: '#/components/parameters/RequestId'
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/CartItemRequest' }
      responses:
        '201':
          description: Item added; returns the updated cart
          headers:
            X-Request-Id: { $ref: '#/components/headers/RequestId' }
            Location: { description: URI of the cart, schema: { type: string } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/CartResponse' }
        '400': { $ref: '#/components/responses/ValidationError' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '404': { $ref: '#/components/responses/NotFound' }
        '422': { $ref: '#/components/responses/Unprocessable' }

  /api/v1/cart/items/{itemId}:
    put:
      tags: [Cart]
      operationId: updateCartItem
      summary: Set the quantity of a cart line
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - { name: itemId, in: path, required: true, schema: { type: integer, format: int64 } }
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/CartItemUpdateRequest' }
      responses:
        '200':
          description: Updated cart
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/CartResponse' }
        '400': { $ref: '#/components/responses/ValidationError' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '404': { $ref: '#/components/responses/NotFound' }
        '422': { $ref: '#/components/responses/Unprocessable' }
    delete:
      tags: [Cart]
      operationId: removeCartItem
      summary: Remove a cart line
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - { name: itemId, in: path, required: true, schema: { type: integer, format: int64 } }
      responses:
        '200':
          description: Updated cart
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/CartResponse' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '404': { $ref: '#/components/responses/NotFound' }

  /api/v1/orders:
    post:
      tags: [Orders]
      operationId: placeOrder
      summary: Checkout – convert the cart into a PENDING order
      description: Applies coupon, gift-point redemption and tax, reserves stock, and empties the cart.
      parameters:
        - $ref: '#/components/parameters/RequestId'
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/CheckoutRequest' }
      responses:
        '201':
          description: Order placed
          headers:
            X-Request-Id: { $ref: '#/components/headers/RequestId' }
            Location: { description: URI of the new order, schema: { type: string } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/OrderResponse' }
        '400': { $ref: '#/components/responses/ValidationError' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '422': { $ref: '#/components/responses/Unprocessable' }
    get:
      tags: [Orders]
      operationId: listOrders
      summary: Order history (newest first)
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - { name: status, in: query, schema: { $ref: '#/components/schemas/OrderStatus' } }
        - $ref: '#/components/parameters/Page'
        - $ref: '#/components/parameters/Size'
      responses:
        '200':
          description: A page of orders
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/OrderPage' }
        '401': { $ref: '#/components/responses/Unauthorized' }

  /api/v1/orders/{orderId}:
    get:
      tags: [Orders]
      operationId: getOrder
      summary: Order detail / status tracking
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/OrderId'
      responses:
        '200':
          description: Order
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/OrderResponse' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '404': { $ref: '#/components/responses/NotFound' }

  /api/v1/orders/{orderId}/cancel:
    post:
      tags: [Orders]
      operationId: cancelOrder
      summary: Cancel an order (48-hour policy)
      description: >
        Allowed only when status is PENDING or CONFIRMED and the order is at most 48 hours old.
        Restores stock, refunds successful payments and reverses gift points.
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/OrderId'
      responses:
        '200':
          description: Order cancelled
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/OrderResponse' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '404': { $ref: '#/components/responses/NotFound' }
        '409': { $ref: '#/components/responses/Conflict' }
        '422': { $ref: '#/components/responses/Unprocessable' }

  /api/v1/orders/{orderId}/buy-again:
    post:
      tags: [Orders]
      operationId: buyAgain
      summary: Copy the items of a previous order into the active cart
      description: Unavailable (out-of-stock) books are skipped; quantities are capped at stock and 10 per line.
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/OrderId'
      responses:
        '200':
          description: Updated cart
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/CartResponse' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '404': { $ref: '#/components/responses/NotFound' }

  /api/v1/orders/{orderId}/payments:
    post:
      tags: [Payments]
      operationId: payOrder
      summary: Pay a PENDING order through the (mock) payment gateway
      description: >
        On success the order transitions to CONFIRMED and gift points are earned.
        The mock gateway declines card numbers ending in `0000`, UPI ids starting with `fail@`
        and wallet id `EMPTY`. Every attempt is logged as a Payment record.
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/OrderId'
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/PaymentRequest' }
      responses:
        '201':
          description: Payment succeeded
          headers:
            X-Request-Id: { $ref: '#/components/headers/RequestId' }
            Location: { description: URI of the payments collection, schema: { type: string } }
          content:
            application/json:
              schema: { $ref: '#/components/schemas/PaymentResponse' }
        '400': { $ref: '#/components/responses/ValidationError' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '402':
          description: Payment declined (code PAYMENT_DECLINED, extension `paymentId`)
          content:
            application/problem+json:
              schema: { $ref: '#/components/schemas/Problem' }
        '404': { $ref: '#/components/responses/NotFound' }
        '409': { $ref: '#/components/responses/Conflict' }
    get:
      tags: [Payments]
      operationId: listPayments
      summary: Payment attempts for an order (newest first)
      parameters:
        - $ref: '#/components/parameters/RequestId'
        - $ref: '#/components/parameters/OrderId'
      responses:
        '200':
          description: Payments
          headers: { X-Request-Id: { $ref: '#/components/headers/RequestId' } }
          content:
            application/json:
              schema:
                type: array
                items: { $ref: '#/components/schemas/PaymentResponse' }
        '401': { $ref: '#/components/responses/Unauthorized' }
        '404': { $ref: '#/components/responses/NotFound' }

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT

  headers:
    RequestId:
      description: Echo of the request correlation id (generated when absent)
      schema: { type: string }

  parameters:
    RequestId:
      name: X-Request-Id
      in: header
      required: false
      schema: { type: string, maxLength: 64 }
    BookId: { name: bookId, in: path, required: true, schema: { type: integer, format: int64 } }
    OrderId: { name: orderId, in: path, required: true, schema: { type: integer, format: int64 } }
    Page: { name: page, in: query, schema: { type: integer, minimum: 0, default: 0 } }
    Size: { name: size, in: query, schema: { type: integer, minimum: 1, maximum: 100, default: 20 } }
    Limit: { name: limit, in: query, schema: { type: integer, minimum: 1, maximum: 50, default: 10 } }

  responses:
    ValidationError:
      description: Validation failed (code VALIDATION_ERROR)
      content:
        application/problem+json: { schema: { $ref: '#/components/schemas/Problem' } }
    Unauthorized:
      description: Missing or invalid credentials
      content:
        application/problem+json: { schema: { $ref: '#/components/schemas/Problem' } }
    NotFound:
      description: Resource not found
      content:
        application/problem+json: { schema: { $ref: '#/components/schemas/Problem' } }
    Conflict:
      description: State conflict
      content:
        application/problem+json: { schema: { $ref: '#/components/schemas/Problem' } }
    Unprocessable:
      description: Business rule violation
      content:
        application/problem+json: { schema: { $ref: '#/components/schemas/Problem' } }

  schemas:
    BookFormat: { type: string, enum: [PAPERBACK, HARDCOVER, EBOOK] }
    OrderStatus: { type: string, enum: [PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED] }
    PaymentMethod: { type: string, enum: [CREDIT_CARD, DEBIT_CARD, UPI, WALLET] }
    PaymentStatus: { type: string, enum: [SUCCESS, FAILED, REFUNDED] }

    Problem:
      type: object
      description: RFC 7807 problem details with Book Worm extensions
      required: [type, title, status, detail, code, timestamp]
      properties:
        type: { type: string, example: 'urn:bookworm:problem:validation-error' }
        title: { type: string, example: Bad Request }
        status: { type: integer, example: 400 }
        detail: { type: string }
        instance: { type: string, example: /api/v1/cart/items }
        code: { type: string, example: VALIDATION_ERROR }
        timestamp: { type: string, format: date-time }
        errors:
          type: array
          items: { $ref: '#/components/schemas/FieldViolation' }
    FieldViolation:
      type: object
      required: [field, message]
      properties:
        field: { type: string }
        message: { type: string }

    RegisterRequest:
      type: object
      required: [fullName, email, password]
      properties:
        fullName: { type: string, minLength: 1, maxLength: 120 }
        email: { type: string, format: email, maxLength: 255 }
        password: { type: string, minLength: 8, maxLength: 72 }
    LoginRequest:
      type: object
      required: [email, password]
      properties:
        email: { type: string, format: email }
        password: { type: string }
    AuthResponse:
      type: object
      required: [accessToken, tokenType, expiresIn, user]
      properties:
        accessToken: { type: string }
        tokenType: { type: string, example: Bearer }
        expiresIn: { type: integer, format: int64, description: Seconds }
        user: { $ref: '#/components/schemas/UserResponse' }
    UserResponse:
      type: object
      required: [id, fullName, email, giftPoints, createdAt]
      properties:
        id: { type: integer, format: int64 }
        fullName: { type: string }
        email: { type: string }
        giftPoints: { type: integer }
        createdAt: { type: string, format: date-time }

    AuthorResponse:
      type: object
      required: [id, name]
      properties:
        id: { type: integer, format: int64 }
        name: { type: string }
    CategoryResponse:
      type: object
      required: [id, name, slug]
      properties:
        id: { type: integer, format: int64 }
        name: { type: string }
        slug: { type: string }

    BookSummaryResponse:
      type: object
      required: [id, title, isbn, authors, price, format, language, averageRating, ratingCount, inStock]
      properties:
        id: { type: integer, format: int64 }
        title: { type: string }
        isbn: { type: string }
        authors:
          type: array
          items: { $ref: '#/components/schemas/AuthorResponse' }
        price: { type: number }
        format: { $ref: '#/components/schemas/BookFormat' }
        language: { type: string }
        averageRating: { type: number, minimum: 0, maximum: 5 }
        ratingCount: { type: integer }
        coverImageUrl: { type: string, nullable: true }
        inStock: { type: boolean }
    BookDetailResponse:
      allOf:
        - $ref: '#/components/schemas/BookSummaryResponse'
        - type: object
          required: [publishedDate, stockQuantity, categories]
          properties:
            description: { type: string, nullable: true }
            publisher: { type: string, nullable: true }
            publishedDate: { type: string, format: date }
            pageCount: { type: integer, nullable: true }
            stockQuantity: { type: integer }
            categories:
              type: array
              items: { $ref: '#/components/schemas/CategoryResponse' }

    PageResponse:
      type: object
      required: [page, size, totalElements, totalPages, last]
      properties:
        page: { type: integer }
        size: { type: integer }
        totalElements: { type: integer, format: int64 }
        totalPages: { type: integer }
        last: { type: boolean }
    BookSummaryPage:
      allOf:
        - $ref: '#/components/schemas/PageResponse'
        - type: object
          required: [content]
          properties:
            content:
              type: array
              items: { $ref: '#/components/schemas/BookSummaryResponse' }
    ReviewPage:
      allOf:
        - $ref: '#/components/schemas/PageResponse'
        - type: object
          required: [content]
          properties:
            content:
              type: array
              items: { $ref: '#/components/schemas/ReviewResponse' }
    OrderPage:
      allOf:
        - $ref: '#/components/schemas/PageResponse'
        - type: object
          required: [content]
          properties:
            content:
              type: array
              items: { $ref: '#/components/schemas/OrderResponse' }

    ReviewRequest:
      type: object
      required: [rating]
      properties:
        rating: { type: integer, minimum: 1, maximum: 5 }
        comment: { type: string, maxLength: 2000 }
    ReviewResponse:
      type: object
      required: [id, bookId, userId, reviewerName, rating, createdAt]
      properties:
        id: { type: integer, format: int64 }
        bookId: { type: integer, format: int64 }
        userId: { type: integer, format: int64 }
        reviewerName: { type: string }
        rating: { type: integer }
        comment: { type: string, nullable: true }
        createdAt: { type: string, format: date-time }

    CartItemRequest:
      type: object
      required: [bookId, quantity]
      properties:
        bookId: { type: integer, format: int64 }
        quantity: { type: integer, minimum: 1, maximum: 10 }
    CartItemUpdateRequest:
      type: object
      required: [quantity]
      properties:
        quantity: { type: integer, minimum: 1, maximum: 10 }
    CartItemResponse:
      type: object
      required: [id, book, quantity, unitPrice, lineTotal]
      properties:
        id: { type: integer, format: int64 }
        book: { $ref: '#/components/schemas/BookSummaryResponse' }
        quantity: { type: integer }
        unitPrice: { type: number }
        lineTotal: { type: number }
    PricingResponse:
      type: object
      required: [subtotal, couponDiscount, pointsRedeemed, pointsDiscount, taxAmount, total]
      properties:
        subtotal: { type: number }
        couponCode: { type: string, nullable: true }
        couponDiscount: { type: number }
        pointsRedeemed: { type: integer }
        pointsDiscount: { type: number }
        taxAmount: { type: number }
        total: { type: number }
    CartResponse:
      type: object
      required: [id, items, pricing]
      properties:
        id: { type: integer, format: int64 }
        items:
          type: array
          items: { $ref: '#/components/schemas/CartItemResponse' }
        pricing: { $ref: '#/components/schemas/PricingResponse' }

    Address:
      type: object
      required: [fullName, line1, city, state, postalCode, country]
      properties:
        fullName: { type: string, maxLength: 120 }
        line1: { type: string, maxLength: 200 }
        line2: { type: string, maxLength: 200, nullable: true }
        city: { type: string, maxLength: 100 }
        state: { type: string, maxLength: 100 }
        postalCode: { type: string, maxLength: 20 }
        country: { type: string, pattern: '^[A-Z]{2}$', description: ISO 3166-1 alpha-2 }
        phone: { type: string, pattern: '^\+?[0-9]{7,15}$', nullable: true }
    CheckoutRequest:
      type: object
      required: [shippingAddress]
      properties:
        shippingAddress: { $ref: '#/components/schemas/Address' }
        couponCode: { type: string, maxLength: 40, nullable: true, description: 'Sample coupons: WELCOME10 (10%), BOOKWORM20 (20%)' }
        pointsToRedeem: { type: integer, minimum: 0, nullable: true }
    OrderItemResponse:
      type: object
      required: [id, bookId, title, quantity, unitPrice, lineTotal]
      properties:
        id: { type: integer, format: int64 }
        bookId: { type: integer, format: int64 }
        title: { type: string }
        quantity: { type: integer }
        unitPrice: { type: number }
        lineTotal: { type: number }
    OrderResponse:
      type: object
      required: [id, orderNumber, status, items, pricing, shippingAddress, pointsEarned, createdAt, cancellableUntil]
      properties:
        id: { type: integer, format: int64 }
        orderNumber: { type: string, example: BW-20260101-A1B2C3 }
        status: { $ref: '#/components/schemas/OrderStatus' }
        items:
          type: array
          items: { $ref: '#/components/schemas/OrderItemResponse' }
        pricing: { $ref: '#/components/schemas/PricingResponse' }
        shippingAddress: { $ref: '#/components/schemas/Address' }
        pointsEarned: { type: integer }
        createdAt: { type: string, format: date-time }
        cancellableUntil: { type: string, format: date-time, description: createdAt + 48h }
        cancelledAt: { type: string, format: date-time, nullable: true }

    PaymentRequest:
      type: object
      required: [method]
      properties:
        method: { $ref: '#/components/schemas/PaymentMethod' }
        cardNumber: { type: string, pattern: '^\d{12,19}$', description: Required for CREDIT_CARD / DEBIT_CARD. Never stored. }
        cardHolderName: { type: string, maxLength: 100, description: Required for card methods }
        upiId: { type: string, example: reader@bank, description: Required for UPI }
        walletId: { type: string, maxLength: 64, description: Required for WALLET }
    PaymentResponse:
      type: object
      required: [id, orderId, method, status, amount, createdAt]
      properties:
        id: { type: integer, format: int64 }
        orderId: { type: integer, format: int64 }
        method: { $ref: '#/components/schemas/PaymentMethod' }
        status: { $ref: '#/components/schemas/PaymentStatus' }
        amount: { type: number }
        transactionRef: { type: string, nullable: true }
        failureReason: { type: string, nullable: true }
        createdAt: { type: string, format: date-time }
```
