package com.example.appsorteio

import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class NomesActivity : AppCompatActivity() {

    private val listaNomes = mutableListOf<String>()
    private lateinit var dbHelper: DatabaseHelper
    private var ultimoSorteado: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nomes)

        dbHelper = DatabaseHelper(this@NomesActivity)

        val edtNovoNome = findViewById<EditText>(R.id.edtNovoNome)
        val txtResultado = findViewById<TextView>(R.id.txtResultado)

        val btnAdicionar = findViewById<Button>(R.id.btnAdicionar)
        val btnSortear = findViewById<Button>(R.id.btnSortear)
        val btnSalvar = findViewById<Button>(R.id.btnSalvar)
        val btnBack = findViewById<TextView>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnAdicionar.setOnClickListener {
            val nome = edtNovoNome.text.toString().trim()
            if (nome.isNotEmpty()) {
                listaNomes.add(nome)
                edtNovoNome.setText("")
                Toast.makeText(this, "$nome adicionado", Toast.LENGTH_SHORT).show()
                
                // Opcional: mostrar quantos nomes já existem
                txtResultado.text = "Nomes na lista: ${listaNomes.size}"
            } else {
                Toast.makeText(this, "Digite um nome", Toast.LENGTH_SHORT).show()
            }
        }

        btnSortear.setOnClickListener {
            if (listaNomes.isEmpty()) {
                Toast.makeText(this, "Adicione nomes primeiro", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Sorteia apenas 1 nome da lista aleatoriamente
            val sorteado = listaNomes.random()
            ultimoSorteado = sorteado
            txtResultado.text = sorteado
        }

        btnSalvar.setOnClickListener {
            val resText = txtResultado.text.toString().trim()
            val sorteadoValido = ultimoSorteado

            if (sorteadoValido == null || resText.isEmpty() || resText.startsWith("Nomes na lista:")) {
                Toast.makeText(this, "Realize um sorteio primeiro", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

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

                        val parametrosStr = "Participantes: ${listaNomes.joinToString(", ")}"

                        val sorteio = Sorteio(
                            titulo = titulo,
                            tipo = "NOMES",
                            parametros = parametrosStr,
                            resultado = sorteadoValido,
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
