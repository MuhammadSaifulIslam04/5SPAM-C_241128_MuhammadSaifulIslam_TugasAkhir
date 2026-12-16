package com.veltix.tokoatk.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.veltix.tokoatk.R
import com.veltix.tokoatk.databinding.ItemBarangBinding
import com.veltix.tokoatk.model.Barang
import com.veltix.tokoatk.utils.Helper

class BarangAdapter(
    private val onEditClick: (Barang) -> Unit,
    private val onDeleteClick: (Barang) -> Unit
) : RecyclerView.Adapter<BarangAdapter.BarangViewHolder>() {

    private var barangList: List<Barang> = emptyList()

    fun submitList(newList: List<Barang>) {
        barangList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val binding = ItemBarangBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BarangViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        holder.bind(barangList[position])
    }

    override fun getItemCount(): Int = barangList.size

    inner class BarangViewHolder(private val binding: ItemBarangBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(barang: Barang) {
            val context = binding.root.context
            binding.tvNamaBarang.text = barang.nama
            binding.tvKategoriBarang.text = barang.namaKategori ?: context.getString(R.string.msg_empty_data)
            binding.tvHargaBarang.text = Helper.formatRupiah(barang.harga)
            binding.tvStokBarang.text = context.getString(R.string.label_stok, barang.stok)

            binding.btnEdit.setOnClickListener { onEditClick(barang) }
            binding.btnDelete.setOnClickListener { onDeleteClick(barang) }
        }
    }
}
