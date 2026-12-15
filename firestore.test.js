const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

test("Unauthenticated user: denied read and write on all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("donors").where("visibility", "==", "community").get());
  await assertFails(
    unauthDb.collection("blood_requests").where("visibility", "==", "community").get()
  );
  await assertFails(
    unauthDb.collection("donors").doc(ALICE_UID).set({
      ownerUid: ALICE_UID,
      donorCode: "RS-1042",
      name: "Alice",
      bloodGroup: "O+",
      districtArea: "মধুপুর, টাঙ্গাইল",
      available: true,
      phone: "01711223344",
      lastDonationDate: "কখনো দান করিনি",
      visibility: "community",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Private users/{uid}: strict owner-only access and PIN validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      donorCode: "RS-1042",
      pin: "1234",
      name: "মোঃ আরিফুল ইসলাম",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid PIN format rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      pin: "abcd",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      pin: "9999",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Donors collection: pre-create get on own uid succeeds, other non-existent doc fails, community query & owner writes succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Critical parity check: registerOrUpdateDonor() & observeMyDonorProfile() call get() on donors/{uid} BEFORE creation
  await assertSucceeds(aliceDb.collection("donors").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Cross-user get on non-existent donor doc must fail
  await assertFails(bobDb.collection("donors").doc(ALICE_UID).get());

  // Batch write mirroring registerOrUpdateDonor() when both users/{uid} and donors/{uid} are created together
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("users").doc(ALICE_UID), {
    userId: ALICE_UID,
    donorCode: "RS-1042",
    pin: "1234",
    name: "মোঃ আরিফুল ইসলাম",
    createdAt: now,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("donors").doc(ALICE_UID), {
    ownerUid: ALICE_UID,
    donorCode: "RS-1042",
    name: "মোঃ আরিফুল ইসলাম",
    bloodGroup: "O+",
    districtArea: "মধুপুর, টাঙ্গাইল",
    available: true,
    phone: "01711-234501",
    lastDonationDate: "কখনো দান করিনি",
    visibility: "community",
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Existing community donor doc is readable by other signed-in community members
  await assertSucceeds(bobDb.collection("donors").doc(ALICE_UID).get());

  // Aligned query succeeds for any signed-in community member
  await assertSucceeds(
    bobDb.collection("donors").where("visibility", "==", "community").get()
  );

  // Unfiltered query rejected
  await assertFails(bobDb.collection("donors").get());

  // Cross-user update rejected
  await assertFails(
    bobDb.collection("donors").doc(ALICE_UID).update({
      available: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("donors").doc(ALICE_UID).update({
      available: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field / extra id field rejected
  await assertFails(
    aliceDb.collection("donors").doc("extra_doc").set({
      id: "extra_doc",
      ownerUid: ALICE_UID,
      donorCode: "RS-1043",
      name: "Test",
      bloodGroup: "A+",
      districtArea: "মধুপুর",
      available: true,
      phone: "01711223344",
      lastDonationDate: "কখনো দান করিনি",
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Blood requests: community query, owner create/fulfill, terminal lock after fulfilled", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("blood_requests").doc("REQ-2041").set({
      ownerUid: ALICE_UID,
      requestCode: "REQ-2041",
      requesterDonorCode: "RS-1042",
      patientName: "আব্দুল করিম",
      bloodGroup: "O+",
      bagsNeeded: 2,
      hospitalLocation: "মধুপুর উপজেলা স্বাস্থ্য কমপ্লেক্স",
      districtArea: "মধুপুর, টাঙ্গাইল",
      contactPhone: "01722-112233",
      urgencyLevel: "অতি জরুরি",
      neededWhen: "আজকের মধ্যে",
      notes: "জরুরি অপারেশন",
      fulfilled: false,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can query community requests
  await assertSucceeds(
    bobDb.collection("blood_requests").where("visibility", "==", "community").get()
  );

  // Bob cannot fulfill Alice's request
  await assertFails(
    bobDb.collection("blood_requests").doc("REQ-2041").update({
      fulfilled: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice fulfills her request
  await assertSucceeds(
    aliceDb.collection("blood_requests").doc("REQ-2041").update({
      fulfilled: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state locking: cannot modify after fulfilled == true
  await assertFails(
    aliceDb.collection("blood_requests").doc("REQ-2041").update({
      fulfilled: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cleanup legacy sample_ documents: owner can query by ownerUid and delete, non-owner denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("donors").doc("sample_rs_1001").set({
      ownerUid: ALICE_UID,
      donorCode: "RS-1001",
      name: "Sample",
      bloodGroup: "O+",
      districtArea: "মধুপুর",
      available: true,
      phone: "01711-234501",
      lastDonationDate: "কখনো দান করিনি",
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    });
    await ctx.firestore().collection("blood_requests").doc("sample_req_2001").set({
      ownerUid: ALICE_UID,
      requestCode: "REQ-2001",
      requesterDonorCode: "COMMUNITY",
      patientName: "Sample",
      bloodGroup: "O+",
      bagsNeeded: 1,
      hospitalLocation: "মধুপুর",
      districtArea: "মধুপুর",
      contactPhone: "01722-112233",
      urgencyLevel: "জরুরি",
      neededWhen: "আজ",
      notes: "",
      fulfilled: false,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Non-owner cannot delete sample docs
  await assertFails(bobDb.collection("donors").doc("sample_rs_1001").delete());
  await assertFails(bobDb.collection("blood_requests").doc("sample_req_2001").delete());

  // Owner queries match cleanupLegacySampleData()
  await assertSucceeds(aliceDb.collection("donors").where("ownerUid", "==", ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("blood_requests").where("ownerUid", "==", ALICE_UID).get()
  );

  // Owner batch deletion succeeds
  const batch = aliceDb.batch();
  batch.delete(aliceDb.collection("donors").doc("sample_rs_1001"));
  batch.delete(aliceDb.collection("blood_requests").doc("sample_req_2001"));
  await assertSucceeds(batch.commit());
});

test("Facebook URL field: valid create/update succeeds on donors and requests, >200 chars rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("donors").doc(ALICE_UID).set({
      ownerUid: ALICE_UID,
      donorCode: "RS-2050",
      name: "মোঃ আরিফুল ইসলাম",
      bloodGroup: "O+",
      districtArea: "মধুপুর, টাঙ্গাইল",
      available: true,
      phone: "01711234501",
      lastDonationDate: "কখনো দান করিনি",
      facebookUrl: "https://www.facebook.com/ariful.madhupur",
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("donors").doc(ALICE_UID).update({
      facebookUrl: "https://www.facebook.com/ariful.updated",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("donors").doc(ALICE_UID).update({
      facebookUrl: "https://www.facebook.com/" + "a".repeat(200),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("blood_requests").doc("REQ-3001").set({
      ownerUid: ALICE_UID,
      requestCode: "REQ-3001",
      requesterDonorCode: "RS-2050",
      patientName: "আব্দুল করিম",
      bloodGroup: "O+",
      bagsNeeded: 1,
      hospitalLocation: "মধুপুর উপজেলা স্বাস্থ্য কমপ্লেক্স",
      districtArea: "মধুপুর, টাঙ্গাইল",
      contactPhone: "01722112233",
      urgencyLevel: "অতি জরুরি",
      neededWhen: "আজকের মধ্যে",
      notes: "জরুরি প্রয়োজন",
      facebookUrl: "https://www.facebook.com/ariful.updated",
      fulfilled: false,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );
});
