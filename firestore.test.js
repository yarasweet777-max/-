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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("schedule").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Yara",
      notificationsEnabled: true,
      darkModeEnabled: false,
      languageCode: "ar",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("UserProfile: owner create/read/update succeed; cross-user, list, and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "يارا الصلبي",
      bio: "طالبة مجتهدة",
      notificationsEnabled: true,
      darkModeEnabled: false,
      languageCode: "ar",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      darkModeEnabled: true,
      languageCode: "en",
      updatedAt: updated,
    })
  );

  // List on /users collection is forbidden
  await assertFails(aliceDb.collection("users").get());
  // Cross-user access forbidden
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: updated }));
  // Immutable field mutation forbidden
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ createdAt: updated, updatedAt: updated }));
  // Ghost field forbidden
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ isAdmin: true, updatedAt: updated })
  );
  // Future timestamp forbidden
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ updatedAt: new Date(Date.now() + 60000) })
  );
});

test("StudyTask: owner CRUD and list succeed; invalid fields, id key, and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);
  const aliceTasks = aliceDb.collection("users").doc(ALICE_UID).collection("tasks");

  await assertSucceeds(
    aliceTasks.doc("task_1").set({
      userId: ALICE_UID,
      title: "حل واجب الرياضيات",
      subject: "الرياضيات",
      taskType: "HOMEWORK",
      notes: "صفحة 42 من كتاب الطالب",
      dueDateMillis: Date.now() + 3600000,
      dueTimeText: "8:00 م",
      reminderEnabled: true,
      priority: "HIGH",
      status: "IN_PROGRESS",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Empty or populated subcollection list succeeds for owner
  await assertSucceeds(aliceTasks.get());
  await assertSucceeds(aliceTasks.doc("task_1").get());

  // Partial update toggling status succeeds
  await assertSucceeds(
    aliceTasks.doc("task_1").update({
      status: "COMPLETED",
      updatedAt: updated,
    })
  );

  // Cross-user read/list/update/delete denied
  const bobRef = bobDb.collection("users").doc(ALICE_UID).collection("tasks");
  await assertFails(bobRef.get());
  await assertFails(bobRef.doc("task_1").get());
  await assertFails(bobRef.doc("task_1").update({ status: "IN_PROGRESS", updatedAt: updated }));
  await assertFails(bobRef.doc("task_1").delete());

  // Reject @DocumentId `id` field inside document body
  await assertFails(
    aliceTasks.doc("task_2").set({
      id: "task_2",
      userId: ALICE_UID,
      title: "Extra id",
      subject: "الأحياء",
      taskType: "EXAM",
      dueDateMillis: Date.now(),
      dueTimeText: "7:00 م",
      reminderEnabled: false,
      priority: "MEDIUM",
      status: "IN_PROGRESS",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid enum & oversized title
  await assertFails(
    aliceTasks.doc("task_1").update({ taskType: "UNKNOWN", updatedAt: updated })
  );
  await assertFails(
    aliceTasks.doc("task_1").update({ title: "أ".repeat(121), updatedAt: updated })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceTasks.doc("task_1").update({ createdAt: updated, updatedAt: updated })
  );

  await assertSucceeds(aliceTasks.doc("task_1").delete());
});

test("ScheduleEntry: owner CRUD succeeds; bad time ranges and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);
  const aliceSchedule = aliceDb.collection("users").doc(ALICE_UID).collection("schedule");

  await assertSucceeds(
    aliceSchedule.doc("sched_1").set({
      userId: ALICE_UID,
      subject: "الرياضيات",
      dayOfWeek: 0,
      startTimeMinutes: 480,
      endTimeMinutes: 525,
      roomOrNote: "معمل 1",
      colorIndex: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceSchedule.get());
  await assertSucceeds(
    aliceSchedule.doc("sched_1").update({
      subject: "اللغة الإنجليزية",
      startTimeMinutes: 600,
      endTimeMinutes: 645,
      updatedAt: updated,
    })
  );

  // End time must be greater than start time
  await assertFails(
    aliceSchedule.doc("sched_2").set({
      userId: ALICE_UID,
      subject: "الفيزياء",
      dayOfWeek: 1,
      startTimeMinutes: 600,
      endTimeMinutes: 550,
      colorIndex: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Day of week bounds 0..6
  await assertFails(
    aliceSchedule.doc("sched_1").update({ dayOfWeek: 7, updatedAt: updated })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("schedule").get());
  await assertSucceeds(aliceSchedule.doc("sched_1").delete());
});
