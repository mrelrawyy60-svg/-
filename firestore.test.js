const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hero_123";
const BOB_UID = "bob_hero_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProgress(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    name: "بطل المستقبل",
    avatarIndex: 0,
    totalStars: 20,
    sorterBestScore: 0,
    quizBestScore: 0,
    matchBestMoves: 0,
    dailyChallengeDay: "",
    completedLessonIds: ["l_truth"],
    recitedSurahIds: ["fatiha"],
    writtenAyahCount: 1,
    prayedTodayDay: "2026-12-10",
    prayedTodayIds: ["FAJR"],
    familyTimeId: "after_maghrib",
    familyHadithId: "h_prayer",
    familyGatheringCount: 1,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validPathPayload(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    title: "مسار الصدق والأمانة",
    creatorName: "يوسف",
    themeIndex: 0,
    stations: [
      {
        id: "st_1",
        kind: "CUSTOM_SCENARIO",
        refId: "",
        title: "الصدق في القول",
        prompt: "ماذا تفعل إذا كسرت كوباً دون قصد؟",
        options: ["أخبر أمي بصدق", "أخفي الأمر"],
        correctIndex: 0,
        explanation: "الصدق يهدي إلى البر",
        halalTag: true,
      },
    ],
    completedIndices: [],
    peerImported: false,
    shareCode: "MASAR1:demo",
    createdAt: timestamp,
    updatedAt: timestamp,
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

test("Unauthenticated user cannot read or write user progress or paths", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProgress(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("paths").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("paths").doc("p1").set(validPathPayload(ALICE_UID)));
});

test("Authenticated owner can create, update identity, update progress, and read own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(userRef.set(validUserProgress(ALICE_UID)));
  await assertSucceeds(userRef.get());

  // Partial update: identity action
  await assertSucceeds(
    userRef.update({
      name: "أحمد البطل",
      avatarIndex: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: progress action
  await assertSucceeds(
    userRef.update({
      totalStars: 35,
      completedLessonIds: ["l_truth", "l_honesty"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    userRef.update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    userRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    userRef.update({
      name: "تلاعب",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or modify Alice's profile or paths", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(ALICE_UID).set(validUserProgress(ALICE_UID));
    await adminDb.collection("users").doc(ALICE_UID).collection("paths").doc("p_alice").set(validPathPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      totalStars: 999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("paths").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("paths").doc("p_alice").delete()
  );
});

test("Authenticated owner can create, list (including empty), complete stations, and delete paths", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const pathsCol = aliceDb.collection("users").doc(ALICE_UID).collection("paths");

  // Empty subcollection list succeeds
  await assertSucceeds(pathsCol.get());

  // Create valid path without 'id' field in payload
  await assertSucceeds(pathsCol.doc("starter_1").set(validPathPayload(ALICE_UID)));
  await assertSucceeds(pathsCol.get());

  // Complete station partial update
  await assertSucceeds(
    pathsCol.doc("starter_1").update({
      completedIndices: [0],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject extra 'id' field on create (DocumentId protection)
  const payloadWithId = { ...validPathPayload(ALICE_UID), id: "bad_id" };
  await assertFails(pathsCol.doc("bad_doc").set(payloadWithId));

  // Delete own path
  await assertSucceeds(pathsCol.doc("starter_1").delete());
});
