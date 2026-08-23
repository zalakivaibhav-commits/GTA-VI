import * as admin from "firebase-admin";
import * as functions from "firebase-functions";

admin.initializeApp();
const db = admin.firestore();

// ─── Helper: get today's date string ─────────────────────────────────────────
function todayString(): string {
  return new Date().toISOString().split("T")[0]; // "yyyy-MM-dd"
}

// ─── awardQuizCoins ──────────────────────────────────────────────────────────
// Called after quiz completion. Validates date hasn't been claimed, awards
// coins, and updates streak + lastQuizDate.
export const awardQuizCoins = functions.https.onCall(async (data, context) => {
  const uid = data.uid as string;
  const score = data.score as number;
  const date = data.date as string;

  if (!uid || score === undefined || !date) {
    throw new functions.https.HttpsError("invalid-argument", "Missing required fields");
  }

  const userRef = db.collection("users").doc(uid);

  return db.runTransaction(async (tx) => {
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) {
      throw new functions.https.HttpsError("not-found", "User not found");
    }
    const user = userSnap.data()!;

    // Idempotency: reject if already claimed today
    if (user.lastQuizDate === date) {
      return { success: false, message: "Quiz already completed today" };
    }

    const coinsPerCorrect = 10; // Mirror remote config default
    const coinsEarned = score * coinsPerCorrect;

    // Streak logic
    const yesterday = new Date();
    yesterday.setDate(yesterday.getDate() - 1);
    const yesterdayStr = yesterday.toISOString().split("T")[0];
    const currentStreak = user.dailyStreak || 0;
    const newStreak = user.lastQuizDate === yesterdayStr ? currentStreak + 1 : 1;

    tx.update(userRef, {
      coinBalance: admin.firestore.FieldValue.increment(coinsEarned),
      lastQuizDate: date,
      dailyStreak: newStreak,
    });

    // Record transaction
    const txRef = db.collection("transactions").doc();
    tx.set(txRef, {
      uid,
      type: "earn",
      source: "quiz",
      amount: coinsEarned,
      description: `Quiz completed: ${score}/10 correct`,
      timestamp: admin.firestore.FieldValue.serverTimestamp(),
    });

    return { success: true, coinsEarned, newStreak };
  });
});

// ─── awardAdCoins ─────────────────────────────────────────────────────────────
// Called after user watches a rewarded video ad. Enforces daily cap of 5.
export const awardAdCoins = functions.https.onCall(async (data, context) => {
  const uid = data.uid as string;
  if (!uid) {
    throw new functions.https.HttpsError("invalid-argument", "Missing uid");
  }

  const userRef = db.collection("users").doc(uid);
  const today = todayString();
  const AD_COINS_REWARD = 50;
  const MAX_ADS_PER_DAY = 5;

  return db.runTransaction(async (tx) => {
    const snap = await tx.get(userRef);
    if (!snap.exists) {
      throw new functions.https.HttpsError("not-found", "User not found");
    }
    const user = snap.data()!;

    const adDate = user.adWatchDate || "";
    const adCount = adDate === today ? (user.adWatchCountToday || 0) : 0;

    if (adCount >= MAX_ADS_PER_DAY) {
      return { success: false, message: "Daily ad limit reached. Come back tomorrow!" };
    }

    tx.update(userRef, {
      coinBalance: admin.firestore.FieldValue.increment(AD_COINS_REWARD),
      adWatchCountToday: adCount + 1,
      adWatchDate: today,
    });

    const txRef = db.collection("transactions").doc();
    tx.set(txRef, {
      uid,
      type: "earn",
      source: "ad",
      amount: AD_COINS_REWARD,
      description: `Watched rewarded ad (${adCount + 1}/${MAX_ADS_PER_DAY})`,
      timestamp: admin.firestore.FieldValue.serverTimestamp(),
    });

    return { success: true, coinsEarned: AD_COINS_REWARD, adsRemaining: MAX_ADS_PER_DAY - adCount - 1 };
  });
});

// ─── claimTelegramReward ───────────────────────────────────────────────────────
// One-time reward for joining the Telegram channel. Uses telegramClaimed flag.
// For real verification, integrate Telegram Bot API: getChatMember(chat_id, user_id)
export const claimTelegramReward = functions.https.onCall(async (data, context) => {
  const uid = data.uid as string;
  if (!uid) {
    throw new functions.https.HttpsError("invalid-argument", "Missing uid");
  }

  const TELEGRAM_REWARD = 1000;
  const userRef = db.collection("users").doc(uid);

  return db.runTransaction(async (tx) => {
    const snap = await tx.get(userRef);
    if (!snap.exists) {
      throw new functions.https.HttpsError("not-found", "User not found");
    }
    const user = snap.data()!;

    if (user.telegramClaimed) {
      return { success: false, message: "Telegram reward already claimed" };
    }

    // --- Optional: Add Telegram Bot API membership check here ---
    // const botToken = functions.config().telegram.bot_token;
    // const channelId = functions.config().telegram.channel_id;
    // const telegramUid = data.telegramUid;  // pass from client
    // const resp = await fetch(`https://api.telegram.org/bot${botToken}/getChatMember?chat_id=${channelId}&user_id=${telegramUid}`);
    // const body = await resp.json();
    // if (!["member","administrator","creator"].includes(body.result?.status)) {
    //   return { success: false, message: "Please join the channel first" };
    // }
    // --- End optional block ---

    tx.update(userRef, {
      coinBalance: admin.firestore.FieldValue.increment(TELEGRAM_REWARD),
      telegramClaimed: true,
    });

    const txRef = db.collection("transactions").doc();
    tx.set(txRef, {
      uid,
      type: "earn",
      source: "telegram",
      amount: TELEGRAM_REWARD,
      description: "Telegram community join reward",
      timestamp: admin.firestore.FieldValue.serverTimestamp(),
    });

    return { success: true, coinsEarned: TELEGRAM_REWARD };
  });
});

