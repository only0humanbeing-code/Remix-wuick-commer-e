import { Router } from "express";
import { asyncHandler } from "../middleware/errorHandler.js";
import { buildCartSummary, setCartItemQuantity } from "../services/cartService.js";

export function createCartRoutes(store) {
  const router = Router();

  router.get(
    "/",
    asyncHandler(async (_req, res) => {
      const state = await store.read();
      res.json({
        cartItems: state.cartItems,
        summary: buildCartSummary(state.cartItems, state.products, state.storeConfig),
        savedProductIds: state.savedProductIds,
        notifyProductIds: state.notifyProductIds
      });
    })
  );

  router.put(
    "/items",
    asyncHandler(async (req, res) => {
      const { productId, variantId, quantity } = req.body || {};
      if (!productId || !variantId) {
        return res.status(400).json({ message: "productId and variantId are required." });
      }
      const payload = await store.mutate((state) => {
        const summary = setCartItemQuantity(state, { productId, variantId, quantity });
        return { cartItems: state.cartItems, summary };
      });
      res.json(payload);
    })
  );

  router.delete(
    "/",
    asyncHandler(async (_req, res) => {
      const payload = await store.mutate((state) => {
        state.cartItems = [];
        return {
          cartItems: [],
          summary: buildCartSummary([], state.products, state.storeConfig)
        };
      });
      res.json(payload);
    })
  );

  router.post(
    "/saved/:productId/toggle",
    asyncHandler(async (req, res) => {
      const { productId } = req.params;
      const result = await store.mutate((state) => {
        const exists = state.savedProductIds.includes(productId);
        state.savedProductIds = exists
          ? state.savedProductIds.filter((id) => id !== productId)
          : [...state.savedProductIds, productId];
        return { isSaved: !exists, savedProductIds: state.savedProductIds };
      });
      res.json(result);
    })
  );

  router.post(
    "/notify/:productId/toggle",
    asyncHandler(async (req, res) => {
      const { productId } = req.params;
      const result = await store.mutate((state) => {
        const exists = state.notifyProductIds.includes(productId);
        state.notifyProductIds = exists
          ? state.notifyProductIds.filter((id) => id !== productId)
          : [...state.notifyProductIds, productId];
        return { isSubscribed: !exists, notifyProductIds: state.notifyProductIds };
      });
      res.json(result);
    })
  );

  return router;
}
