package com.example.prediksisampah

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class DataAdapter(
    private val onKlik: (Data) -> Unit
) : RecyclerView.Adapter<DataAdapter.VH>() {

    private val data = mutableListOf<Data>()

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvTanggal: TextView = v.findViewById(R.id.tvTanggal)
        val tvStatusChip: TextView = v.findViewById(R.id.tvStatusChip)
        val tvJenisSampah: TextView = v.findViewById(R.id.tvJenisSampah)
        val tvTempat: TextView = v.findViewById(R.id.tvTempat)
        val tvJumlah: TextView = v.findViewById(R.id.tvJumlah)
        val tvPrediksi: TextView = v.findViewById(R.id.tvPrediksi)
        val btnDetail: Button = v.findViewById(R.id.btnDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_data, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val item = data[position]

        h.tvTanggal.text = item.hariTanggal ?: "Data #${item.id}"
        h.tvJenisSampah.text = item.getJenisSampahLabel()
        h.tvTempat.text = item.getTempatLabel()
        h.tvJumlah.text = String.format(Locale.getDefault(), "%.2f ton", item.jumlahSampah)
        h.tvPrediksi.text = String.format(Locale.getDefault(), "%.2f ton", item.prediksiSampah)

        if (item.isDiangkut()) {
            h.tvStatusChip.text = "Sudah Diangkut"
            h.tvStatusChip.setTextColor(ContextCompat.getColor(h.itemView.context, R.color.status_green_text))
            val bg = GradientDrawable().apply {
                setColor(ContextCompat.getColor(h.itemView.context, R.color.status_green_bg))
                cornerRadius = 20f
            }
            h.tvStatusChip.background = bg
        } else {
            h.tvStatusChip.text = "Belum Diangkut"
            h.tvStatusChip.setTextColor(ContextCompat.getColor(h.itemView.context, R.color.status_orange_text))
            val bg = GradientDrawable().apply {
                setColor(ContextCompat.getColor(h.itemView.context, R.color.status_orange_bg))
                cornerRadius = 20f
            }
            h.tvStatusChip.background = bg
        }

        h.itemView.setOnClickListener { onKlik(item) }
        h.btnDetail.setOnClickListener { onKlik(item) }
    }

    override fun getItemCount() = data.size

    fun setData(newItems: List<Data>) {
        data.clear()
        data.addAll(newItems)
        notifyDataSetChanged()
    }
}