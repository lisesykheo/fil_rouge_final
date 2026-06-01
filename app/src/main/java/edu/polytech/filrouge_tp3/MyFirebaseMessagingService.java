package edu.polytech.filrouge_tp3;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class MyFirebaseMessagingService extends FirebaseMessagingService{
    private static final String TAG = "FCM_Service";
    private static final String CHANNEL_ID = "mon_canal_notifications";
    private static final String CHANNEL_NAME = "Notifications Importantes";

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "Nouveau Token généré automatiquement par le Service : " + token);
    }
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "Message reçu de : " + remoteMessage.getFrom());
        String titre = null;
        String corps = null;
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Payload Notification détecté");
            if (remoteMessage.getNotification().getTitle() != null) { titre = remoteMessage.getNotification().getTitle(); }
            if (remoteMessage.getNotification().getBody() != null) { corps = remoteMessage.getNotification().getBody();
            }
        }
        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Payload Data détecté : " + remoteMessage.getData());
            Map<String, String> data = remoteMessage.getData();
            if (data.containsKey("titre")) titre = data.get("titre");
            if (data.containsKey("corps")) corps = data.get("corps");
        }
// On envoie enfin la notification
        sendNotification(titre, corps);
    }

    private void sendNotification(String title, String messageBody) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
// Un PendingIntent est obligatoire pour définir l'action au clic sur la notification
        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ?
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE : PendingIntent.FLAG_ONE_SHOT;
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, flags);
        createNotificationChannel(); // Assurer la création du canal pour Android 8.0+
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.earth1) // icône
                .setContentTitle(title)
                .setContentText(messageBody)
                .setAutoCancel(true) // La notification disparaît quand on clique dessus
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {// évite que les nouvelles notifications écrasent les anciennes
            int notificationId = (int) System.currentTimeMillis();
            notificationManager.notify(notificationId, notificationBuilder.build());
        }
    }
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "My Channel";
            String description = "Canal pour les notifications de l'application";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}
