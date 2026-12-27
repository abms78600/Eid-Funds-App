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
const EID_ID = "eid_2027_1";
const RECORD_ID = "rec_001";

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

function makeEidPayload(userId, name, created = new Date(Date.now() - 5000)) {
  return {
    userId,
    name,
    createdAt: created,
    updatedAt: created,
  };
}

function makeRecordPayload(
  userId,
  eidId,
  overrides = {},
  created = new Date(Date.now() - 3000)
) {
  const masjidPaisa = overrides.masjidPaisa ?? 50000;
  const qariPaisa = overrides.qariPaisa ?? 30000;
  const sufiRafiqPaisa = overrides.sufiRafiqPaisa ?? 20000;
  const niamatPaisa = overrides.niamatPaisa ?? 10000;
  return {
    userId,
    eidId,
    personName: "Muhammad Ali",
    masjidPaisa,
    qariPaisa,
    sufiRafiqPaisa,
    niamatPaisa,
    totalPaisa: masjidPaisa + qariPaisa + sufiRafiqPaisa + niamatPaisa,
    createdAt: created,
    updatedAt: created,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write Eids or records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/eids`).get());
  await assertFails(
    unauthDb
      .collection(`users/${ALICE_UID}/eids`)
      .doc(EID_ID)
      .set(makeEidPayload(ALICE_UID, "Eid 1"))
  );
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/eids/${EID_ID}/records`).get()
  );
});

test("Owner can CRUD Eid ledgers and partial rename preserves createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const eidRef = aliceDb.collection(`users/${ALICE_UID}/eids`).doc(EID_ID);
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(eidRef.set(makeEidPayload(ALICE_UID, "عید الفطر", created)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/eids`).get());
  await assertSucceeds(
    eidRef.update({ name: "Eid-ul-Fitr 2027", updatedAt: new Date(Date.now() - 1000) })
  );

  // Reject ghost field on create
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/eids`)
      .doc("eid_extra")
      .set({ ...makeEidPayload(ALICE_UID, "Ghost", created), id: "eid_extra" })
  );

  // Reject createdAt mutation
  await assertFails(
    eidRef.update({
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/eids`)
      .doc("eid_future")
      .set(makeEidPayload(ALICE_UID, "Future", new Date(Date.now() + 60000)))
  );

  await assertSucceeds(eidRef.delete());
});

test("Owner can CRUD contribution records with exact arithmetic validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const eidRef = aliceDb.collection(`users/${ALICE_UID}/eids`).doc(EID_ID);
  await assertSucceeds(eidRef.set(makeEidPayload(ALICE_UID, "Eid 1")));

  const recRef = eidRef.collection("records").doc(RECORD_ID);
  await assertSucceeds(recRef.set(makeRecordPayload(ALICE_UID, EID_ID)));

  // Reject mismatched totalPaisa
  await assertFails(
    eidRef
      .collection("records")
      .doc("rec_bad_sum")
      .set(makeRecordPayload(ALICE_UID, EID_ID, { totalPaisa: 999 }))
  );

  // Reject negative amount
  await assertFails(
    eidRef
      .collection("records")
      .doc("rec_neg")
      .set(makeRecordPayload(ALICE_UID, EID_ID, { masjidPaisa: -100 }))
  );

  // Allow zero amounts across all categories
  await assertSucceeds(
    eidRef
      .collection("records")
      .doc("rec_zero")
      .set(
        makeRecordPayload(ALICE_UID, EID_ID, {
          masjidPaisa: 0,
          qariPaisa: 0,
          sufiRafiqPaisa: 0,
          niamatPaisa: 0,
          totalPaisa: 0,
        })
      )
  );

  // Partial update recomputing totalPaisa succeeds
  await assertSucceeds(
    recRef.update({
      personName: "Ahmed Raza",
      masjidPaisa: 100000,
      qariPaisa: 50000,
      sufiRafiqPaisa: 0,
      niamatPaisa: 25000,
      totalPaisa: 175000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject list query missing auth or cross-user read
  await assertSucceeds(eidRef.collection("records").get());
  await assertSucceeds(recRef.delete());
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection(`users/${BOB_UID}/eids`).doc(EID_ID).set(makeEidPayload(BOB_UID, "Bob Eid"));
    await db
      .collection(`users/${BOB_UID}/eids/${EID_ID}/records`)
      .doc(RECORD_ID)
      .set(makeRecordPayload(BOB_UID, EID_ID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection(`users/${BOB_UID}/eids`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/eids`).doc(EID_ID).get());
  await assertFails(
    aliceDb.collection(`users/${BOB_UID}/eids/${EID_ID}/records`).doc(RECORD_ID).get()
  );
  await assertFails(
    aliceDb
      .collection(`users/${BOB_UID}/eids/${EID_ID}/records`)
      .doc(RECORD_ID)
      .update({ personName: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );
});

test("Orphan record without parent Eid is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/eids/missing_eid/records`)
      .doc(RECORD_ID)
      .set(makeRecordPayload(ALICE_UID, "missing_eid"))
  );
});
