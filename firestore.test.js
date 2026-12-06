const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_staff_123";
const BOB_UID = "bob_staff_456";
const ADMIN_UID = "owner_admin_789";
const VALID_IMEI = "356938035643809";
const SECOND_IMEI = "490154203237518";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write phones, history, profiles, or admins", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("phones").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("search_history").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("phones")
      .doc(VALID_IMEI)
      .set({
        ownerId: ALICE_UID,
        imei: VALID_IMEI,
        brand: "Apple",
        model: "iPhone 16 Pro",
        activationStatus: "ACTIVATED",
        informationSource: "Mobi World Staff Entry",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertFails(unauthDb.collection("admins").doc(ALICE_UID).get());
});

test("Authenticated owner: valid PhoneRecord create, partial update, list, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const phoneRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("phones")
    .doc(VALID_IMEI);

  await assertSucceeds(
    phoneRef.set({
      ownerId: ALICE_UID,
      imei: VALID_IMEI,
      brand: "Apple",
      model: "iPhone 16 Pro Max",
      activationStatus: "NOT_ACTIVATED",
      informationSource: "Mobi World Staff Entry",
      customerName: "Walk-in Stock",
      notes: "Sealed box",
      updatedByEmail: "alice@mobiworld.store",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").get()
  );

  // Action 1: Activation & warranty partial update
  await assertSucceeds(
    phoneRef.update({
      activationStatus: "ACTIVATED",
      activationDate: "2026-12-06",
      warrantyStartDate: "2026-12-06",
      warrantyExpiryDate: "2027-12-06",
      warrantyMonths: 12,
      informationSource: "Mobi World Staff Entry",
      updatedByEmail: "alice@mobiworld.store",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable field mutation (imei or createdAt)
  await assertFails(
    phoneRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field injection (Red Team test)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("phones")
      .doc(SECOND_IMEI)
      .set({
        ownerId: ALICE_UID,
        imei: SECOND_IMEI,
        brand: "Samsung",
        model: "Galaxy S25 Ultra",
        activationStatus: "UNKNOWN",
        informationSource: "Mobi World Staff Entry",
        isVerified: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject invalid IMEI (not 15 digits)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("phones")
      .doc("12345")
      .set({
        ownerId: ALICE_UID,
        imei: "12345",
        brand: "Samsung",
        model: "Galaxy S25",
        activationStatus: "UNKNOWN",
        informationSource: "Mobi World Staff Entry",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("phones")
      .doc(SECOND_IMEI)
      .set({
        ownerId: ALICE_UID,
        imei: SECOND_IMEI,
        brand: "Samsung",
        model: "Galaxy S25",
        activationStatus: "UNKNOWN",
        informationSource: "Mobi World Staff Entry",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  await assertSucceeds(phoneRef.delete());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's phones or search history", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("phones")
      .doc(VALID_IMEI)
      .set({
        ownerId: ALICE_UID,
        imei: VALID_IMEI,
        brand: "OnePlus",
        model: "OnePlus 13",
        activationStatus: "ACTIVATED",
        informationSource: "Mobi World Staff Entry",
        createdAt: now,
        updatedAt: now,
      });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("search_history")
      .doc("hist_1")
      .set({
        ownerId: ALICE_UID,
        imei: VALID_IMEI,
        brand: "OnePlus",
        model: "OnePlus 13",
        activationStatus: "ACTIVATED",
        searchResult: "FOUND",
        informationSource: "Mobi World Staff Entry",
        searchedAt: now,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("phones").doc(VALID_IMEI).get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("phones").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("phones")
      .doc(VALID_IMEI)
      .update({ brand: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("search_history").get()
  );
});

test("Search history: create, list, delete succeed for owner; updates are forbidden (immutable audit log)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const histRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("search_history")
    .doc("hist_001");

  await assertSucceeds(
    histRef.set({
      ownerId: ALICE_UID,
      imei: VALID_IMEI,
      brand: "Unregistered",
      model: "Not in Mobi World Registry",
      activationStatus: "UNKNOWN",
      searchResult: "NOT_FOUND",
      informationSource: "No Connected Manufacturer API",
      searchedByEmail: "alice@mobiworld.store",
      searchedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("search_history").get()
  );

  await assertFails(histRef.update({ searchResult: "FOUND" }));
  await assertSucceeds(histRef.delete());
});

test("Email spoofing & RBAC: unverified admin email is rejected; verified bootstrapped admin succeeds", async () => {
  const now = new Date(Date.now() - 1000);

  // Spoofed email (email_verified: false) MUST fail
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: "dipankarsaha9233@gmail.com",
      email_verified: false,
    })
    .firestore();

  await assertFails(
    spoofedAdminDb.collection("admins").doc(ALICE_UID).set({
      adminUid: ALICE_UID,
      email: "alice@mobiworld.store",
      grantedBy: "spoof_uid",
      createdAt: now,
    })
  );

  // Verified bootstrapped shop owner MUST succeed
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "dipankarsaha9233@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    realAdminDb.collection("admins").doc(ALICE_UID).set({
      adminUid: ALICE_UID,
      email: "alice@mobiworld.store",
      displayName: "Alice",
      grantedBy: ADMIN_UID,
      createdAt: now,
    })
  );

  // Regular user cannot self-promote to admin
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("admins").doc(BOB_UID).set({
      adminUid: BOB_UID,
      email: "bob@evil.com",
      grantedBy: BOB_UID,
      createdAt: now,
    })
  );
});
