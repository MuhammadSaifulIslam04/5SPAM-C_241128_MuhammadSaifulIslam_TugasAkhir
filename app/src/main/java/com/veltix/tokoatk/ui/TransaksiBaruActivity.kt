package com.veltix.tokoatk.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.veltix.tokoatk.R
import com.veltix.tokoatk.adapter.CartAdapter
import com.veltix.tokoatk.database.DatabaseHelper
import com.veltix.tokoatk.databinding.ActivityTransaksiBaruBinding
import com.veltix.tokoatk.model.Barang
import com.veltix.tokoatk.model.DetailTransaksi
import com.veltix.tokoatk.model.Transaksi
import com.veltix.tokoatk.utils.Helper
import com.veltix.tokoatk.utils.SessionManager

class TransaksiBaruActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransaksiBaruBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var cartAdapter: CartAdapter

    private var availableBarangList: List<Barang> = emptyList()
    private var selectedBarang: Barang? = null
    private val cartList = mutableListOf<DetailTransaksi>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransaksiBaruBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        setupToolbar()
        setupRecyclerView()
        loadBarangDropdown()
        setupListeners()
        updateCartState()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onRemoveClick = { position ->
                if (position in 0 until cartList.size) {
                    cartList.removeAt(position)
                    updateCartState()
                }
            }
        )
        binding.rvCart.layoutManager = LinearLayoutManager(this)
        binding.rvCart.adapter = cartAdapter
    }

    private fun loadBarangDropdown() {
        availableBarangList = dbHelper.getAllBarang()
        if (availableBarangList.isEmpty()) {
            Toast.makeText(this, "Belum ada barang tersedia!", Toast.LENGTH_LONG).show()
            return
        }

        val dropdownDisplayList = availableBarangList.map {
            "${it.nama} (Stok: ${it.stok}) - ${Helper.formatRupiah(it.harga)}"
        }

        val dropdownAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, dropdownDisplayList)
        binding.actBarang.setAdapter(dropdownAdapter)

        binding.actBarang.setOnItemClickListener { _, _, position, _ ->
            selectedBarang = availableBarangList[position]
            binding.tilBarang.error = null
        }
    }

    private fun setupListeners() {
        binding.btnTambahKeranjang.setOnClickListener {
            addToCart()
        }

        binding.btnProsesTransaksi.setOnClickListener {
            processTransaction()
        }
    }

    private fun addToCart() {
        val barangInputText = binding.actBarang.text?.toString()?.trim() ?: ""
        val jumlahStr = binding.etJumlah.text?.toString()?.trim() ?: ""

        binding.tilBarang.error = null
        binding.tilJumlah.error = null

        if (selectedBarang == null) {
            val matchedBarang = availableBarangList.find {
                "${it.nama} (Stok: ${it.stok}) - ${Helper.formatRupiah(it.harga)}" == barangInputText ||
                        it.nama.equals(barangInputText, ignoreCase = true)
            }
            if (matchedBarang != null) {
                selectedBarang = matchedBarang
            } else {
                binding.tilBarang.error = getString(R.string.err_barang_empty)
                return
            }
        }

        val barang = selectedBarang!!
        val jumlah = jumlahStr.toIntOrNull()

        if (jumlah == null || jumlah <= 0) {
            binding.tilJumlah.error = getString(R.string.err_jumlah_invalid)
            return
        }

        // Calculate quantity already in cart for this item
        val existingInCart = cartList.find { it.barangId == barang.id }
        val currentQtyInCart = existingInCart?.jumlah ?: 0
        val totalRequestedQty = currentQtyInCart + jumlah

        if (totalRequestedQty > barang.stok) {
            binding.tilJumlah.error = getString(R.string.err_stok_insufficient, barang.stok)
            return
        }

        if (existingInCart != null) {
            val updatedQty = existingInCart.jumlah + jumlah
            val updatedSubtotal = updatedQty * barang.harga
            val index = cartList.indexOf(existingInCart)
            cartList[index] = existingInCart.copy(jumlah = updatedQty, subtotal = updatedSubtotal)
        } else {
            val subtotal = jumlah * barang.harga
            val detail = DetailTransaksi(
                transaksiId = 0,
                barangId = barang.id,
                jumlah = jumlah,
                subtotal = subtotal,
                namaBarang = barang.nama,
                hargaBarang = barang.harga
            )
            cartList.add(detail)
        }

        updateCartState()
        binding.etJumlah.setText("1")
        binding.actBarang.setText("", false)
        selectedBarang = null
        Toast.makeText(this, "${barang.nama} ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
    }

    private fun updateCartState() {
        if (cartList.isEmpty()) {
            binding.rvCart.visibility = View.GONE
            binding.layoutEmptyCart.visibility = View.VISIBLE
        } else {
            binding.rvCart.visibility = View.VISIBLE
            binding.layoutEmptyCart.visibility = View.GONE
        }
        cartAdapter.submitList(cartList)
        calculateTotal()
    }

    private fun calculateTotal() {
        val total = cartList.sumOf { it.subtotal }
        binding.tvTotalBayar.text = Helper.formatRupiah(total)
    }

    private fun processTransaction() {
        if (cartList.isEmpty()) {
            Snackbar.make(binding.root, getString(R.string.err_cart_empty), Snackbar.LENGTH_LONG).show()
            return
        }

        val userId = sessionManager.getUserId()
        val totalAmount = cartList.sumOf { it.subtotal }
        val currentDateTime = Helper.getCurrentDateTime()

        val transaksi = Transaksi(
            tanggal = currentDateTime,
            total = totalAmount,
            userId = userId
        )

        val result = dbHelper.insertTransaksiWithDetails(transaksi, cartList)
        if (result != -1L) {
            Toast.makeText(this, getString(R.string.msg_transaksi_success), Toast.LENGTH_LONG).show()
            finish()
        } else {
            Snackbar.make(binding.root, "Gagal memproses transaksi", Snackbar.LENGTH_LONG).show()
        }
    }
}
