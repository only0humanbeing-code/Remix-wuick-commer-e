const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validOrderPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    orderNumber: "QK-84921",
    status: "PLACED",
    totalAmount: 800.5,
    itemTotal: 800.5,
    deliveryFee: 0,
    totalSavings: 154.5,
    itemCount: 2,
    totalUnits: 3,
    itemsSummary: "Haldiram Bhujia 400 g x2, Fortune Atta 10 kg x1",
    itemLabels: [
      "Haldiram Bhujia 400 g (x2) - ₹207.22",
      "Fortune Chakki Fresh Atta 10 kg (x1) - ₹394.16",
    ],
    deliverySlotLabel: "Express 10-Min (10-15 mins)",
    paymentMethodLabel: "UPI • PhonePe",
    addressSnapshot: "Flat 402, Greenview Residency, Bengaluru - 560038",
    orderDateMillis: Date.now() - 60000,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write orders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("QK-84921")
      .set(validOrderPayload(ALICE_UID))
  );
});

test("Authenticated owner can create, list, get, progress status, and rate delivered orders", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ordersCol = aliceDb.collection("users").doc(ALICE_UID).collection("orders");
  const orderDoc = ordersCol.doc("QK-84921");

  // Create order mirroring Kotlin repository payload (no 'id' key)
  await assertSucceeds(orderDoc.set(validOrderPayload(ALICE_UID)));

  // List & Get mirroring Kotlin query: collection("users").document(uid).collection("orders").orderBy("orderDateMillis", DESCENDING)
  await assertSucceeds(ordersCol.orderBy("orderDateMillis", "desc").get());
  await assertSucceeds(orderDoc.get());

  // Progress active order status PLACED -> DELIVERED
  await assertSucceeds(
    orderDoc.update({
      status: "DELIVERED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: cannot revert DELIVERED back to PLACED
  await assertFails(
    orderDoc.update({
      status: "PLACED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Delivered order can be rated
  await assertSucceeds(
    orderDoc.update({
      rating: 5,
      ratingFeedback: "Fast 10-min delivery!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Order deletion is blocked to preserve audit trail
  await assertFails(orderDoc.delete());
});

test("Cross-user access and identity spoofing are strictly rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("orders")
      .doc("QK-90001")
      .set(validOrderPayload(BOB_UID, { orderNumber: "QK-90001" }));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Alice cannot list, get, create, or update Bob's orders
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("orders").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("orders")
      .doc("QK-90001")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("orders")
      .doc("QK-90001")
      .update({
        status: "CANCELLED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Alice cannot create an order under her own path with Bob's userId
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("QK-90002")
      .set(validOrderPayload(BOB_UID))
  );
});

test("Red team bounds: ghost fields, @DocumentId 'id', future timestamps, invalid status, and immutable field mutation fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ordersCol = aliceDb.collection("users").doc(ALICE_UID).collection("orders");

  // Ghost field rejected (Shadow Update Test)
  await assertFails(
    ordersCol
      .doc("QK-GHOST")
      .set(validOrderPayload(ALICE_UID, { isAdmin: true }))
  );

  // Redundant 'id' key rejected (protects @DocumentId parity)
  await assertFails(
    ordersCol
      .doc("QK-WITHID")
      .set(validOrderPayload(ALICE_UID, { id: "QK-WITHID" }))
  );

  // Future timestamp rejected
  await assertFails(
    ordersCol
      .doc("QK-FUTURE")
      .set(validOrderPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Invalid status enum rejected
  await assertFails(
    ordersCol
      .doc("QK-BADSTATUS")
      .set(validOrderPayload(ALICE_UID, { status: "FREE_ORDER" }))
  );

  // Invalid document ID characters rejected
  await assertFails(
    ordersCol
      .doc("bad id with spaces!")
      .set(validOrderPayload(ALICE_UID))
  );

  // Create valid doc then reject immutable totalAmount/createdAt tampering
  await assertSucceeds(ordersCol.doc("QK-IMMUT").set(validOrderPayload(ALICE_UID)));
  await assertFails(
    ordersCol.doc("QK-IMMUT").update({
      totalAmount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    ordersCol.doc("QK-IMMUT").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
