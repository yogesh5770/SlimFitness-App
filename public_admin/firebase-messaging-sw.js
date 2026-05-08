importScripts('https://www.gstatic.com/firebasejs/9.0.0/firebase-app-compat.js');
importScripts('https://www.gstatic.com/firebasejs/9.0.0/firebase-messaging-compat.js');

firebase.initializeApp({
  apiKey: "AIzaSyBbIgFlHeJGgfBscd44CacBCfXYSKQ6jG4",
  authDomain: "slimfit-5d2f6.firebaseapp.com",
  databaseURL: "https://slimfit-5d2f6-default-rtdb.firebaseio.com",
  projectId: "slimfit-5d2f6",
  storageBucket: "slimfit-5d2f6.firebasestorage.app",
  messagingSenderId: "301096952142",
  appId: "1:301096952142:web:a97dd78eff641fd21efe1f"
});

const messaging = firebase.messaging();

messaging.onBackgroundMessage((payload) => {
  console.log('[firebase-messaging-sw.js] Received background message ', payload);
  const notificationTitle = payload.notification.title;
  const notificationOptions = {
    body: payload.notification.body,
    icon: '/icons/Icon-192.png'
  };

  self.registration.showNotification(notificationTitle, notificationOptions);
});
