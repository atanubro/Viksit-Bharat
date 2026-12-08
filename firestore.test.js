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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

// --- 1. NOTES & BOOKMARKS ---

test("Unauthenticated user cannot read or write notes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Unauthorized",
      content: "Should fail",
      bookmarked: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create, list, partial update, and delete own notes; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Create matching CloudRepository.saveNote payload (no @DocumentId id field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Digital Public Infrastructure Key Points",
      content: "UPI, Aadhaar, ONDC and DigiLocker drive inclusive growth.",
      topicId: "cat6_t1",
      categoryName: "Artificial intelligence and digital transformation",
      bookmarked: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Subcollection list succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());

  // Partial update preserves createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      title: "Updated DPI Notes",
      bookmarked: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field shadow update & immutable createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set({
      userId: ALICE_UID,
      title: "Future Note",
      content: "Invalid timestamp",
      bookmarked: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());

  // Owner delete succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());
});

// --- 2. IDEAS & INNOVATIONS ---

test("Owner can create, list, update, and delete own ideas; cross-user and oversized fields denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ideas").doc("idea_1").set({
      userId: ALICE_UID,
      title: "Solar Microgrids for Rural Agri-Cold Chains",
      sector: "Renewable energy and green development",
      problem: "Post-harvest losses in remote villages due to intermittent power.",
      solution: "Modular solar-plus-battery cold storage run by village FPOs.",
      methodology: "Pilot in 50 blocks with state energy agencies.",
      estimatedCost: "INR 25 Lakh per village unit",
      expectedBenefits: "35% reduction in perishable crop waste",
      socialEnvImpact: "Clean rural jobs and zero diesel emissions",
      timeline: "2026-2030 phased rollout",
      visionContribution: "Boosts farmer income and green energy goals for 2047.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("ideas").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("ideas").get());

  // Reject extra id field inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("ideas").doc("idea_2").set({
      id: "idea_2",
      userId: ALICE_UID,
      title: "Bad Payload",
      sector: "Education",
      problem: "Problem",
      solution: "Solution",
      createdAt: created,
      updatedAt: created,
    })
  );
});

// --- 3. ONLINE DISCUSSION ROOMS & MESSAGES ---

test("Discussion room creation, member join, messaging, filtered queries, and terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Alice creates room
  await assertSucceeds(
    aliceDb.collection("rooms").doc("VB2047A").set({
      creatorId: ALICE_UID,
      roomCode: "VB2047A",
      topicTitle: "AI in Public Healthcare by 2047",
      categoryName: "Healthcare and public welfare",
      moderatorName: "Alice",
      status: "active",
      memberUids: [ALICE_UID],
      durationMinutes: 30,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Unfiltered rooms list fails; filtered by memberUids succeeds
  await assertFails(aliceDb.collection("rooms").get());
  await assertSucceeds(
    aliceDb.collection("rooms").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Bob can get active room by code and join (adding only himself)
  await assertSucceeds(bobDb.collection("rooms").doc("VB2047A").get());
  await assertSucceeds(
    bobDb.collection("rooms").doc("VB2047A").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Bob cannot hijack creator-only fields
  await assertFails(
    bobDb.collection("rooms").doc("VB2047A").update({
      status: "ended",
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Bob posts a message matching denormalized memberUids
  await assertSucceeds(
    bobDb.collection("rooms").doc("VB2047A").collection("messages").doc("msg_1").set({
      roomId: "VB2047A",
      authorId: BOB_UID,
      authorName: "Bob",
      stance: "for",
      body: "Telemedicine combined with AI diagnostics bridges rural specialist gaps.",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Filtered message query succeeds; unfiltered fails
  await assertSucceeds(
    aliceDb
      .collection("rooms")
      .doc("VB2047A")
      .collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(aliceDb.collection("rooms").doc("VB2047A").collection("messages").get());

  // Alice ends room (terminal state)
  await assertSucceeds(
    aliceDb.collection("rooms").doc("VB2047A").update({
      status: "ended",
      summary: "Strong consensus on ethical AI diagnostics paired with rural broadband.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Further updates after ended status fail (terminal state lock)
  await assertFails(
    aliceDb.collection("rooms").doc("VB2047A").update({
      summary: "Post-close edit should fail",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
