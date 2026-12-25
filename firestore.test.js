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
const CHARLIE_UID = "charlie_789";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

const past = (ms = 5000) => new Date(Date.now() - ms);

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("profiles").where("publicProfile", "==", true).get());
  await assertFails(unauth.collection("posts").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("stories").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("reels").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("conversations").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("private").doc("settings").get());
});

test("Public profiles: owner creates, updates, others cannot hijack or read unfiltered", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = past(10000);

  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "تو يكس",
      username: "twox_dlack",
      bio: "مرحباً بكم في حسابي على Dlack",
      avatarInitial: "ت",
      publicProfile: true,
      onlineVisible: true,
      postsCount: 0,
      followersCount: 0,
      followingCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered query matches rule
  await assertSucceeds(alice.collection("profiles").where("publicProfile", "==", true).get());
  // Unfiltered query rejected
  await assertFails(alice.collection("profiles").get());

  // Owner edit succeeds
  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).update({
      displayName: "تو يكس الرسمي",
      bio: "مبدع محتوى عربي",
      updatedAt: past(1000),
    })
  );

  // Reject ghost field & future timestamp
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: past(500),
    })
  );
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      bio: "future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Bob cannot edit Alice's bio, can only increment followersCount by +1
  await assertFails(
    bob.collection("profiles").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: past(500),
    })
  );
  await assertSucceeds(
    bob.collection("profiles").doc(ALICE_UID).update({
      followersCount: 1,
      updatedAt: past(500),
    })
  );
  await assertFails(
    bob.collection("profiles").doc(ALICE_UID).update({
      followersCount: 10,
      updatedAt: past(500),
    })
  );
});

test("Private settings PII strictly isolated to owner", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = past(10000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").set({
      userId: ALICE_UID,
      email: "alice@example.com",
      darkModeLocked: true,
      readReceipts: true,
      showOnlineStatus: true,
      blockedUserIds: [],
      plusInterest: false,
      deviceLabel: "هذا الجهاز • Pixel",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").get()
  );
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("private").doc("settings").get()
  );
  // Dark mode must stay locked true
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").update({
      darkModeLocked: false,
      updatedAt: past(1000),
    })
  );
  // Toggle readReceipts, Dlack+ activation & stealthMode works
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").update({
      readReceipts: false,
      showOnlineStatus: false,
      dlackPlusActive: true,
      dlackPlusPlan: "yearly",
      stealthMode: true,
      updatedAt: past(1000),
    })
  );
  // Owner can set dlackPlus on public profile
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "تو يكس",
      username: "twox_dlack",
      avatarInitial: "ت",
      publicProfile: true,
      onlineVisible: true,
      postsCount: 0,
      followersCount: 0,
      followingCount: 0,
      createdAt: ts,
      updatedAt: ts,
    });
  });
  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).update({
      dlackPlus: true,
      updatedAt: past(500),
    })
  );
});

