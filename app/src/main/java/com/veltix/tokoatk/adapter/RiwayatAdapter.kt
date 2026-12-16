package com.veltix.tokoatk.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.veltix.tokoatk.R
import com.veltix.tokoatk.databinding.ItemRiwayatBinding
import com.veltix.tokoatk.model.Transaksi
import com.veltix.tokoatk.utils.Helper

class RiwayatAdapter(
    private val onItemClick: (Transaksi) -> Unit,
    private val onDeleteClick: (Transaksi) -> Unit
) : RecyclerView.Adapter<RiwayatAdapter.RiwayatViewHolder>() {

    private var transaksiList: List<Transaksi> = emptyList()

    fun submitList(newList: List<Transaksi>) {
        transaksiList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val binding = ItemRiwayatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RiwayatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        holder.bind(transaksiList[position])
    }

    override fun getItemCount(): Int = transaksiList.size

    inner class RiwayatViewHolder(private val binding: ItemRiwayatBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(transaksi: Transaksi) {
            val context = binding.root.context
            binding.tvTrxId.text = context.getString(R.string.label_trx_id, transaksi.id)
            binding.tvTanggal.text = Helper.formatDateDisplay(transaksi.tanggal)
            val kasirNama = transaksi.namaUser ?: context.getString(R.string.msg_empty_data)
            binding.tvKasir.text = context.getString(R.string.label_kasir, kasirNama)
            binding.tvTotalBayar.text = Helper.formatRupiah(transaksi.total)

            binding.root.setOnClickListener { onItemClick(transaksi) }
            binding.btnDelete.setOnClickListener { onDeleteClick(transaksi) }
        }
    }
}
