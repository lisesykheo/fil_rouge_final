package edu.polytech.filrouge_tp3;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;

public class MessagingService extends FirebaseMessagingService {
    private final String TAG = "frallo "+getClass().getSimpleName();
    public static final String CHANNEL_ID = "my_channel_id";
    public MessagingService() { } //vide !


}