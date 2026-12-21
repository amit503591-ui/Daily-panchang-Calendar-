const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_1";
const BOB_UID = "bob_user_2";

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

function validPrefs(uid, created = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    displayName: "Aarav Sharma",
    selectedRashi: "MESHA",
    selectedCity: "Varanasi",
    calendarSystem: "PURNIMANTA",
    dailyNotificationsEnabled: true,
    notificationHour: 7,
    notificationMinute: 0,
    autoUpdateCheckEnabled: true,
    createdAt: created,
    updatedAt: created,
  };
}

function validMuhurat(uid, created = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    dateIso: "2026-12-21",
    title: "Abhijit Muhurat",
    category: "ABHIJIT",
    timingWindow: "11:51 AM - 12:33 PM",
    tithiName: "Shukla Dwadashi",
    nakshatraName: "Krittika",
    note: "Griha pravesh sankalpa",
    reminderEnabled: true,
    createdAt: created,
    updatedAt: created,
  };
}

function validVrat(uid, created = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    dateIso: "2026-12-21",
    vratTitle: "Ekadashi Upavas",
    sankalpa: "Inner calm and morning Surya Arghya",
    completed: false,
    createdAt: created,
    updatedAt: created,
  };
}

test("Unauthenticated user cannot read or write preferences, muhurats, or vrats", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validPrefs(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("saved_muhurats").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("vrat_entries").get());
});

test("Owner can create, read, partially update, and delete user preferences", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validPrefs(ALICE_UID)));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      selectedRashi: "SIMHA",
      selectedCity: "Ujjain",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject ghost field injection
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      selectedCity: "Pune",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Reject invalid rashi enum
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      selectedRashi: "INVALID",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject immutable createdAt modification
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject listing root /users collection
  await assertFails(alice.collection("users").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).delete());
});

test("Cross-user access is strictly blocked across all collections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validPrefs(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("saved_muhurats").doc("m1").set(validMuhurat(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("vrat_entries").doc("v1").set(validVrat(BOB_UID));
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(alice.collection("users").doc(BOB_UID).get());
  await assertFails(alice.collection("users").doc(BOB_UID).update({ selectedCity: "Hijack", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(alice.collection("users").doc(BOB_UID).collection("saved_muhurats").get());
  await assertFails(alice.collection("users").doc(BOB_UID).collection("saved_muhurats").doc("m1").delete());
  await assertFails(alice.collection("users").doc(BOB_UID).collection("vrat_entries").get());
});

test("Owner can CRUD saved muhurats without @DocumentId id key", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.collection("users").doc(ALICE_UID).collection("saved_muhurats");
  await assertSucceeds(ref.doc("muhurat_1").set(validMuhurat(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    ref.doc("muhurat_1").update({
      note: "Updated puja note",
      reminderEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject redundant id field
  await assertFails(ref.doc("muhurat_2").set({ ...validMuhurat(ALICE_UID), id: "muhurat_2" }));
  // Reject invalid date format
  await assertFails(ref.doc("muhurat_3").set({ ...validMuhurat(ALICE_UID), dateIso: "21-12-2026" }));
  await assertSucceeds(ref.doc("muhurat_1").delete());
});

test("Owner can CRUD vrat entries and toggle completion", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.collection("users").doc(ALICE_UID).collection("vrat_entries");
  await assertSucceeds(ref.doc("vrat_1").set(validVrat(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    ref.doc("vrat_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject oversized sankalpa
  await assertFails(
    ref.doc("vrat_1").update({
      sankalpa: "x".repeat(600),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(ref.doc("vrat_1").delete());
});
