package edu.polytech.filrouge_tp3;

import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.messaging.FirebaseMessaging;

/**
 * This application has two activities:
 *
 *     MainActivity, which contains a frame-by-frame animation.
 *     ControlActivity, which contains two fragments:
 *         MenuFragment (static fragment)
 *         Screen1Fragment (dynamic fragment)
 *
 * @author F. Rallo - march 2025
 */
public class MainActivity extends AppCompatActivity{
    private final String TAG = "frallo "+getClass().getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        com.google.firebase.FirebaseApp.initializeApp(this);
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.d(TAG, "Fetching FCM registration token failed", task.getException());
                return;
            }
            else {
// Get new FCM registration token
                Log.d( TAG, getString(R.string.msg_token_fmt, task.getResult()) );
            }
        });


        ImageView image = findViewById(R.id.imageView);
        image.setBackgroundResource(R.drawable.rotation_animation);
        AnimationDrawable animation = (AnimationDrawable)image.getBackground();
        animation.start();

        //default button
        findViewById(R.id.btnSignaler).setOnClickListener(clic -> {
            Intent intent = new Intent(getApplicationContext(), ControlActivity.class);
            intent.putExtra(getString(R.string.index), 2);
            startActivity(intent);
        });

        // Bouton "Consulter les incidents" -> dirige vers le Fragment 2 (index 1 dans le tableau de ControlActivity)
        findViewById(R.id.btnConsulter).setOnClickListener(clic -> {
            Intent intent = new Intent(getApplicationContext(), ControlActivity.class);
            intent.putExtra(getString(R.string.index), 1);
            startActivity(intent);
        });
    }


}