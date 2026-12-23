import { createApp } from "./app.js";
import { config } from "./config/env.js";

async function start() {
  const { app, store } = createApp();
  await store.init();

  app.listen(config.port, () => {
    console.log(`QuickKart Node.js API listening on http://localhost:${config.port}`);
  });
}

start().catch((err) => {
  console.error("Failed to start server:", err);
  process.exit(1);
});
