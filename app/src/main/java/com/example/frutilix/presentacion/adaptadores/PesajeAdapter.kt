package com.example.frutilix.presentacion.adaptadores

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.frutilix.R
import com.example.frutilix.databinding.ItemPesajeBinding
import com.example.frutilix.dominio.modelos.Pesaje
import java.text.SimpleDateFormat
import java.util.Locale

class PesajeAdapter(private var lista: List<Pair<Pesaje, Boolean>>) :
    RecyclerView.Adapter<PesajeAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPesajeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPesajeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (pesaje, esPendiente) = lista[position]
        val context = holder.itemView.context

        with(holder.binding) {
            txtPesoPesaje.text = String.Companion.format(Locale.US, "%.2f", pesaje.pesoRegistrado)

            val fechaDate = pesaje.fecha.toDate()
            val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
            txtFechaPesaje.text = sdf.format(fechaDate)

            // LÓGICA DE SINCRONIZACIÓN (PENDIENTE VS NUBE)
            if (esPendiente) {
                txtNombreFrutaPesaje.text = pesaje.nombreFruta + "(pendiente)"
                root.alpha = 0.6f
                txtPesoPesaje.setTextColor(ContextCompat.getColor(context, R.color.aviso))
                franjaColor.setBackgroundColor(ContextCompat.getColor(context, R.color.aviso))
                iconoFrutaPesaje.setColorFilter(ContextCompat.getColor(context, R.color.aviso))
            } else {
                txtNombreFrutaPesaje.text = pesaje.nombreFruta
                root.alpha = 1.0f
                txtPesoPesaje.setTextColor(ContextCompat.getColor(context, R.color.primario))
                franjaColor.setBackgroundColor(ContextCompat.getColor(context, R.color.primario))
                iconoFrutaPesaje.setColorFilter(ContextCompat.getColor(context, R.color.primario))
            }
        }
    }



    override fun getItemCount(): Int = lista.size

    fun actualizarLista(nuevaLista: List<Pair<Pesaje, Boolean>>) {
        val oldList = this.lista
        val diffResult = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = oldList.size
            override fun getNewListSize() = nuevaLista.size

            override fun areItemsTheSame(oldPos: Int, newPos: Int): Boolean {
                // Se comparan por ID único de Firebase
                return oldList[oldPos].first.id == nuevaLista[newPos].first.id
            }

            override fun areContentsTheSame(oldPos: Int, newPos: Int): Boolean {
                // Se compara si el contenido o el estado de sincronización cambió
                return oldList[oldPos] == nuevaLista[newPos]
            }
        })

        this.lista = nuevaLista
        diffResult.dispatchUpdatesTo(this)
    }
}