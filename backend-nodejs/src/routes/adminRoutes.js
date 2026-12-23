import { Router } from "express";
import { asyncHandler } from "../middleware/errorHandler.js";

export function createAdminRoutes(store) {
  const router = Router();

  router.put(
    "/products/:id",
    asyncHandler(async (req, res) => {
      const payload = req.body || {};
      const product = await store.mutate((state) => {
        const id = req.params.id;
        const idx = state.products.findIndex((p) => p.id === id);
        const updated = { ...payload, id };
        if (idx >= 0) state.products[idx] = { ...state.products[idx], ...updated };
        else state.products.push(updated);
        return idx >= 0 ? state.products[idx] : updated;
      });
      res.json(product);
    })
  );

  router.delete(
    "/products/:id",
    asyncHandler(async (req, res) => {
      await store.mutate((state) => {
        state.products = state.products.filter((p) => p.id !== req.params.id);
        state.cartItems = state.cartItems.filter((c) => c.productId !== req.params.id);
      });
      res.status(204).end();
    })
  );

  router.patch(
    "/orders/:id/status",
    asyncHandler(async (req, res) => {
      const { status } = req.body || {};
      const allowed = new Set(["PLACED", "PACKING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"]);
      if (!allowed.has(status)) {
        return res.status(400).json({ message: "Invalid order status." });
      }
      const order = await store.mutate((state) => {
        const found = state.orders.find((o) => o.id === req.params.id);
        if (!found) {
          const err = new Error("Order not found.");
          err.status = 404;
          throw err;
        }
        found.status = status;
        return found;
      });
      res.json(order);
    })
  );

  router.put(
    "/config",
    asyncHandler(async (req, res) => {
      const body = req.body || {};
      const next = await store.mutate((state) => {
        state.storeConfig = { ...state.storeConfig, ...body };
        return state.storeConfig;
      });
      res.json(next);
    })
  );

  router.put(
    "/slots/:id",
    asyncHandler(async (req, res) => {
      const body = req.body || {};
      const slots = await store.mutate((state) => {
        const idx = state.deliverySlots.findIndex((s) => s.id === req.params.id);
        const updated = { ...body, id: req.params.id };
        if (idx >= 0) state.deliverySlots[idx] = { ...state.deliverySlots[idx], ...updated };
        else state.deliverySlots.push(updated);
        return state.deliverySlots;
      });
      res.json(slots);
    })
  );

  return router;
}
