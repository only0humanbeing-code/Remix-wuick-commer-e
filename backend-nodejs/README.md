# QuickKart Backend (Node.js + Express)

Clean, modular REST API server for the QuickKart React Native frontend.

## Structure
```
backend-nodejs/
├── .env.example
├── package.json
├── src/
│   ├── app.js                     # Express app wiring & middleware
│   ├── server.js                  # HTTP bootstrap
│   ├── config/env.js              # Environment variables
│   ├── data/seedCatalog.js        # Categories, brands, sub-brands, SKUs, slots, addresses
│   ├── db/jsonStore.js            # Atomic file-backed persistent store
│   ├── middleware/errorHandler.js # Async wrapper & centralized error formatting
│   ├── routes/                    # Modular REST routers
│   │   ├── addressRoutes.js
│   │   ├── adminRoutes.js
│   │   ├── authRoutes.js
│   │   ├── cartRoutes.js
│   │   ├── catalogRoutes.js
│   │   └── orderRoutes.js
│   └── services/                  # Pure domain & transaction business logic
│       ├── cartService.js
│       ├── catalogService.js
│       └── orderService.js
└── tests/
    └── store.test.js              # Built-in node:test unit & persistence tests
```

## Setup & Run
```bash
cp .env.example .env
npm install
npm run dev
```

## Run Tests
```bash
npm test
```

## Key API Endpoints
- `GET /health`
- `GET /api/catalog/bootstrap` — Initial app payload (categories, brands, products, user, addresses, slots, config)
- `GET /api/catalog/products?q=&categoryId=&brandId=&subBrand=&shopCategory=&subCategory=&sort=&inStockOnly=`
- `GET /api/catalog/products/:id`
- `POST /api/auth/login` / `POST /api/auth/logout` / `PATCH /api/auth/profile` / `POST /api/auth/wallet/topup`
- `GET /api/cart` / `PUT /api/cart/items` / `DELETE /api/cart`
- `POST /api/cart/saved/:productId/toggle` / `POST /api/cart/notify/:productId/toggle`
- `GET /api/addresses` / `POST /api/addresses` / `PATCH /api/addresses/:id/default` / `DELETE /api/addresses/:id`
- `GET /api/orders` / `POST /api/orders/checkout`
- `PUT /api/admin/products/:id` / `DELETE /api/admin/products/:id` / `PATCH /api/admin/orders/:id/status` / `PUT /api/admin/config` / `PUT /api/admin/slots/:id`
