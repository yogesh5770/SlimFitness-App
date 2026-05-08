const functions = require('firebase-functions/v2');
const admin = require('firebase-admin');

admin.initializeApp();

exports.sendchatnotification = functions.database.onValueCreated(
  '/group_chat/{messageId}',
  async (event) => {
    const data = event.data.val();
    if (!data) return;

    const senderId = data.senderId;
    const senderName = data.isAdmin ? 'COUNCIL ANNOUNCEMENT' : (data.senderName || 'Member');
    const text = data.text || 'New message';

    // Fetch all user tokens
    const tokensSnap = await admin.database().ref('/push_tokens').once('value');
    if (!tokensSnap.exists()) return;

    const tokensDict = tokensSnap.val();
    const targetTokens = [];

    // Extract tokens of everyone except the sender
    for (const [uid, token] of Object.entries(tokensDict)) {
      if (uid !== senderId && token) {
        targetTokens.push(token);
      }
    }

    if (targetTokens.length === 0) return;

    const payload = {
      notification: {
        title: senderName,
        body: text,
      },
      webpush: {
        fcmOptions: {
          link: 'https://slimfitnessmember.web.app'
        }
      },
      android: {
        notification: {
          clickAction: 'FLUTTER_NOTIFICATION_CLICK',
          tag: 'group_chat',
        }
      },
      tokens: targetTokens,
    };

    try {
      const response = await admin.messaging().sendEachForMulticast(payload);
      console.log(`Successfully sent ${response.successCount} messages; failed ${response.failureCount}`);
    } catch (error) {
      console.error('Error sending multicast:', error);
    }
  }
);

exports.sendworkoutnotification = functions.database.onValueCreated(
  '/assigned_workouts/{userId}/{workoutId}',
  async (event) => {
    const data = event.data.val();
    const userId = event.params.userId;
    if (!data) return;

    const workoutName = data.name || 'Personal Workout';
    const body = data.isTimed ? `Assigned: ${workoutName} (${data.minutes} mins)` : `Assigned: ${workoutName} (${data.sets}x${data.reps})`;

    // Fetch target user token
    const tokenSnap = await admin.database().ref(`/push_tokens/${userId}`).once('value');
    if (!tokenSnap.exists()) return;

    const token = tokenSnap.val();
    if (!token) return;

    const message = {
      notification: {
        title: '🏋️ ELITE WORKOUT ASSIGNED',
        body: body,
      },
      token: token,
    };

    try {
      await admin.messaging().send(message);
      console.log(`Workout notification sent to user ${userId}`);
    } catch (error) {
      console.error('Error sending workout notification:', error);
    }
  }
);
const { onSchedule } = require('firebase-functions/v2/scheduler');

exports.cleardailygroupchat = onSchedule('every 24 hours', async (event) => {
  try {
    await admin.database().ref('/group_chat').remove();
    console.log('Daily Group Chat cleanup successful at midnight');
  } catch (error) {
    console.error('Error during daily Group Chat cleanup:', error);
  }
});

