package com.veltix.tokoatk.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.veltix.tokoatk.databinding.ItemCartBinding
import com.veltix.tokoatk.model.DetailTransaksi
import com.veltix.tokoatk.utils.Helper

class CartAdapter(
    private val onRemoveClick: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private var cartItems: MutableList<DetailTransaksi> = mutableListOf()

    fun submitList(newList: List<DetailTransaksi>) {
        cartItems = newList.toMutableList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItems[position], position)
    }

    override fun getItemCount(): Int = cartItems.size

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DetailTransaksi, position: Int) {
            binding.tvNamaBarang.text = item.namaBarang ?: ""
            val priceFormatted = Helper.formatRupiah(item.hargaBarang)
            binding.tvHargaDanJumlah.text = "${item.jumlah} x $priceFormatted"
            binding.tvSubtotal.text = Helper.formatRupiah(item.subtotal)

            binding.btnRemove.setOnClickListener {
                onRemoveClick(position)
            }
        }
    }
}
