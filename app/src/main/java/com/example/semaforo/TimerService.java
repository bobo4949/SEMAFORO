package com.example.semaforo;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import androidx.core.app.NotificationCompat;

public class TimerService extends Service {

    private static final String CHANNEL_ID = "TimerChannel";
    private long startTime = 0;
    private Handler handler;
    private Runnable runnable;
    private boolean inEsecuzione = false;

    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler(Looper.getMainLooper());
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "START".equals(intent.getAction()) && !inEsecuzione) {
            // Usiamo elapsedRealtime per una precisione assoluta indipendente da cambiamenti di orario del sistema
            startTime = SystemClock.elapsedRealtime();
            inEsecuzione = true;

            // Invia la notifica nel momento esatto in cui parte il tempo (verde)
            inviaNotifica("Gioco Iniziato!", "Corri a fermare il cronometro!");

            runnable = new Runnable() {
                @Override
                public void run() {
                    if (inEsecuzione) {
                        long elapsedMs = SystemClock.elapsedRealtime() - startTime;
                        Intent broadcastIntent = new Intent("MESSAGGIO_TIMER");
                        broadcastIntent.setPackage(getPackageName()); 
                        broadcastIntent.putExtra("tempo_ms", elapsedMs);
                        sendBroadcast(broadcastIntent);
                        
                        // Aggiornamento frequente per precisione millimetrica
                        handler.postDelayed(this, 10);
                    }
                }
            };
            handler.post(runnable);

        } else if (intent != null && "STOP".equals(intent.getAction())) {
            fermaTutto();
        }
        return START_NOT_STICKY;
    }

    private void fermaTutto() {
        inEsecuzione = false;
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
        stopSelf();
    }

    private void inviaNotifica(String titolo, String testo) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null) return;

        Intent notifIntent = new Intent(this, GiocoActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notifIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(titolo)
                .setContentText(testo)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        manager.notify(1, builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Timer Game", NotificationManager.IMPORTANCE_HIGH);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        fermaTutto();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
