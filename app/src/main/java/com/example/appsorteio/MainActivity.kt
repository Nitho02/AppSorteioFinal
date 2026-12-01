package com.example.appsorteio

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnNumeros).setOnClickListener {
            startActivity(Intent(this, NumerosActivity::class.java))
        }

        findViewById<Button>(R.id.btnNomes).setOnClickListener {
            startActivity(Intent(this, NomesActivity::class.java))
        }

        findViewById<Button>(R.id.btnEquipes).setOnClickListener {
            android.widget.Toast.makeText(this, "Em breve!", android.widget.Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnHistorico).setOnClickListener {
            startActivity(Intent(this, HistoricoActivity::class.java))
        }
    }
}
