# QuickKart React Native Frontend (Expo + TypeScript)

Standalone, modular React Native mobile client built for the QuickKart Node.js REST backend (`/backend-nodejs`).

## Folder Structure

- `assets/categories/` — 24 transparent category PNG icons (`ic_past_*.png`)
- `src/api/` — HTTP request wrapper (`client.ts`) and typed endpoint helpers (`quickKartApi.ts`)
- `src/assets/` — Static icon registry (`categoryIcons.ts`)
- `src/components/` — Reusable UI cards, past-orders carousel, filter/sort modal, location modal, floating cart bar
- `src/navigation/` — Bottom tabs + Native Stack navigation (`AppNavigator.tsx`)
- `src/screens/` — 12 complete screens (`Home`, `ShopByCategory`, `ProductList`, `ProductDetail`, `ManufacturerBrands`, `BrandProducts`, `Cart`, `Checkout`, `Orders`, `Account`, `Login`, `Admin`)
- `src/state/` — Central `AppContext.tsx` managing catalog, cart, filters, auth, wallet, addresses, and orders
- `src/theme/` — Material-inspired color, spacing, and radius tokens
- `src/types/` — Shared TypeScript interfaces (`models.ts`)

## Setup & Run

1. Start the Node.js backend first:
   ```bash
   cd ../backend-nodejs
   npm install
   npm run dev
   ```
2. Install frontend dependencies and start Expo:
   ```bash
   cd ../frontend-react-native
   cp .env.example .env
   npm install
   npx expo start
   ```
3. Configure `EXPO_PUBLIC_API_BASE_URL` in `.env`:
   - Android Emulator: `http://10.0.2.2:4000/api`
   - iOS Simulator: `http://localhost:4000/api`
   - Physical Phone (Expo Go): `http://<YOUR_COMPUTER_LAN_IP>:4000/api`
