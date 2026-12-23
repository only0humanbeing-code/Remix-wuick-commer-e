import fs from "node:fs/promises";
import path from "node:path";
import {
  DEFAULT_ADDRESSES,
  DEFAULT_DELIVERY_SLOTS,
  DEFAULT_STORE_CONFIG,
  DEFAULT_USER_PROFILE,
  SAMPLE_ORDERS,
  SEED_BRANDS,
  SEED_CATEGORIES,
  SEED_PRODUCTS
} from "../data/seedCatalog.js";

function createInitialState() {
  return {
    categories: structuredClone(SEED_CATEGORIES),
    brands: structuredClone(SEED_BRANDS),
    products: structuredClone(SEED_PRODUCTS),
    cartItems: [],
    savedProductIds: [],
    notifyProductIds: [],
    addresses: structuredClone(DEFAULT_ADDRESSES),
    deliverySlots: structuredClone(DEFAULT_DELIVERY_SLOTS),
    storeConfig: structuredClone(DEFAULT_STORE_CONFIG),
    userProfile: structuredClone(DEFAULT_USER_PROFILE),
    orders: structuredClone(SAMPLE_ORDERS)
  };
}

export class JsonStore {
  constructor(filePath) {
    this.filePath = path.resolve(filePath);
    this.state = null;
    this.writeQueue = Promise.resolve();
  }

  async init() {
    if (this.state) return this.state;
    await fs.mkdir(path.dirname(this.filePath), { recursive: true });
    try {
      const raw = await fs.readFile(this.filePath, "utf8");
      this.state = JSON.parse(raw);
    } catch (error) {
      if (error.code !== "ENOENT") throw error;
      this.state = createInitialState();
      await this.#persistNow();
    }
    return this.state;
  }

  async read() {
    await this.init();
    return this.state;
  }

  async mutate(mutatorFn) {
    const task = this.writeQueue.then(async () => {
      await this.init();
      const result = await mutatorFn(this.state);
      await this.#persistNow();
      return result;
    });
    this.writeQueue = task.catch(() => {});
    return task;
  }

  async #persistNow() {
    const tmpPath = `${this.filePath}.tmp`;
    await fs.writeFile(tmpPath, JSON.stringify(this.state, null, 2), "utf8");
    await fs.rename(tmpPath, this.filePath);
  }
}
