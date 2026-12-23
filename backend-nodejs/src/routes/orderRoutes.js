import { Router } from "express";
import { asyncHandler } from "../middleware/errorHandler.js";
import { placeOrderFromState } from "../services/orderService.js";

export function createOrderRoutes(store) {
  const router = Router();

  router.get(
    "/",
    asyncHandler(async (_req, res) => {
      const state = await store.read();
      res.json([...state.orders].sort((a, b) => b.createdAtMillis - a.createdAtMillis));
    })
  );

  router.post(
    "/checkout",
    asyncHandler(async (req, res) => {
      const { addressId, slotId, paymentMethodLabel, useWallet, buyNowItem } = req.body || {};
      const result = await store.mutate((state) => {
        const order = placeOrderFromState(state, {
          addressId,
          slotId,
          paymentMethodLabel,
          useWallet,
          buyNowItem
        });
        return {
          order,
          orders: state.orders,
          cartItems: state.cartItems,
          userProfile: state.userProfile
        };
      });
      res.status(201).json(result);
    })
  );

  return router;
}
