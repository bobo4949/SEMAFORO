package com.example.semaforo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class GiocoActivity extends AppCompatActivity {

    private TextView tvStatoSemaforo;
    private Button btnAzione;
    private View[] lights = new View[5];
    private long startTime = 0;
    private long tempoReazione = 0;
    private boolean isTimerRunning = false;
    private boolean isWaitingForGreen = false;
    private final Handler gameHandler = new Handler(Looper.getMainLooper());
    private Runnable greenRunnable;

    private final BroadcastReceiver timerReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // Mostriamo il tempo solo se siamo effettivamente in fase di gioco (VERDE)
            if (isTimerRunning && intent != null && intent.hasExtra("tempo_ms")) {
                long tempoLive = intent.getLongExtra("tempo_ms", 0);
                tvStatoSemaforo.setText(tempoLive + " ms");
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gioco);

        tvStatoSemaforo = findViewById(R.id.tvStatoSemaforo);
        btnAzione = findViewById(R.id.btnAzione);
        
        lights[0] = findViewById(R.id.light1);
        lights[1] = findViewById(R.id.light2);
        lights[2] = findViewById(R.id.light3);
        lights[3] = findViewById(R.id.light4);
        lights[4] = findViewById(R.id.light5);

        btnAzione.setOnClickListener(v -> {
            if (!isWaitingForGreen && !isTimerRunning) {
                preparaPartenza();
            } else if (isWaitingForGreen) {
                falsaPartenza();
            } else if (isTimerRunning) {
                fermaCronometro();
            }
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            stopService(new Intent(this, TimerService.class));
            getSharedPreferences("DatiUtente", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private void preparaPartenza() {
        resetSemafori();
        tempoReazione = 0;
        isTimerRunning = false; // Ferma ogni aggiornamento visivo del tempo
        isWaitingForGreen = true;
        
        btnAzione.setText("STOP!");
        tvStatoSemaforo.setText("ATTENDI..."); // Mostra solo ATTENDI durante il rosso
        
        for (View light : lights) {
            light.setBackgroundColor(Color.RED);
        }

        int delay = new Random().nextInt(3000) + 2000;
        
        greenRunnable = () -> {
            isWaitingForGreen = false;
            isTimerRunning = true;
            startTime = System.currentTimeMillis();
            
            for (View light : lights) {
                light.setBackgroundColor(Color.GREEN);
            }
            tvStatoSemaforo.setText("VIA!");
            
            // Il servizio viene avviato e manda la notifica di inizio
            Intent intent = new Intent(this, TimerService.class);
            intent.setAction("START");
            startService(intent);
        };
        
        gameHandler.postDelayed(greenRunnable, delay);
    }

    private void falsaPartenza() {
        gameHandler.removeCallbacks(greenRunnable);
        isWaitingForGreen = false;
        isTimerRunning = false;
        resetSemafori();
        tvStatoSemaforo.setText("FALSA PARTENZA!");
        btnAzione.setText("RIPROVA");
    }

    private void fermaCronometro() {
        tempoReazione = System.currentTimeMillis() - startTime;
        isTimerRunning = false;
        isWaitingForGreen = false;
        
        stopService(new Intent(this, TimerService.class));

        Intent resIntent = new Intent(this, RisultatoActivity.class);
        resIntent.putExtra("RISULTATO_MS", tempoReazione);
        startActivity(resIntent);
        finish();
    }

    private void resetSemafori() {
        for (View light : lights) {
            light.setBackgroundColor(Color.parseColor("#444444"));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter("MESSAGGIO_TIMER");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(timerReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(timerReceiver, filter);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        try { unregisterReceiver(timerReceiver); } catch (Exception e) {}
        gameHandler.removeCallbacks(greenRunnable);
    }
}
