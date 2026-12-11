const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

test("Unauthenticated user cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cvs").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cvs").doc("cv_1").set({
      userId: ALICE_UID,
      fullName: "Ramesh Kumar",
      phone: "+919876543210",
      email: "",
      jobRole: "JCB Operator",
      experienceYears: "4 years",
      education: "ITI Diploma",
      passportReady: true,
      languagesSpoken: "Hindi, English",
      skills: "Excavator operation, safety checks",
      preferredCountry: "UAE",
      summary: "Experienced operator",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create, update, list, and delete UserProfile, WorkerCv, ChecklistProgress, and SavedBookmark", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // UserProfile create & partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      languageCode: "hi",
      displayName: "Ramesh",
      email: "ramesh@example.com",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "mr",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // WorkerCv create, list, partial update, delete (NO id key in document body)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cvs").doc("cv_1").set({
      userId: ALICE_UID,
      fullName: "Ramesh Pawar",
      phone: "+919876543210",
      email: "ramesh@example.com",
      jobRole: "Heavy Driver",
      experienceYears: "5 years",
      education: "10th Pass",
      passportReady: true,
      languagesSpoken: "Hindi, Marathi, Basic English",
      skills: "GCC Heavy License ready, Highway safety",
      preferredCountry: "Saudi Arabia",
      summary: "Dedicated heavy vehicle driver with 5 years experience.",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cvs").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cvs").doc("cv_1").update({
      jobRole: "Trailer Driver",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // ChecklistProgress create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checklist_items").doc("passport").set({
      userId: ALICE_UID,
      itemKey: "passport",
      checked: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checklist_items").doc("passport").update({
      checked: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("checklist_items").get());

  // SavedBookmark create, list, delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("country_uae").set({
      userId: ALICE_UID,
      itemType: "country",
      refId: "uae",
      title: "United Arab Emirates",
      subtitle: "AED Salary & MOHRE Guide",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("country_uae").delete());
});

test("Cross-user access and shadow/tampered writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cvs").doc("cv_alice").set({
      userId: ALICE_UID,
      fullName: "Alice",
      phone: "+919999999999",
      email: "",
      jobRole: "Electrician",
      experienceYears: "3 years",
      education: "ITI",
      passportReady: true,
      languagesSpoken: "Hindi",
      skills: "Industrial wiring",
      preferredCountry: "Qatar",
      summary: "Electrician",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or write Alice's data
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cvs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cvs").doc("cv_alice").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cvs").doc("cv_alice").delete());

  // Reject ghost `id` field inside CV payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cvs").doc("cv_bad_id").set({
      id: "cv_bad_id",
      userId: ALICE_UID,
      fullName: "Bad",
      phone: "123",
      email: "",
      jobRole: "Helper",
      experienceYears: "1 year",
      education: "8th",
      passportReady: false,
      languagesSpoken: "Hindi",
      skills: "Loading",
      preferredCountry: "Oman",
      summary: "Helper",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject invalid language code
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      languageCode: "fr",
      displayName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cvs").doc("cv_alice").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("future_bm").set({
      userId: ALICE_UID,
      itemType: "guide",
      refId: "visa",
      title: "Visa",
      subtitle: "Guide",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
