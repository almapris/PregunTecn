package com.example.preguntecn.ui.questions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.preguntecn.R
import com.example.preguntecn.data.Pregunta

class QuestionsAdapter(
    private val onEdit: (Pregunta) -> Unit,
    private val onDelete: (Pregunta) -> Unit
) : ListAdapter<Pregunta, QuestionsAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Pregunta>() {
            override fun areItemsTheSame(oldItem: Pregunta, newItem: Pregunta): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Pregunta, newItem: Pregunta): Boolean = oldItem == newItem
        }
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val txtPregunta: TextView = view.findViewById(R.id.txtPregunta)
        val btnEditar: Button = view.findViewById(R.id.btnEditar)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_question, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.txtPregunta.text = item.pregunta
        holder.btnEditar.setOnClickListener { onEdit(item) }
        holder.btnEliminar.setOnClickListener { onDelete(item) }
    }
}