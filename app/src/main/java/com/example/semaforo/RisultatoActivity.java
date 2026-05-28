package com.example.semaforo;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class RisultatoActivity extends AppCompatActivity {

    private static final String FILE_NAME = "cronologia_tentativi.txt";
    private static final String PREFS_RECORD = "RecordSemaforo";
    private static final String KEY_BEST = "best_time";
    
    private TextView tvLeaderboard;
    private TextView tvMigliorTempo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_risultato);

        TextView tvRisultato = findViewById(R.id.tvRisultato);
        tvMigliorTempo = findViewById(R.id.tvMigliorTempo);
        tvLeaderboard = findViewById(R.id.tvLeaderboard);
        Button btnRestart = findViewById(R.id.btnRestart);
        Button btnCancellaStoria = findViewById(R.id.btnCancellaStoria);

        // Recupero info utente e tempo attuale
        SharedPreferences userPrefs = getSharedPreferences("DatiUtente", Context.MODE_PRIVATE);
        String nomeUtente = userPrefs.getString("nome", "Giocatore");
        long tempoRound = getIntent().getLongExtra("RISULTATO_MS", 0);

        tvRisultato.setText(nomeUtente + "\n" + tempoRound + " ms");

        // 1. Salvataggio record assoluto (non si cancella mai con il tasto cancella storia)
        if (tempoRound > 0) {
            salvaSuFileLocale(nomeUtente, tempoRound);
            aggiornaRecordAssoluto(tempoRound);
        }

        // 2. Visualizzazione
        mostraRecordAssoluto();
        aggiornaListaCronologia();

        // Pulsante GIOCA ANCORA
        btnRestart.setOnClickListener(v -> {
            stopService(new Intent(this, TimerService.class));
            startActivity(new Intent(this, GiocoActivity.class));
            finish();
        });

        // Pulsante CANCELLA CRONOLOGIA (Cancella solo la lista, tiene il Record)
        btnCancellaStoria.setOnClickListener(v -> {
            deleteFile(FILE_NAME);
            aggiornaListaCronologia();
            Toast.makeText(this, "Cronologia eliminata. Il record è salvo!", Toast.LENGTH_SHORT).show();
        });
    }

    private void aggiornaRecordAssoluto(long nuovoTempo) {
        SharedPreferences prefs = getSharedPreferences(PREFS_RECORD, Context.MODE_PRIVATE);
        long attualeMigliore = prefs.getLong(KEY_BEST, Long.MAX_VALUE);
        if (nuovoTempo < attualeMigliore) {
            prefs.edit().putLong(KEY_BEST, nuovoTempo).apply();
        }
    }

    private void mostraRecordAssoluto() {
        SharedPreferences prefs = getSharedPreferences(PREFS_RECORD, Context.MODE_PRIVATE);
        long record = prefs.getLong(KEY_BEST, -1);
        if (record != -1) {
            tvMigliorTempo.setText("RECORD ASSOLUTO: " + record + " ms");
        } else {
            tvMigliorTempo.setText("RECORD ASSOLUTO: -- ms");
        }
    }

    private void salvaSuFileLocale(String nome, long score) {
        String riga = nome + " - " + score + "ms\n";
        try (FileOutputStream fos = openFileOutput(FILE_NAME, Context.MODE_APPEND)) {
            fos.write(riga.getBytes());
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void aggiornaListaCronologia() {
        StringBuilder sb = new StringBuilder("ULTIMI TENTATIVI:\n");
        try (FileInputStream fis = openFileInput(FILE_NAME);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            tvLeaderboard.setText(sb.toString());
        } catch (Exception e) {
            tvLeaderboard.setText("Nessun tentativo recente.");
        }
    }
}
