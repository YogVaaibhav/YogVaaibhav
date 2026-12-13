const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";
const ADMIN_UID = "admin_uid_999";
const ADMIN_EMAIL = "info.yogvaibhav@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function validUserPayload(uid) {
  const ts = pastTime();
  return {
    userId: uid,
    fullName: "Aarav Patel",
    email: "aarav@example.com",
    mobileNumber: "+91 9876543210",
    mobileVerified: true,
    languageCode: "en",
    birthDate: "1992-05-14",
    birthTime: "09:30",
    birthCity: "Ahmedabad, Gujarat, India",
    birthLatitude: 23.0225,
    birthLongitude: 72.5714,
    birthTimezoneId: "Asia/Kolkata",
    birthUtcOffsetMinutes: 330,
    privacyConsentAccepted: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validReportPayload(uid) {
  const ts = pastTime();
  return {
    userId: uid,
    fullName: "Aarav Patel",
    birthDate: "1992-05-14",
    birthTime: "09:30",
    birthCity: "Ahmedabad, Gujarat, India",
    lagnaSign: "Mithuna",
    rashiSign: "Tula",
    nakshatra: "Swati P2",
    birthNumber: 5,
    destinyNumber: 4,
    nameNumber: 3,
    careerPrimaryPath: "BUSINESS",
    dnaVastuArchetype: "Budha-Vayu Commercial Catalyst",
    summaryNote: "Automatic YogVaaibhav Guidance Report",
    recommendedProductCodes: ["VAASTU_MINI_GANESHA", "AGNION_1X", "SOMON"],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validOrderPayload(uid) {
  const ts = pastTime();
  return {
    userId: uid,
    invoiceNumber: "YV-2026-10001",
    customerName: "Aarav Patel",
    customerMobile: "+91 9876543210",
    shippingAddress: "14 SG Highway, Ahmedabad, Gujarat 380054",
    itemsSummary: "Vaastu Mini Ganesha ×1",
    itemCount: 1,
    subtotalInr: 5400,
    gstInr: 972,
    totalInr: 6372,
    paymentMethod: "UPI",
    paymentReference: "TXN-UPI-10001",
    status: "CONFIRMED",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBookingPayload(uid) {
  const ts = pastTime();
  return {
    userId: uid,
    bookingCode: "APT-2026-10001",
    serviceCode: "DNA_VASTU_PERSON",
    serviceTitle: "DNA Vastu of Person",
    customerName: "Aarav Patel",
    customerMobile: "+91 9876543210",
    appointmentDate: "Mon, 14 Dec 2026",
    appointmentSlot: "10:00 AM – 11:00 AM IST",
    consultationNotes: "Focus on home office South-East",
    amountInr: 7500,
    paymentMethod: "UPI",
    paymentReference: "SVC-UPI-10001",
    status: "CONFIRMED",
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("catalog_products").where("active", "==", true).get());
  await assertFails(unauthDb.collection("app_config").doc("guidance_rules").get());
});

test("Owner can create, read, partially update, and delete own profile; shadow & future writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const payload = validUserPayload(ALICE_UID);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(payload));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Mirror YogVaaibhavRepository.saveUserProfile partial update (Gujarati & Marathi)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Aarav K. Patel",
      languageCode: "gu",
      updatedAt: pastTime(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "mr",
      updatedAt: pastTime(800),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "fr",
      updatedAt: pastTime(600),
    })
  );

  // Reject immutable createdAt change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );

  // Reject ghost/shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastTime(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Future User",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Cross-user PII and subcollection isolation is strictly enforced", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("reports").doc("rep_1").set(validReportPayload(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("orders").doc("ord_1").set(validOrderPayload(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("bookings").doc("bkg_1").set(validBookingPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("reports").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("orders").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bookings").get());
});

test("Owner can create and list reports, orders, bookings, and support tickets", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rep_1").set(validReportPayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("reports").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set(validOrderPayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("orders").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("bkg_1").set(validBookingPayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookings").get());

  const ts = pastTime();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_tickets").doc("tkt_1").set({
      userId: ALICE_UID,
      subject: "Vastu Consultation Query",
      message: "Can I share my office floorplan ahead of our call?",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Email spoofing with unverified admin email is rejected; verified admin succeeds", async () => {
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const ts = pastTime();
  const prodPayload = {
    code: "JAPON",
    name: "JapOn",
    priceInr: 45,
    description: "Vedic mantra mindfulness companion",
    intendedPurpose: "Daily spiritual discipline",
    usageInstructions: "Hold during morning mantra meditation",
    recommendationCategory: "Mindfulness",
    active: true,
    createdAt: ts,
    updatedAt: ts,
  };

  // Spoofed unverified email rejected
  await assertFails(spoofedAdminDb.collection("catalog_products").doc("japon").set(prodPayload));
  await assertFails(spoofedAdminDb.collection("users").get());

  // Verified admin allowed
  await assertSucceeds(realAdminDb.collection("catalog_products").doc("japon").set(prodPayload));
  await assertSucceeds(realAdminDb.collection("users").get());
  await assertSucceeds(
    realAdminDb.collection("app_config").doc("guidance_rules").set({
      ayanamsaSystem: "LAHIRI",
      numerologySystem: "CHALDEAN",
      dnaVastuStrictMode: true,
      announcementBanner: "New Year DNA Vastu Slots Open",
      updatedBy: ADMIN_EMAIL,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular user: filtered active catalog query succeeds; unfiltered query fails
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("catalog_products").where("active", "==", true).get());
  await assertFails(aliceDb.collection("catalog_products").get());
  await assertSucceeds(aliceDb.collection("app_config").doc("guidance_rules").get());
  await assertFails(aliceDb.collection("catalog_products").doc("japon").update({ priceInr: 1, updatedAt: pastTime(500) }));
});
