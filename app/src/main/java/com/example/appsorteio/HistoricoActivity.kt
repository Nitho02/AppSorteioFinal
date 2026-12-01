package com.example.appsorteio

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoricoActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: SorteioAdapter
    private lateinit var rvHistorico: RecyclerView
    private lateinit var txtEmptyState: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico)

        dbHelper = DatabaseHelper(this@HistoricoActivity)

        val btnBack = findViewById<TextView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        txtEmptyState = findViewById(R.id.txtEmptyState)
        rvHistorico = findViewById(R.id.rvHistorico)

        rvHistorico.layoutManager = LinearLayoutManager(this@HistoricoActivity)

        adapter = SorteioAdapter(
            lista = emptyList(),
            onItemClick = { sorteio -> mostrarDetalhes(sorteio) },
            onEditClick = { sorteio -> editarSorteio(sorteio) },
            onDeleteClick = { sorteio -> confirmarExclusao(sorteio) }
        )
        rvHistorico.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        carregarHistorico()
    }

    private fun carregarHistorico() {
        val lista = dbHelper.getAllSorteios()
        if (lista.isEmpty()) {
            txtEmptyState.visibility = View.VISIBLE
            rvHistorico.visibility = View.GONE
        } else {
            txtEmptyState.visibility = View.GONE
            rvHistorico.visibility = View.VISIBLE
            adapter.updateData(lista)
        }
    }

    private fun mostrarDetalhes(sorteio: Sorteio) {
        val mensagem = """
            Tipo: ${sorteio.tipo}
            Data: ${sorteio.data}
            
            Parâmetros:
            ${sorteio.parametros}
            
            Resultado:
            ${sorteio.resultado}
        """.trimIndent()

        AlertDialog.Builder(this@HistoricoActivity)
            .setTitle(sorteio.titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun editarSorteio(sorteio: Sorteio) {
        val layout = LinearLayout(this@HistoricoActivity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }

        val edtTitulo = EditText(this@HistoricoActivity).apply {
            hint = "Título do sorteio"
            setText(sorteio.titulo)
        }

        val edtParametros = EditText(this@HistoricoActivity).apply {
            hint = "Descrição / Parâmetros"
            setText(sorteio.parametros)
        }

        layout.addView(edtTitulo)
        layout.addView(edtParametros)

        AlertDialog.Builder(this@HistoricoActivity)
            .setTitle("Editar Sorteio")
            .setMessage("Altere as informações do sorteio:")
            .setView(layout)
            .setPositiveButton("Salvar") { _, _ ->
                val novoTitulo = edtTitulo.text.toString().trim()
                val novosParametros = edtParametros.text.toString().trim()

                if (novoTitulo.isEmpty()) {
                    Toast.makeText(this@HistoricoActivity, "O título não pode ser vazio", Toast.LENGTH_SHORT).show()
                } else {
                    sorteio.titulo = novoTitulo
                    sorteio.parametros = novosParametros
                    val linhasAfetadas = dbHelper.updateSorteio(sorteio)
                    if (linhasAfetadas > 0) {
                        Toast.makeText(this@HistoricoActivity, "Sorteio atualizado com sucesso!", Toast.LENGTH_SHORT).show()
                        carregarHistorico()
                    } else {
                        Toast.makeText(this@HistoricoActivity, "Erro ao atualizar sorteio", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarExclusao(sorteio: Sorteio) {
        AlertDialog.Builder(this@HistoricoActivity)
            .setTitle("Excluir Sorteio")
            .setMessage("Deseja realmente excluir este sorteio?")
            .setPositiveButton("Excluir") { _, _ ->
                val linhasDeletadas = dbHelper.deleteSorteio(sorteio.id)
                if (linhasDeletadas > 0) {
                    Toast.makeText(this@HistoricoActivity, "Sorteio excluído com sucesso!", Toast.LENGTH_SHORT).show()
                    carregarHistorico()
                } else {
                    Toast.makeText(this@HistoricoActivity, "Erro ao excluir sorteio", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
