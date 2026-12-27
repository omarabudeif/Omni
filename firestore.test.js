const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_uid_123";
const BOB = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(db.collection(`users/${ALICE}/tasks`).get());
  await assertFails(
    db.collection(`users/${ALICE}/tasks`).doc("t1").set({
      userId: ALICE,
      title: "Sneaky",
      priority: "HIGH",
      category: "Work",
      done: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(db.collection(`users/${ALICE}/notes`).get());
  await assertFails(db.collection(`users/${ALICE}/habits`).get());
  await assertFails(db.collection(`users/${ALICE}/transactions`).get());
  await assertFails(db.collection(`users/${ALICE}/countdowns`).get());
});

test("Owner CRUD works for tasks with Kotlin-mirrored payloads and rejects invalid writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE}/tasks`).doc("task_1").set({
      userId: ALICE,
      title: "Ship Omni v1",
      notes: "Finish utilities and verify build",
      priority: "HIGH",
      category: "Work",
      done: false,
      dueLabel: "Today",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List query mirrors Kotlin repository
  await assertSucceeds(aliceDb.collection(`users/${ALICE}/tasks`).get());

  // Cross-user read & write denied
  await assertFails(bobDb.collection(`users/${ALICE}/tasks`).doc("task_1").get());
  await assertFails(bobDb.collection(`users/${ALICE}/tasks`).get());
  await assertFails(
    bobDb.collection(`users/${ALICE}/tasks`).doc("task_1").update({
      done: true,
      updatedAt: updated,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE}/tasks`).doc("task_1").update({
      done: true,
      updatedAt: updated,
    })
  );

  // Reject ghost field / @DocumentId id field
  await assertFails(
    aliceDb.collection(`users/${ALICE}/tasks`).doc("task_2").set({
      id: "task_2",
      userId: ALICE,
      title: "Bad id",
      priority: "LOW",
      category: "Work",
      done: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject immutable createdAt change
  await assertFails(
    aliceDb.collection(`users/${ALICE}/tasks`).doc("task_1").update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection(`users/${ALICE}/tasks`).doc("task_future").set({
      userId: ALICE,
      title: "Future",
      priority: "LOW",
      category: "Work",
      done: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE}/tasks`).doc("task_1").delete()
  );
});

test("Notes, habits, transactions, and countdowns enforce schema and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE}/notes`).doc("n1").set({
      userId: ALICE,
      title: "Ideas",
      content: "Build a crisp toolbox",
      colorTag: "INDIGO",
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE}/habits`).doc("h1").set({
      userId: ALICE,
      title: "Hydrate",
      iconKey: "WATER",
      colorTag: "EMERALD",
      streakCount: 3,
      bestStreak: 7,
      targetPerWeek: 7,
      lastCompletedDate: "2026-12-27",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE}/habits`).doc("h_bad").set({
      userId: ALICE,
      title: "Invalid",
      iconKey: "INVALID_ICON",
      colorTag: "EMERALD",
      streakCount: 0,
      bestStreak: 0,
      targetPerWeek: 5,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE}/transactions`).doc("tx1").set({
      userId: ALICE,
      title: "Coffee",
      amount: 4.75,
      type: "EXPENSE",
      category: "Food",
      dateLabel: "2026-12-27",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE}/transactions`).doc("tx_neg").set({
      userId: ALICE,
      title: "Negative",
      amount: -5.0,
      type: "EXPENSE",
      category: "Food",
      dateLabel: "2026-12-27",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE}/countdowns`).doc("cd1").set({
      userId: ALICE,
      title: "New Year",
      targetEpochDay: 20819,
      colorTag: "AMBER",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
