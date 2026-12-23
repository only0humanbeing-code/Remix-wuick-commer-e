import { Router } from "express";
import { asyncHandler } from "../middleware/errorHandler.js";

export function createAddressRoutes(store) {
  const router = Router();

  router.get(
    "/",
    asyncHandler(async (_req, res) => {
      const state = await store.read();
      res.json(state.addresses);
    })
  );

  router.post(
    "/",
    asyncHandler(async (req, res) => {
      const body = req.body || {};
      if (!body.houseFlat || !body.streetArea || !body.city || !body.pincode) {
        return res.status(400).json({ message: "Complete address fields are required." });
      }
      const addresses = await store.mutate((state) => {
        const id = body.id || `addr_${Date.now()}`;
        const makeDefault = Boolean(body.isDefault) || state.addresses.length === 0;
        if (makeDefault) {
          state.addresses.forEach((a) => {
            a.isDefault = false;
          });
        }
        const entry = {
          id,
          label: body.label || "Home",
          recipientName: body.recipientName || state.userProfile.name,
          phone: body.phone || state.userProfile.phone,
          houseFlat: body.houseFlat,
          streetArea: body.streetArea,
          landmark: body.landmark || "",
          city: body.city,
          pincode: body.pincode,
          isDefault: makeDefault
        };
        const idx = state.addresses.findIndex((a) => a.id === id);
        if (idx >= 0) state.addresses[idx] = entry;
        else state.addresses.push(entry);
        return state.addresses;
      });
      res.status(201).json(addresses);
    })
  );

  router.patch(
    "/:id/default",
    asyncHandler(async (req, res) => {
      const addresses = await store.mutate((state) => {
        const found = state.addresses.some((a) => a.id === req.params.id);
        if (!found) {
          const err = new Error("Address not found.");
          err.status = 404;
          throw err;
        }
        state.addresses.forEach((a) => {
          a.isDefault = a.id === req.params.id;
        });
        return state.addresses;
      });
      res.json(addresses);
    })
  );

  router.delete(
    "/:id",
    asyncHandler(async (req, res) => {
      const addresses = await store.mutate((state) => {
        state.addresses = state.addresses.filter((a) => a.id !== req.params.id);
        if (state.addresses.length > 0 && !state.addresses.some((a) => a.isDefault)) {
          state.addresses[0].isDefault = true;
        }
        return state.addresses;
      });
      res.json(addresses);
    })
  );

  return router;
}