// ─── enterLuckyDraw ────────────────────────────────────────────────────────────
// Deducts entry fee coins and increments luckyDrawEntries[drawId] atomically.
export const enterLuckyDraw = functions.https.onCall(async (data, context) => {
  const uid = data.uid as string;
  const drawId = data.drawId as string;
  if (!uid || !drawId) {
    throw new functions.https.HttpsError("invalid-argument", "Missing uid or drawId");
  }

  const userRef = db.collection("users").doc(uid);
  const drawRef = db.collection("lucky_draws").doc(drawId);

  return db.runTransaction(async (tx) => {
    const [userSnap, drawSnap] = await Promise.all([tx.get(userRef), tx.get(drawRef)]);

    if (!userSnap.exists) throw new functions.https.HttpsError("not-found", "User not found");
    if (!drawSnap.exists) throw new functions.https.HttpsError("not-found", "Draw not found");

    const user = userSnap.data()!;
    const draw = drawSnap.data()!;

    if (!draw.isActive) {
      return { success: false, message: "This draw is no longer active" };
    }

    const entryFee = draw.entryFeeCoins as number;
    if (user.coinBalance < entryFee) {
      return { success: false, message: "Not enough coins" };
    }

    const currentEntries = (user.luckyDrawEntries || {})[drawId] || 0;

    tx.update(userRef, {
      coinBalance: admin.firestore.FieldValue.increment(-entryFee),
      [`luckyDrawEntries.${drawId}`]: currentEntries + 1,
    });

    const txRef = db.collection("transactions").doc();
    tx.set(txRef, {
      uid,
      type: "spend",
      source: "draw_entry",
      amount: entryFee,
      description: `Lucky Draw entry: ${draw.title}`,
      timestamp: admin.firestore.FieldValue.serverTimestamp(),
    });

    return { success: true, newEntryCount: currentEntries + 1 };
  });
});

// ─── unlockPro ────────────────────────────────────────────────────────────────
// Called after Google Play Billing purchase. Validates purchaseToken (optional
// — add Play Developer API verification for production) and sets isPro = true.
export const unlockPro = functions.https.onCall(async (data, context) => {
  const uid = data.uid as string;
  const purchaseToken = data.purchaseToken as string;

  if (!uid || !purchaseToken) {
    throw new functions.https.HttpsError("invalid-argument", "Missing uid or purchaseToken");
  }

  // --- Production: Verify token with Google Play Developer API ---
  // const { google } = require("googleapis");
  // const auth = new google.auth.GoogleAuth({ scopes: ["https://www.googleapis.com/auth/androidpublisher"] });
  // const client = await auth.getClient();
  // const publisher = google.androidpublisher({ version: "v3", auth: client });
  // const result = await publisher.purchases.products.get({
  //   packageName: "com.leonidacompanion",
  //   productId: "pro_unlock",
  //   token: purchaseToken
  // });
  // if (result.data.purchaseState !== 0) throw new Error("Invalid purchase");
  // --- End production block ---

  await db.collection("users").doc(uid).update({
    isPro: true,
    proPurchaseDate: admin.firestore.FieldValue.serverTimestamp(),
  });

  const txRef = db.collection("transactions").doc();
  await txRef.set({
    uid,
    type: "earn",
    source: "purchase",
    amount: 0,
    description: "Pro unlock — one-time purchase",
    timestamp: admin.firestore.FieldValue.serverTimestamp(),
  });

  return { success: true };
});

// ─── deleteUserData ────────────────────────────────────────────────────────────
// Called before deleting Firebase Auth account. Removes Firestore user document
// and subcollections (notifications). Transactions are retained for audit.
export const deleteUserData = functions.https.onCall(async (data, context) => {
  const uid = data.uid as string;
  if (!uid) {
    throw new functions.https.HttpsError("invalid-argument", "Missing uid");
  }

  // Delete notifications subcollection
  const notifsSnap = await db.collection("users").doc(uid).collection("notifications").get();
  const batch = db.batch();
  notifsSnap.docs.forEach((doc) => batch.delete(doc.ref));
  await batch.commit();

  // Delete user document
  await db.collection("users").doc(uid).delete();

  return { success: true };
});
