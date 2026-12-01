package com.example.appsorteio

import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

class NumerosActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_numeros)

        dbHelper = DatabaseHelper(this@NumerosActivity)

        val inicio = findViewById<EditText>(R.id.edtInicio)
        val fim = findViewById<EditText>(R.id.edtFim)
        val quantidade = findViewById<EditText>(R.id.edtQuantidade)

        val resultado = findViewById<TextView>(R.id.txtResultado)
        val cbCrescente = findViewById<CheckBox>(R.id.cbCrescente)

        val btnSortear = findViewById<Button>(R.id.btnSortear)
        val btnSalvar = findViewById<Button>(R.id.btnSalvar)
        val btnNovamente = findViewById<Button>(R.id.btnNovamente)
        val btnBack = findViewById<TextView>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        fun realizarSorteio() {

            val ini = inicio.text.toString().toIntOrNull()
            val end = fim.text.toString().toIntOrNull()
            val qtd = quantidade.text.toString().toIntOrNull()

            if (ini == null || end == null || qtd == null) {
                Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            if (ini >= end) {
                Toast.makeText(
                    this,
                    "Número inicial deve ser menor",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val intervalo = end - ini + 1

            if (qtd > intervalo) {
                Toast.makeText(
                    this,
                    "Quantidade maior que o intervalo",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val numeros = mutableSetOf<Int>()

            while (numeros.size < qtd) {
                numeros.add(Random.nextInt(ini, end + 1))
            }

            val listaFinal = if (cbCrescente.isChecked) {
                numeros.toList().sorted()
            } else {
                numeros.toList().shuffled()
            }

            resultado.text = listaFinal.joinToString(", ")
        }

        btnSortear.setOnClickListener {
            realizarSorteio()
        }

        btnNovamente.setOnClickListener {
            realizarSorteio()
        }

        btnSalvar.setOnClickListener {
            val resText = resultado.text.toString().trim()
            if (resText.isEmpty()) {
                Toast.makeText(this, "Realize um sorteio primeiro", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val ini = inicio.text.toString()
            val end = fim.text.toString()
            val qtd = quantidade.text.toString()
            val ordem = if (cbCrescente.isChecked) "Sim" else "Não"
            val parametrosStr = "Início: $ini, Fim: $end, Qtd: $qtd, Ordem crescente: $ordem"

            val inputTitulo = EditText(this).apply {
                hint = "Título do sorteio"
                setPadding(40, 30, 40, 30)
            }

            AlertDialog.Builder(this)
                .setTitle("Salvar Sorteio")
                .setMessage("Informe um título para identificar este sorteio:")
                .setView(inputTitulo)
                .setPositiveButton("Salvar") { _, _ ->
                    val titulo = inputTitulo.text.toString().trim()
                    if (titulo.isEmpty()) {
                        Toast.makeText(this, "O título é obrigatório", Toast.LENGTH_SHORT).show()
                    } else {
                        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                        val dataAtual = dateFormat.format(Date())

                        val sorteio = Sorteio(
                            titulo = titulo,
                            tipo = "NÚMEROS",
                            parametros = parametrosStr,
                            resultado = resText,
                            data = dataAtual
                        )

                        val result = dbHelper.insertSorteio(sorteio)
                        if (result != -1L) {
                            Toast.makeText(this, "Sorteio salvo com sucesso!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Erro ao salvar sorteio", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }
}