test("Posts, likes, comments and stories respect ownership and schema", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = past(10000);

  await assertSucceeds(
    alice.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "تو يكس",
      authorInitial: "ت",
      caption: "أول منشور على Dlack",
      accentPalette: 1,
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // @DocumentId `id` forbidden inside map
  await assertFails(
    alice.collection("posts").doc("post_bad").set({
      id: "post_bad",
      authorId: ALICE_UID,
      authorName: "تو يكس",
      authorInitial: "ت",
      caption: "bad",
      accentPalette: 1,
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(alice.collection("posts").where("visibility", "==", "public").get());
  await assertFails(alice.collection("posts").get());

  // Bob likes Alice's post and comments
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("likes").doc(BOB_UID).set({
      userId: BOB_UID,
      targetId: "post_1",
      createdAt: past(2000),
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: past(2000),
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      targetId: "post_1",
      authorId: BOB_UID,
      authorName: "خالد",
      authorInitial: "خ",
      text: "منشور رائع!",
      createdAt: past(1500),
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("comments").where("targetId", "==", "post_1").get()
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_1").update({
      commentsCount: 1,
      updatedAt: past(1500),
    })
  );

  // Bob cannot delete Alice's post
  await assertFails(bob.collection("posts").doc("post_1").delete());

  // Story creation and query
  await assertSucceeds(
    alice.collection("stories").doc("story_1").set({
      authorId: ALICE_UID,
      authorName: "تو يكس",
      authorInitial: "ت",
      caption: "صباح الخير",
      accentPalette: 2,
      visibility: "public",
      createdAt: past(1000),
    })
  );
  await assertSucceeds(bob.collection("stories").where("visibility", "==", "public").get());
});

test("Reels, conversations, messages and notifications enforce member/owner scoping", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = past(10000);

  await assertSucceeds(
    alice.collection("reels").doc("reel_1").set({
      authorId: ALICE_UID,
      authorName: "MOKILLER COMPANY",
      authorInitial: "M",
      caption: "أول ريلز على Dlack",
      soundLabel: "صوت أصلي • Dlack",
      accentPalette: 0,
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bob.collection("reels").where("visibility", "==", "public").get());

  // Direct conversation between Alice and Bob
  await assertSucceeds(
    alice.collection("conversations").doc("conv_1").set({
      creatorId: ALICE_UID,
      title: "خالد",
      groupChat: false,
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "تو يكس", [BOB_UID]: "خالد" },
      lastMessageText: "",
      lastMessageSenderId: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice and Bob can list/read their conversations; Charlie cannot
  await assertSucceeds(
    alice.collection("conversations").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(charlie.collection("conversations").doc("conv_1").get());

  // Message inside conversation
  await assertSucceeds(
    alice.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").set({
      conversationId: "conv_1",
      senderId: ALICE_UID,
      senderName: "تو يكس",
      text: "أهلاً خالد!",
      memberUids: [ALICE_UID, BOB_UID],
      readBy: [ALICE_UID],
      createdAt: past(3000),
    })
  );
  await assertSucceeds(
    bob.collection("conversations").doc("conv_1").collection("messages")
      .where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    charlie.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").get()
  );
  await assertFails(
    charlie.collection("conversations").doc("conv_1").collection("messages").get()
  );
  await assertFails(
    charlie.collection("conversations").doc("conv_1").collection("messages")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Notification delivery to Bob
  await assertSucceeds(
    alice.collection("users").doc(BOB_UID).collection("notifications").doc("n_1").set({
      recipientId: BOB_UID,
      actorId: ALICE_UID,
      actorName: "تو يكس",
      actorInitial: "ت",
      type: "message",
      title: "رسالة جديدة",
      body: "أهلاً خالد!",
      read: false,
      createdAt: past(1000),
    })
  );
  await assertSucceeds(bob.collection("users").doc(BOB_UID).collection("notifications").get());
  await assertFails(charlie.collection("users").doc(BOB_UID).collection("notifications").get());
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).collection("notifications").doc("n_1").update({ read: true })
  );
});

test("Marketplace listings enforce public visibility and seller-only edits/deletes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = past(5000);

  await assertFails(unauth.collection("marketplace").where("visibility", "==", "public").get());

  await assertSucceeds(
    alice.collection("marketplace").doc("item_1").set({
      sellerId: ALICE_UID,
      sellerName: "تو يكس",
      sellerUsername: "twox_dlack",
      sellerInitial: "ت",
      sellerDlackPlus: true,
      title: "عدسة تصوير 35mm",
      description: "بحالة ممتازة مع جميع الملحقات",
      price: 1500,
      currency: "ر.س",
      category: "إلكترونيات",
      condition: "مستعمل - ممتاز",
      location: "الرياض",
      accentPalette: 6,
      visibility: "public",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bob.collection("marketplace").where("visibility", "==", "public").get());
  await assertFails(bob.collection("marketplace").get());

  // Bob cannot edit or delete Alice's listing
  await assertFails(
    bob.collection("marketplace").doc("item_1").update({ price: 1, updatedAt: past(1000) })
  );
  await assertFails(bob.collection("marketplace").doc("item_1").delete());

  // Alice can edit price and delete her listing
  await assertSucceeds(
    alice.collection("marketplace").doc("item_1").update({ price: 1350, updatedAt: past(1000) })
  );
  await assertSucceeds(alice.collection("marketplace").doc("item_1").delete());
});

test("Theme mode, comment replies, call notifications, and /calls signaling rules", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = past(10000);

  // PrivateSettings themeMode allows 'light' and 'dark', rejects invalid values
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").set({
      userId: ALICE_UID,
      email: "alice@example.com",
      darkModeLocked: true,
      readReceipts: true,
      showOnlineStatus: true,
      blockedUserIds: [],
      plusInterest: false,
      themeMode: "dark",
      deviceLabel: "هذا الجهاز",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").update({
      themeMode: "light",
      updatedAt: past(2000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").update({
      themeMode: "neon",
      updatedAt: past(1000),
    })
  );

  // Threaded comment reply fields allowed on posts
  await assertSucceeds(
    alice.collection("posts").doc("post_r1").set({
      authorId: ALICE_UID,
      authorName: "تو يكس",
      authorInitial: "ت",
      caption: "منشور للردود",
      accentPalette: 0,
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_r1").collection("comments").doc("c_reply").set({
      targetId: "post_r1",
      authorId: BOB_UID,
      authorName: "خالد",
      authorInitial: "خ",
      text: "رد جميل!",
      parentCommentId: "c_parent",
      replyToAuthorName: "تو يكس",
      createdAt: past(1000),
    })
  );

  // Notification with type 'call' allowed
  await assertSucceeds(
    alice.collection("users").doc(BOB_UID).collection("notifications").doc("n_call").set({
      recipientId: BOB_UID,
      actorId: ALICE_UID,
      actorName: "تو يكس",
      actorInitial: "ت",
      type: "call",
      title: "مكالمة فيديو واردة",
      body: "تو يكس يتصل بك الآن",
      read: false,
      createdAt: past(1000),
    })
  );

  // Calls signaling: participant create/read/list/update allowed, spoofed callerId and non-participant denied
  await assertFails(
    bob.collection("calls").doc("call_spoof").set({
      callerId: ALICE_UID,
      callerName: "تو يكس",
      callerInitial: "ت",
      receiverId: CHARLIE_UID,
      receiverName: "سارة",
      receiverInitial: "س",
      participantUids: [ALICE_UID, CHARLIE_UID],
      callType: "video",
      status: "ringing",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("calls").doc("call_1").set({
      callerId: ALICE_UID,
      callerName: "تو يكس",
      callerInitial: "ت",
      receiverId: BOB_UID,
      receiverName: "خالد",
      receiverInitial: "خ",
      participantUids: [ALICE_UID, BOB_UID],
      callType: "video",
      status: "ringing",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(alice.collection("calls").where("participantUids", "array-contains", ALICE_UID).get());
  await assertSucceeds(bob.collection("calls").doc("call_1").get());
  await assertFails(charlie.collection("calls").doc("call_1").get());
  await assertFails(charlie.collection("calls").where("participantUids", "array-contains", ALICE_UID).get());

  await assertSucceeds(
    bob.collection("calls").doc("call_1").update({
      status: "active",
      updatedAt: past(1000),
    })
  );
  await assertFails(
    charlie.collection("calls").doc("call_1").update({
      status: "ended",
      updatedAt: past(500),
    })
  );
});

test("Language setting and /live_streams + live chat rules", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = past(10000);

  // Language setting allows 'ar'/'en' and rejects invalid language
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").set({
      userId: ALICE_UID,
      darkModeLocked: true,
      readReceipts: true,
      showOnlineStatus: true,
      blockedUserIds: [],
      plusInterest: false,
      themeMode: "dark",
      language: "ar",
      deviceLabel: "هذا الجهاز",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").update({
      language: "en",
      updatedAt: past(2000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").update({
      language: "fr",
      updatedAt: past(1000),
    })
  );

  // Unauthenticated cannot list live streams
  await assertFails(unauth.collection("live_streams").where("visibility", "==", "public").get());

  // Host starts live stream
  await assertSucceeds(
    alice.collection("live_streams").doc("live_1").set({
      hostId: ALICE_UID,
      hostName: "تو يكس",
      hostInitial: "ت",
      hostDlackPlus: true,
      title: "بث مباشر مع المتابعين",
      accentPalette: 2,
      status: "live",
      visibility: "public",
      viewersCount: 0,
      likesCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered query allowed, unfiltered rejected
  await assertSucceeds(bob.collection("live_streams").where("visibility", "==", "public").get());
  await assertFails(bob.collection("live_streams").get());

  // Viewer joins (+1 viewer) and sends heart (+1 like)
  await assertSucceeds(
    bob.collection("live_streams").doc("live_1").update({
      viewersCount: 1,
      updatedAt: past(3000),
    })
  );
  await assertSucceeds(
    bob.collection("live_streams").doc("live_1").update({
      likesCount: 1,
      updatedAt: past(2500),
    })
  );
  // Viewer cannot jump likes by +10 or end host's stream
  await assertFails(
    bob.collection("live_streams").doc("live_1").update({
      likesCount: 11,
      updatedAt: past(2000),
    })
  );
  await assertFails(
    bob.collection("live_streams").doc("live_1").update({
      status: "ended",
      updatedAt: past(2000),
    })
  );

  // Live chat message create/list works
  await assertSucceeds(
    bob.collection("live_streams").doc("live_1").collection("messages").doc("lm_1").set({
      streamId: "live_1",
      senderId: BOB_UID,
      senderName: "خالد",
      senderInitial: "خ",
      text: "منور البث!",
      createdAt: past(1500),
    })
  );
  await assertSucceeds(
    alice.collection("live_streams").doc("live_1").collection("messages")
      .where("streamId", "==", "live_1").get()
  );

  // Host can end stream
  await assertSucceeds(
    alice.collection("live_streams").doc("live_1").update({
      status: "ended",
      updatedAt: past(1000),
    })
  );
});

