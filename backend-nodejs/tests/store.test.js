import assert from "node:assert/strict";
import fs from "node:fs/promises";
import os from "node:os";
import path from "node:path";
import test from "node:test";
import { JsonStore } from "../src/db/jsonStore.js";
import { buildCartSummary, setCartItemQuantity } from "../src/services/cartService.js";
import { filterAndSortProducts, getBootstrapPayload } from "../src/services/catalogService.js";
import { placeOrderFromState } from "../src/services/orderService.js";

async function createTempStore() {
  const dir = await fs.mkdtemp(path.join(os.tmpdir(), "quickkart-node-test-"));
  const filePath = path.join(dir, "store.json");
  const store = new JsonStore(filePath);
  await store.init();
  return { store, dir };
}

test("bootstrap seeds categories, brands, taxonomy, and products", async () => {
  const { store, dir } = await createTempStore();
  try {
    const state = await store.read();
    const payload = getBootstrapPayload(state);
    assert.ok(payload.categories.length >= 12);
    assert.ok(payload.brands.length >= 10);
    assert.equal(payload.taxonomy.length, 16);
    assert.ok(payload.products.length >= 10);
  } finally {
    await fs.rm(dir, { recursive: true, force: true });
  }
});

test("catalog filter supports search query, stock filter, and price sorting", async () => {
  const { store, dir } = await createTempStore();
  try {
    const state = await store.read();
    const inStock = filterAndSortProducts(state.products, { inStockOnly: true, sort: "PRICE_LOW_HIGH" });
    assert.ok(inStock.length > 0);
    assert.ok(inStock.every((p) => p.variants.some((v) => v.stock > 0)));
    for (let i = 1; i < inStock.length; i++) {
      assert.ok(inStock[i - 1].variants[0].sellingPrice <= inStock[i].variants[0].sellingPrice);
    }

    const search = filterAndSortProducts(state.products, { q: "bhujia" });
    assert.equal(search.length, 1);
    assert.equal(search[0].id, "art_104451753");
  } finally {
    await fs.rm(dir, { recursive: true, force: true });
  }
});

test("cart summary applies free delivery threshold and checkout decrements stock", async () => {
  const { store, dir } = await createTempStore();
  try {
    const prodId = "art_104451753"; // Haldiram Bhujia 400 g (selling 103.61, stock 16)
    const varId = "art_104451753_v1";

    const firstSummary = await store.mutate((state) =>
      setCartItemQuantity(state, { productId: prodId, variantId: varId, quantity: 1 })
    );
    assert.equal(firstSummary.deliveryFee, 25);

    const secondSummary = await store.mutate((state) =>
      setCartItemQuantity(state, { productId: prodId, variantId: varId, quantity: 2 })
    );
    assert.equal(secondSummary.deliveryFee, 0);
    assert.equal(secondSummary.totalCount, 2);

    const order = await store.mutate((state) =>
      placeOrderFromState(state, {
        addressId: "addr_home",
        slotId: "slot_express",
        paymentMethodLabel: "QuickKart Wallet",
        useWallet: true
      })
    );

    assert.equal(order.status, "PLACED");
    const afterState = await store.read();
    const updatedProd = afterState.products.find((p) => p.id === prodId);
    assert.equal(updatedProd.variants[0].stock, 14);
    assert.equal(afterState.cartItems.length, 0);
    assert.ok(afterState.userProfile.walletBalance < 450);

    // Reload from disk to verify atomic persistence
    const reloaded = new JsonStore(store.filePath);
    const persistedState = await reloaded.read();
    assert.equal(
      persistedState.products.find((p) => p.id === prodId).variants[0].stock,
      14
    );
    assert.equal(buildCartSummary(persistedState.cartItems, persistedState.products, persistedState.storeConfig).totalCount, 0);
  } finally {
    await fs.rm(dir, { recursive: true, force: true });
  }
});
