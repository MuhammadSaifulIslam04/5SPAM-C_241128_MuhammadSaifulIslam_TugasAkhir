package com.veltix.tokoatk.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.veltix.tokoatk.databinding.ItemDetailTransaksiBinding
import com.veltix.tokoatk.model.DetailTransaksi
import com.veltix.tokoatk.utils.Helper

class DetailTransaksiAdapter : RecyclerView.Adapter<DetailTransaksiAdapter.DetailViewHolder>() {

    private var detailList: List<DetailTransaksi> = emptyList()

    fun submitList(newList: List<DetailTransaksi>) {
        detailList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DetailViewHolder {
        val binding = ItemDetailTransaksiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DetailViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DetailViewHolder, position: Int) {
        holder.bind(detailList[position])
    }

    override fun getItemCount(): Int = detailList.size

    class DetailViewHolder(private val binding: ItemDetailTransaksiBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DetailTransaksi) {
            binding.tvNamaBarang.text = item.namaBarang ?: ""
            val priceFormatted = Helper.formatRupiah(item.hargaBarang)
            binding.tvHargaDanJumlah.text = "${item.jumlah} x $priceFormatted"
            binding.tvSubtotal.text = Helper.formatRupiah(item.subtotal)
        }
    }
}
