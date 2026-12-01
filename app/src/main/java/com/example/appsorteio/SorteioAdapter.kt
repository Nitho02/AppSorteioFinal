package com.example.appsorteio

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SorteioAdapter(
    private var lista: List<Sorteio>,
    private val onItemClick: (Sorteio) -> Unit,
    private val onEditClick: (Sorteio) -> Unit,
    private val onDeleteClick: (Sorteio) -> Unit
) : RecyclerView.Adapter<SorteioAdapter.SorteioViewHolder>() {

    class SorteioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtTitulo: TextView = itemView.findViewById(R.id.txtTitulo)
        val txtTipo: TextView = itemView.findViewById(R.id.txtTipo)
        val txtParametros: TextView = itemView.findViewById(R.id.txtParametros)
        val txtResultado: TextView = itemView.findViewById(R.id.txtResultado)
        val txtData: TextView = itemView.findViewById(R.id.txtData)
        val btnEditar: ImageView = itemView.findViewById(R.id.btnEditar)
        val btnExcluir: ImageView = itemView.findViewById(R.id.btnExcluir)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SorteioViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_sorteio, parent, false)
        return SorteioViewHolder(view)
    }

    override fun onBindViewHolder(holder: SorteioViewHolder, position: Int) {
        val sorteio = lista[position]

        holder.txtTitulo.text = sorteio.titulo
        holder.txtTipo.text = sorteio.tipo
        holder.txtParametros.text = sorteio.parametros
        holder.txtResultado.text = sorteio.resultado
        holder.txtData.text = sorteio.data

        holder.itemView.setOnClickListener {
            onItemClick(sorteio)
        }

        holder.btnEditar.setOnClickListener {
            onEditClick(sorteio)
        }

        holder.btnExcluir.setOnClickListener {
            onDeleteClick(sorteio)
        }
    }

    override fun getItemCount(): Int = lista.size

    fun updateData(novaLista: List<Sorteio>) {
        lista = novaLista
        notifyDataSetChanged()
    }
}
