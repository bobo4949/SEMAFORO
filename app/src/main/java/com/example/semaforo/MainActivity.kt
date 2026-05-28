package com.example.semaforo

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var etNomeUtente: EditText
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Richiesta permesso notifiche per Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        etNomeUtente = findViewById(R.id.etNomeUtente)
        val btnAccedi: Button = findViewById(R.id.btnAccedi)

        sharedPreferences = getSharedPreferences("DatiUtente", Context.MODE_PRIVATE)

        val nomeSalvato = sharedPreferences.getString("nome", "") ?: ""
        if (nomeSalvato.isNotEmpty()) {
            vaiAlGioco(nomeSalvato)
        }

        btnAccedi.setOnClickListener {
            val nome = etNomeUtente.text.toString().trim()
            if (nome.isNotEmpty()) {
                sharedPreferences.edit().apply {
                    putString("nome", nome)
                    apply()
                }
                vaiAlGioco(nome)
            } else {
                Toast.makeText(this, "Inserisci un nome valido!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun vaiAlGioco(nome: String) {
        val intent = Intent(this, GiocoActivity::class.java)
        intent.putExtra("NOME_UTENTE", nome)
        startActivity(intent)
        finish()
    }
}
