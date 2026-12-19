const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_01";
const BOB_UID = "bob_uid_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = pastTimestamp();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceCue",
      avatarId: "champion",
      xp: 0,
      matchesPlayed: 0,
      matchesWon: 0,
      matchesLost: 0,
      rankLabel: "Bronze Cue",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(unauthDb.collection("rooms").doc("ABC234").get());
  await assertFails(unauthDb.collection("usernames").doc("alicecue").get());
});

test("User profile: owner can create/read/update, cross-user access and list are blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTimestamp(10000);

  // Create aligned with Kotlin payload (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceCue",
      avatarId: "champion",
      email: "alice@example.com",
      xp: 120,
      matchesPlayed: 2,
      matchesWon: 1,
      matchesLost: 1,
      rankLabel: "Bronze Cue",
      migratedFromGuestId: "GST-ABCD-1234",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner read succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Cross-user read & update MUST fail (protects PII / email)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xp: 99999 }));
  // Scraping users list MUST fail
  await assertFails(bobDb.collection("users").get());

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 260,
      matchesPlayed: 3,
      matchesWon: 2,
      matchesLost: 1,
      rankLabel: "Silver Felt",
      updatedAt: pastTimestamp(1000),
    })
  );

  // Shadow update with ghost field or immutable createdAt fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastTimestamp(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastTimestamp(500),
      updatedAt: pastTimestamp(500),
    })
  );

  // Inconsistent matches math fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      matchesPlayed: 9,
      matchesWon: 2,
      matchesLost: 1,
      updatedAt: pastTimestamp(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 300,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Match history subcollection: owner-only immutable records", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_01").set({
      modeLabel: "8-Ball Practice",
      opponentName: "Solo Table",
      won: true,
      xpEarned: 60,
      ballsPotted: 5,
      playedAt: pastTimestamp(1000),
    })
  );

  // Owner list succeeds on empty or populated subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").get()
  );

  // Cross-user read fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("matches").get()
  );

  // Immutable match cannot be updated
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_01").update({
      won: false,
      xpEarned: 500,
    })
  );
});

test("Username uniqueness registry prevents duplicates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("usernames").doc("emeraldshark").set({
      userId: ALICE_UID,
      username: "EmeraldShark",
      createdAt: pastTimestamp(1000),
    })
  );

  // Bob can check availability via get, cannot list, cannot overwrite
  await assertSucceeds(bobDb.collection("usernames").doc("emeraldshark").get());
  await assertFails(bobDb.collection("usernames").get());
  await assertFails(
    bobDb.collection("usernames").doc("emeraldshark").set({
      userId: BOB_UID,
      username: "EmeraldShark",
      createdAt: pastTimestamp(500),
    })
  );
  await assertFails(bobDb.collection("usernames").doc("emeraldshark").delete());

  // Alice can release her own claim
  await assertSucceeds(aliceDb.collection("usernames").doc("emeraldshark").delete());
});

test("Private rooms: create, invitation get, member-filtered list, join, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTimestamp(5000);

  await assertSucceeds(
    aliceDb.collection("rooms").doc("K7M9P2").set({
      hostId: ALICE_UID,
      hostName: "AliceCue",
      modeLabel: "8-Ball Private",
      status: "WAITING",
      memberUids: [ALICE_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered member query succeeds; unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("rooms").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("rooms").get());

  // Bob joins with valid invitation code
  await assertSucceeds(
    bobDb.collection("rooms").doc("K7M9P2").update({
      status: "ACTIVE",
      memberUids: [ALICE_UID, BOB_UID],
      guestPlayerId: BOB_UID,
      guestPlayerName: "BobBreak",
      updatedAt: pastTimestamp(1000),
    })
  );

  // Host finishes room
  await assertSucceeds(
    aliceDb.collection("rooms").doc("K7M9P2").update({
      status: "FINISHED",
      updatedAt: pastTimestamp(500),
    })
  );

  // Terminal state lock prevents updates after FINISHED
  await assertFails(
    aliceDb.collection("rooms").doc("K7M9P2").update({
      status: "WAITING",
      updatedAt: pastTimestamp(100),
    })
  );
});
