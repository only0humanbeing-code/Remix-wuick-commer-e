import { Router } from "express";
import { SHOP_CATEGORY_TAXONOMY, SUB_BRAND_CATALOG } from "../data/seedCatalog.js";
import { asyncHandler } from "../middleware/errorHandler.js";
import { filterAndSortProducts, getBootstrapPayload } from "../services/catalogService.js";

export function createCatalogRoutes(store) {
  const router = Router();

  router.get(
    "/bootstrap",
    asyncHandler(async (_req, res) => {
      const state = await store.read();
      res.json(getBootstrapPayload(state));
    })
  );

  router.get(
    "/categories",
    asyncHandler(async (_req, res) => {
      const state = await store.read();
      res.json([...state.categories].sort((a, b) => a.sortOrder - b.sortOrder));
    })
  );

  router.get(
    "/brands",
    asyncHandler(async (_req, res) => {
      const state = await store.read();
      res.json({ brands: state.brands, subBrandCatalog: SUB_BRAND_CATALOG });
    })
  );

  router.get(
    "/taxonomy",
    asyncHandler(async (_req, res) => {
      res.json(SHOP_CATEGORY_TAXONOMY);
    })
  );

  router.get(
    "/products",
    asyncHandler(async (req, res) => {
      const state = await store.read();
      res.json(filterAndSortProducts(state.products, req.query));
    })
  );

  router.get(
    "/products/:id",
    asyncHandler(async (req, res) => {
      const state = await store.read();
      const product = state.products.find((p) => p.id === req.params.id);
      if (!product) return res.status(404).json({ message: "Product not found." });
      res.json(product);
    })
  );

  return router;
}
