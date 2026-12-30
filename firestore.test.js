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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write CINAR collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("reviews").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("watchRooms").where("memberUids", "array-contains", ALICE_UID).get());
});

test("User profile and library subcollection enforce strict ownership", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Cinema",
      cinemaTheme: "VIOLET_CYAN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("library").doc("tvmaze_1").set({
      userId: ALICE_UID,
      mediaId: "tvmaze_1",
      title: "Dark Horizons",
      mediaType: "SERIES",
      listStatus: "FAVORITE",
      rating: 8.7,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("library").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("library").get());
});

test("Watch Party room supports host control and member join only", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("watchRooms").doc("ROOM100").set({
      hostId: ALICE_UID,
      roomName: "Sci-Fi Night",
      mediaId: "open_sintel",
      mediaTitle: "Sintel",
      streamUrl: "https://example.com/sintel.m3u8",
      status: "active",
      playbackActive: true,
      positionMs: 12000,
      memberUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot hijack playback before or after joining
  await assertFails(bob.collection("watchRooms").doc("ROOM100").update({ playbackActive: false, updatedAt: now }));

  // Bob joins safely
  await assertSucceeds(
    bob.collection("watchRooms").doc("ROOM100").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Query aligned with memberUids
  await assertSucceeds(
    bob.collection("watchRooms").where("memberUids", "array-contains", BOB_UID).get()
  );
});

test("Community reviews enforce ownership for edits and public filter for lists", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("reviews").doc("rev_1").set({
      userId: ALICE_UID,
      authorName: "Alice",
      mediaId: "tvmaze_1",
      mediaTitle: "Dark Horizons",
      rating: 9.0,
      content: "Masterpiece cinematography.",
      containsSpoilers: false,
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bob.collection("reviews").where("visibility", "==", "public").get());
  await assertFails(bob.collection("reviews").doc("rev_1").update({ content: "Hijacked", updatedAt: now }));
  await assertFails(alice.collection("reviews").doc("rev_2").set({
    id: "rev_2",
    userId: ALICE_UID,
    authorName: "Alice",
    mediaId: "tvmaze_1",
    mediaTitle: "Dark Horizons",
    rating: 9.0,
    content: "Bad id key",
    containsSpoilers: false,
    visibility: "public",
    createdAt: now,
    updatedAt: now,
  }));
});
