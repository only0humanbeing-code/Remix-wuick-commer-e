import { Router } from "express";
import { config } from "../config/env.js";
import { asyncHandler } from "../middleware/errorHandler.js";

export function createAuthRoutes(store) {
  const router = Router();

  router.post(
    "/login",
    asyncHandler(async (req, res) => {
      const phone = String(req.body?.phone || "").replace(/\D/g, "");
      if (phone.length !== 10) {
        return res.status(400).json({ message: "Please enter a valid 10-digit mobile number." });
      }
      const otp = String(req.body?.otp || "");
      if (otp && otp !== config.demoOtp) {
        return res.status(401).json({ message: `Invalid OTP. Use demo OTP ${config.demoOtp}.` });
      }
      const profile = await store.mutate((state) => {
        state.userProfile.phone = phone;
        state.userProfile.isLoggedIn = true;
        return state.userProfile;
      });
      return res.json({ userProfile: profile });
    })
  );

  router.post(
    "/logout",
    asyncHandler(async (_req, res) => {
      const profile = await store.mutate((state) => {
        state.userProfile.isLoggedIn = false;
        return state.userProfile;
      });
      res.json({ userProfile: profile });
    })
  );

  router.get(
    "/profile",
    asyncHandler(async (_req, res) => {
      const state = await store.read();
      res.json(state.userProfile);
    })
  );

  router.patch(
    "/profile",
    asyncHandler(async (req, res) => {
      const { name, email, notificationsEnabled } = req.body || {};
      const profile = await store.mutate((state) => {
        if (typeof name === "string" && name.trim()) state.userProfile.name = name.trim();
        if (typeof email === "string" && email.trim()) state.userProfile.email = email.trim();
        if (typeof notificationsEnabled === "boolean") {
          state.userProfile.notificationsEnabled = notificationsEnabled;
        }
        return state.userProfile;
      });
      res.json(profile);
    })
  );

  router.post(
    "/wallet/topup",
    asyncHandler(async (req, res) => {
      const amount = Number(req.body?.amount || 0);
      if (!Number.isFinite(amount) || amount <= 0) {
        return res.status(400).json({ message: "Top-up amount must be greater than zero." });
      }
      const profile = await store.mutate((state) => {
        state.userProfile.walletBalance = Number((state.userProfile.walletBalance + amount).toFixed(2));
        return state.userProfile;
      });
      res.json(profile);
    })
  );

  return router;
}
