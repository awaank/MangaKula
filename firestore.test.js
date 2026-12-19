import rulesTesting from "@firebase/rules-unit-testing";
import { test, before, after, beforeEach } from "node:test";
import fs from "node:fs";

const { initializeTestEnvironment, assertFails, assertSucceeds } = rulesTesting;

const firebaseConfig = JSON.parse(fs.readFileSync("./firebase.json", "utf8"));
const firestoreEmulator = firebaseConfig.emulators?.firestore ?? {};
const PROJECT_ID = "demo-no-project";
const EMULATOR_HOST = firestoreEmulator.host ?? "127.0.0.1";
const EMULATOR_PORT = Number(firestoreEmulator.port ?? 8085);

let testEnv;
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: EMULATOR_HOST,
      port: EMULATOR_PORT,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      bio: "",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    }),
  );
});

test("Authenticated owner can create and update valid profile with Top 3 manga", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Awan Pembaca",
      email: "awan@example.com",
      bio: "Suka baca manga action dan fantasy setiap malam.",
      photoUrl: "https://example.com/photo.jpg",
      topMangaIds: ["m1", "m2", "m3"],
      topMangaTitles: ["One Piece", "Vagabond", "Berserk"],
      topMangaCovers: [
        "https://example.com/1.jpg",
        "https://example.com/2.jpg",
        "https://example.com/3.jpg",
      ],
      topMangaLangs: ["ja", "ja", "ja"],
      createdAt: created,
      updatedAt: created,
    }),
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Awan MangaKula",
      bio: "Marathon komik dari pagi sampai lupa mandi.",
      updatedAt: new Date(Date.now() - 1000),
    }),
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
});

test("Rejects cross-user read/write, extra keys, >3 top manga, future timestamps, and immutable field tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      bio: "Bio singkat",
      createdAt: created,
      updatedAt: created,
    }),
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    }),
  );

  // Reject ghost field / @DocumentId `id`
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      displayName: "Bob",
      bio: "",
      createdAt: created,
      updatedAt: created,
    }),
  );

  // Reject >3 top manga
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      topMangaIds: ["1", "2", "3", "4"],
      updatedAt: new Date(Date.now() - 1000),
    }),
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Future",
      updatedAt: new Date(Date.now() + 60000),
    }),
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    }),
  );
});
