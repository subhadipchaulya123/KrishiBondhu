import { readFileSync } from "node:fs";
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} from "@firebase/rules-unit-testing";

import {
  doc,
  getDoc,
  getDocs,
  collection,
  setDoc,
  updateDoc,
  deleteDoc
} from "firebase/firestore";

const PROJECT_ID = "demo-krishibondhu";

const rules = readFileSync(new URL("../firestore.rules", import.meta.url), "utf8");

const testEnv = await initializeTestEnvironment({
  projectId: PROJECT_ID,
  firestore: {
    rules,
    host: "127.0.0.1",
    port: 8080
  }
});

async function runTest(name, testFunction) {
  try {
    await testFunction();
    console.log("PASS:", name);
  } catch (error) {
    console.error("FAIL:", name);
    console.error(error.message);
    process.exitCode = 1;
  }
}

try {
  // Seed test data without applying security rules.
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();

    await setDoc(doc(db, "users/farmer1"), {
      name: "Test Farmer",
      role: "farmer"
    });

    await setDoc(doc(db, "users/buyer1"), {
      name: "Test Buyer",
      role: "buyer"
    });

    await setDoc(doc(db, "users/other1"), {
      name: "Other Farmer",
      role: "farmer"
    });

    await setDoc(doc(db, "listings/existing1"), {
      id: "existing1",
      ownerId: "farmer1",
      role: "farmer",
      status: "available",
      createdAt: 1000,
      crop: "Rice"
    });
  });

  const farmerDb = testEnv.authenticatedContext("farmer1").firestore();
  const buyerDb = testEnv.authenticatedContext("buyer1").firestore();
  const otherDb = testEnv.authenticatedContext("other1").firestore();
  const anonymousDb = testEnv.unauthenticatedContext().firestore();

  console.log("\n===== FIRESTORE SECURITY TESTS =====\n");

  await runTest("Farmer can read marketplace listings", async () => {
    await assertSucceeds(getDocs(collection(farmerDb, "listings")));
  });

  await runTest("Buyer can read marketplace listings", async () => {
    await assertSucceeds(getDocs(collection(buyerDb, "listings")));
  });

  await runTest("Unauthenticated user cannot read listings", async () => {
    await assertFails(getDocs(collection(anonymousDb, "listings")));
  });

  await runTest("Farmer can create own listing", async () => {
    await assertSucceeds(setDoc(doc(farmerDb, "listings/farmer-new"), {
      id: "",
      ownerId: "farmer1",
      role: "farmer",
      status: "available",
      createdAt: 2000,
      crop: "Wheat"
    }));
  });

  await runTest("Buyer can create own requirement", async () => {
    await assertSucceeds(setDoc(doc(buyerDb, "listings/buyer-new"), {
      id: "",
      ownerId: "buyer1",
      role: "buyer",
      status: "available",
      createdAt: 3000,
      crop: "Potato"
    }));
  });

  await runTest("Farmer cannot create listing with buyer role", async () => {
    await assertFails(setDoc(doc(farmerDb, "listings/wrong-role"), {
      id: "",
      ownerId: "farmer1",
      role: "buyer",
      status: "available",
      createdAt: 4000
    }));
  });

  await runTest("Other user cannot edit farmer listing", async () => {
    await assertFails(updateDoc(doc(otherDb, "listings/existing1"), {
      status: "sold"
    }));
  });

  await runTest("Owner can edit listing when stored id is initially empty", async () => {
    const listingRef = doc(farmerDb, "listings/edit-flow-test");

    await assertSucceeds(setDoc(listingRef, {
      id: "",
      ownerId: "farmer1",
      role: "farmer",
      status: "available",
      createdAt: 5000,
      crop: "Rice"
    }));

    await assertSucceeds(setDoc(listingRef, {
      id: "edit-flow-test",
      ownerId: "farmer1",
      role: "farmer",
      status: "available",
      createdAt: 5000,
      crop: "Updated Rice"
    }));

    await assertFails(updateDoc(doc(otherDb, "listings/edit-flow-test"), {
      crop: "Unauthorized edit"
    }));
  });
  await runTest("Owner can update own listing status", async () => {
    await assertSucceeds(updateDoc(doc(farmerDb, "listings/existing1"), {
      status: "sold"
    }));
  });

  await runTest("Owner cannot change listing ownerId", async () => {
    await assertFails(updateDoc(doc(farmerDb, "listings/existing1"), {
      ownerId: "other1"
    }));
  });

  await runTest("Other user cannot delete farmer listing", async () => {
    await assertFails(deleteDoc(doc(otherDb, "listings/existing1")));
  });

  await runTest("Owner can delete own listing", async () => {
    await assertSucceeds(deleteDoc(doc(farmerDb, "listings/existing1")));
  });

  await runTest("User cannot update own profile", async () => {
    await assertFails(updateDoc(doc(farmerDb, "users/farmer1"), {
      role: "buyer"
    }));
  });

  await runTest("User cannot read another user's profile", async () => {
    await assertFails(getDoc(doc(farmerDb, "users/buyer1")));
  });

  await runTest("User can read own profile", async () => {
    await assertSucceeds(getDoc(doc(farmerDb, "users/farmer1")));
  });

  await runTest("User can create own profile with valid role", async () => {
    const newBuyerDb = testEnv.authenticatedContext("buyer-new").firestore();
    await assertSucceeds(setDoc(doc(newBuyerDb, "users/buyer-new"), {
      name: "New Buyer",
      role: "buyer"
    }));
  });

  await runTest("User cannot create profile with invalid role", async () => {
    const invalidUserDb = testEnv.authenticatedContext("invalid-user").firestore();
    await assertFails(setDoc(doc(invalidUserDb, "users/invalid-user"), {
      name: "Invalid User",
      role: "admin"
    }));
  });

} finally {
  await testEnv.cleanup();
}

console.log("\n===== TEST RUN COMPLETED =====");
