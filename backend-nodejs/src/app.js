import cors from "cors";
import express from "express";
import { config } from "./config/env.js";
import { JsonStore } from "./db/jsonStore.js";
import { errorHandler, notFoundHandler } from "./middleware/errorHandler.js";
import { createAddressRoutes } from "./routes/addressRoutes.js";
import { createAdminRoutes } from "./routes/adminRoutes.js";
import { createAuthRoutes } from "./routes/authRoutes.js";
import { createCartRoutes } from "./routes/cartRoutes.js";
import { createCatalogRoutes } from "./routes/catalogRoutes.js";
import { createOrderRoutes } from "./routes/orderRoutes.js";

export function createApp(store = new JsonStore(config.dataFile)) {
  const app = express();

  app.use(cors({ origin: config.corsOrigin }));
  app.use(express.json({ limit: "2mb" }));

  app.get("/health", (_req, res) => {
    res.json({ ok: true, service: "quickkart-backend-nodejs" });
  });

  app.use("/api/auth", createAuthRoutes(store));
  app.use("/api/catalog", createCatalogRoutes(store));
  app.use("/api/cart", createCartRoutes(store));
  app.use("/api/addresses", createAddressRoutes(store));
  app.use("/api/orders", createOrderRoutes(store));
  app.use("/api/admin", createAdminRoutes(store));

  app.use(notFoundHandler);
  app.use(errorHandler);

  return { app, store };
}
