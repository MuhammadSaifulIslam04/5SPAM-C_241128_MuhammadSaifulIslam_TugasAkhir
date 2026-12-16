package com.veltix.tokoatk.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.veltix.tokoatk.databinding.ItemKategoriBinding
import com.veltix.tokoatk.model.Kategori

class KategoriAdapter(
    private val onEditClick: (Kategori) -> Unit,
    private val onDeleteClick: (Kategori) -> Unit
) : RecyclerView.Adapter<KategoriAdapter.KategoriViewHolder>() {

    private var kategoriList: List<Kategori> = emptyList()

    fun submitList(newList: List<Kategori>) {
        kategoriList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KategoriViewHolder {
        val binding = ItemKategoriBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KategoriViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KategoriViewHolder, position: Int) {
        holder.bind(kategoriList[position])
    }

    override fun getItemCount(): Int = kategoriList.size

    inner class KategoriViewHolder(private val binding: ItemKategoriBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(kategori: Kategori) {
            binding.tvNamaKategori.text = kategori.namaKategori
            binding.btnEdit.setOnClickListener { onEditClick(kategori) }
            binding.btnDelete.setOnClickListener { onDeleteClick(kategori) }
        }
    }
}
