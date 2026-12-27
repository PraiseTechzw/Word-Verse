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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboards").where("visible", "==", true).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      avatarInitial: "A",
      totalPoints: 0,
      coins: 50,
      streakDays: 0,
      gamesPlayed: 0,
      wins: 0,
      preferredDifficulty: "BEGINNER",
      unlockedBadges: [],
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile create, partial update, cross-user denial, and shadow field guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Wordsmith",
      avatarInitial: "A",
      totalPoints: 120,
      coins: 150,
      streakDays: 2,
      gamesPlayed: 3,
      wins: 2,
      lastDailyClaimDate: "2026-12-24",
      preferredDifficulty: "INTERMEDIATE",
      unlockedBadges: ["first_win"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalPoints: 250,
      coins: 180,
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot read or modify Alice's private profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ totalPoints: 9999, updatedAt: pastDate(500) }));

  // Shadow/extra field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Game progress and match history subcollections enforce ownership and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(4000);

  // List empty subcollection succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("progress").get());

  // Create progress doc 11 (Wordle)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("game_11").set({
      gameNumber: 11,
      bestScore: 180,
      timesPlayed: 1,
      wins: 1,
      bestDifficulty: "INTERMEDIATE",
      completed: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Update progress doc
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("game_11").update({
      bestScore: 220,
      timesPlayed: 2,
      wins: 2,
      updatedAt: pastDate(500),
    })
  );

  // Reject mutating gameNumber
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("game_11").update({
      gameNumber: 12,
      updatedAt: pastDate(500),
    })
  );

  // Cross-user rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("progress").get());

  // Match record create succeeds, update fails (immutable log)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("m_1").set({
      gameNumber: 11,
      gameTitle: "Wordle Challenge",
      difficulty: "INTERMEDIATE",
      score: 180,
      won: true,
      durationSeconds: 42,
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("m_1").update({
      score: 999,
    })
  );
});

test("Leaderboard enforces visible filter, owner writes, and blocks spoofing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("leaderboards").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      avatarInitial: "A",
      totalPoints: 400,
      wins: 5,
      streakDays: 3,
      gamesCompleted: 4,
      visible: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(bobDb.collection("leaderboards").where("visible", "==", true).get());

  // Unfiltered query fails
  await assertFails(bobDb.collection("leaderboards").get());

  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(
    bobDb.collection("leaderboards").doc(ALICE_UID).update({
      totalPoints: 10000,
      updatedAt: pastDate(500),
    })
  );
});

test("Tournament entries enforce visibility filter, owner writes, and immutable tournamentId", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);
  const tid = "daily_2026_361";

  // Unauth cannot read
  await assertFails(
    unauthDb.collection("tournaments").doc(tid).collection("entries").where("visible", "==", true).get()
  );

  // Alice creates her tournament entry
  await assertSucceeds(
    aliceDb.collection("tournaments").doc(tid).collection("entries").doc(ALICE_UID).set({
      userId: ALICE_UID,
      tournamentId: tid,
      displayName: "Alice",
      avatarInitial: "A",
      bestScore: 340,
      runs: 1,
      wins: 1,
      gameNumber: 53,
      visible: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can list visible entries in the tournament
  await assertSucceeds(
    bobDb.collection("tournaments").doc(tid).collection("entries").where("visible", "==", true).get()
  );

  // Unfiltered list fails
  await assertFails(
    bobDb.collection("tournaments").doc(tid).collection("entries").get()
  );

  // Alice updates her best score cleanly
  await assertSucceeds(
    aliceDb.collection("tournaments").doc(tid).collection("entries").doc(ALICE_UID).update({
      bestScore: 490,
      runs: 2,
      wins: 2,
      updatedAt: pastDate(500),
    })
  );

  // Bob cannot spoof or modify Alice's tournament entry
  await assertFails(
    bobDb.collection("tournaments").doc(tid).collection("entries").doc(ALICE_UID).update({
      bestScore: 9999,
      updatedAt: pastDate(500),
    })
  );

  // Immutable tournamentId rejected
  await assertFails(
    aliceDb.collection("tournaments").doc(tid).collection("entries").doc(ALICE_UID).update({
      tournamentId: "other_tid",
      updatedAt: pastDate(500),
    })
  );
});
