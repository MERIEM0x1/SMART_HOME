package com.example.smarthome;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AlarmeFragment extends Fragment {

    private final String authToken = "sFqoywwOc7ijddo5kIYqabpX70juabZQ";
    private final String blynkUrl = "https://blynk.cloud/external/api/get?token=" + authToken + "&V0";
    private final String phoneNumber = "0550426807";

    private TextView statusText, logText;
    private Button testAlarmBtn;

    private Handler handler = new Handler();
    private boolean wasAlarmOn = false;
    private MediaPlayer mediaPlayer;

    private Context context;

    private final Runnable verificationAlarme = new Runnable() {
        @Override
        public void run() {
            StringRequest request = new StringRequest(Request.Method.GET, blynkUrl,
                    response -> {
                        if (response.equals("1") && !wasAlarmOn) {
                            statusText.setText("🚨 Le bouton d'alarme a été appuyé sur Blynk");
                            envoyerSMS("⚠️ L'alarme a été activée depuis Blynk !");
                            afficherNotificationIncendie();
                            jouerSonAlarme();
                            ajouterAuJournal("🚨 Alarme déclenchée depuis Blynk");
                            wasAlarmOn = true;
                        } else if (!response.equals("1")) {
                            statusText.setText("✅ État de l'alarme : Aucun incendie");
                            wasAlarmOn = false;
                            arrêterSonAlarme();
                        }
                    },
                    error -> Toast.makeText(context, "⚠️ Échec de connexion à Blynk", Toast.LENGTH_SHORT).show());

            Volley.newRequestQueue(context).add(request);
            handler.postDelayed(this, 5000);
        }
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_alarme, container, false);
        context = requireContext();

        statusText = view.findViewById(R.id.statusText);
        logText = view.findViewById(R.id.logText);
        testAlarmBtn = view.findViewById(R.id.testAlarmBtn);

        vérifierPermissionSMS();
        handler.postDelayed(verificationAlarme, 3000);

        testAlarmBtn.setOnClickListener(v -> declencherAlarmeManuellement());

        mediaPlayer = MediaPlayer.create(context, R.raw.alarme);

        return view;
    }

    private void vérifierPermissionSMS() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.SEND_SMS}, 1);
        }
    }

    private void envoyerSMS(String message) {
        try {
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage(phoneNumber, null, message, null, null);
            Toast.makeText(context, "📩 SMS envoyé", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(context, "❌ Échec de l'envoi du SMS", Toast.LENGTH_SHORT).show();
        }
    }

    private void afficherNotificationIncendie() {
        String channelId = "fire_alarm_channel";
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (manager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Alarme Incendie", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setContentTitle("🚨 Alarme Incendie")
                .setContentText("⚠️ L'alarme a été activée depuis Blynk !")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        manager.notify(1, builder.build());
    }

    private void jouerSonAlarme() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
    }

    private void arrêterSonAlarme() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            mediaPlayer.seekTo(0);
        }
    }

    private void ajouterAuJournal(String message) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String newLog = "🕒 " + time + " - " + message + "\n";
        logText.append(newLog);
    }

    private void declencherAlarmeManuellement() {
        statusText.setText("🚨 Test d'alarme manuel");
        envoyerSMS("⚠️ Test manuel d'alarme incendie");
        afficherNotificationIncendie();
        jouerSonAlarme();
        ajouterAuJournal("🧪 Test manuel d'alarme");
    }

    @Override
    public void onDestroyView() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        handler.removeCallbacks(verificationAlarme);
        super.onDestroyView();
    }
}
