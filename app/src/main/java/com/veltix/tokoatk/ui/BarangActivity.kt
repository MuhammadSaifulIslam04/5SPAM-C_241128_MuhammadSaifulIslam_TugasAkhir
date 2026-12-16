package com.veltix.tokoatk.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.veltix.tokoatk.R
import com.veltix.tokoatk.adapter.BarangAdapter
import com.veltix.tokoatk.database.DatabaseHelper
import com.veltix.tokoatk.databinding.ActivityBarangBinding
import com.veltix.tokoatk.databinding.DialogBarangFormBinding
import com.veltix.tokoatk.model.Barang
import com.veltix.tokoatk.model.Kategori

class BarangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBarangBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: BarangAdapter
    private var currentSearchQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBarangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupToolbar()
        setupRecyclerView()
        setupSearchView()
        setupListeners()
        loadBarang()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = BarangAdapter(
            onEditClick = { barang -> showFormDialog(barang) },
            onDeleteClick = { barang -> confirmDelete(barang) }
        )
        binding.rvBarang.layoutManager = LinearLayoutManager(this)
        binding.rvBarang.adapter = adapter
    }

    private fun setupSearchView() {
        binding.svBarang.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentSearchQuery = query?.trim() ?: ""
                loadBarang(currentSearchQuery)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchQuery = newText?.trim() ?: ""
                loadBarang(currentSearchQuery)
                return true
            }
        })
    }

    private fun setupListeners() {
        binding.fabAddBarang.setOnClickListener {
            showFormDialog(null)
        }
    }

    private fun loadBarang(query: String = "") {
        val list = if (query.isEmpty()) {
            dbHelper.getAllBarang()
        } else {
            dbHelper.searchBarang(query)
        }

        if (list.isEmpty()) {
            binding.rvBarang.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        } else {
            binding.rvBarang.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
            adapter.submitList(list)
        }
    }

    private fun showFormDialog(barang: Barang?) {
        val kategoriList = dbHelper.getAllKategori()
        if (kategoriList.isEmpty()) {
            Toast.makeText(this, "Silakan tambah kategori terlebih dahulu di Data Kategori!", Toast.LENGTH_LONG).show()
            return
        }

        val dialog = BottomSheetDialog(this)
        val dialogBinding = DialogBarangFormBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        val isEdit = barang != null

        // Populate Category Dropdown
        val kategoriNames = kategoriList.map { it.namaKategori }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, kategoriNames)
        dialogBinding.actKategori.setAdapter(spinnerAdapter)

        var selectedKategori: Kategori? = null

        if (isEdit) {
            dialogBinding.tvFormTitle.text = getString(R.string.title_edit_barang)
            dialogBinding.etNamaBarang.setText(barang!!.nama)
            dialogBinding.etHargaBarang.setText(if (barang.harga % 1.0 == 0.0) barang.harga.toLong().toString() else barang.harga.toString())
            dialogBinding.etStokBarang.setText(barang.stok.toString())

            // Find selected category
            selectedKategori = kategoriList.find { it.id == barang.kategoriId }
            if (selectedKategori != null) {
                dialogBinding.actKategori.setText(selectedKategori.namaKategori, false)
            }
        } else {
            dialogBinding.tvFormTitle.text = getString(R.string.title_add_barang)
            if (kategoriList.isNotEmpty()) {
                selectedKategori = kategoriList[0]
                dialogBinding.actKategori.setText(selectedKategori.namaKategori, false)
            }
        }

        dialogBinding.actKategori.setOnItemClickListener { _, _, position, _ ->
            selectedKategori = kategoriList[position]
            dialogBinding.tilKategori.error = null
        }

        dialogBinding.btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSimpan.setOnClickListener {
            val nama = dialogBinding.etNamaBarang.text?.toString()?.trim() ?: ""
            val hargaStr = dialogBinding.etHargaBarang.text?.toString()?.trim() ?: ""
            val stokStr = dialogBinding.etStokBarang.text?.toString()?.trim() ?: ""
            val katInput = dialogBinding.actKategori.text?.toString()?.trim() ?: ""

            // Reset errors
            dialogBinding.tilNamaBarang.error = null
            dialogBinding.tilKategori.error = null
            dialogBinding.tilHargaBarang.error = null
            dialogBinding.tilStokBarang.error = null

            var isValid = true

            if (nama.isEmpty()) {
                dialogBinding.tilNamaBarang.error = getString(R.string.err_empty_field)
                isValid = false
            }

            // Find matching category object if user typed or selected
            val matchedKategori = kategoriList.find { it.namaKategori.equals(katInput, ignoreCase = true) }
            if (matchedKategori == null) {
                dialogBinding.tilKategori.error = getString(R.string.err_kategori_empty)
                isValid = false
            }

            val harga = hargaStr.toDoubleOrNull()
            if (harga == null || harga < 0) {
                dialogBinding.tilHargaBarang.error = getString(R.string.err_invalid_number)
                isValid = false
            }

            val stok = stokStr.toIntOrNull()
            if (stok == null || stok < 0) {
                dialogBinding.tilStokBarang.error = getString(R.string.err_invalid_number)
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            val kategoriId = matchedKategori!!.id

            if (isEdit) {
                val updatedBarang = Barang(
                    id = barang!!.id,
                    nama = nama,
                    harga = harga!!,
                    stok = stok!!,
                    kategoriId = kategoriId
                )
                val result = dbHelper.updateBarang(updatedBarang)
                if (result > 0) {
                    Toast.makeText(this, getString(R.string.msg_barang_updated), Toast.LENGTH_SHORT).show()
                    loadBarang(currentSearchQuery)
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Gagal memperbarui barang", Toast.LENGTH_SHORT).show()
                }
            } else {
                val newBarang = Barang(
                    nama = nama,
                    harga = harga!!,
                    stok = stok!!,
                    kategoriId = kategoriId
                )
                val result = dbHelper.insertBarang(newBarang)
                if (result != -1L) {
                    Toast.makeText(this, getString(R.string.msg_barang_saved), Toast.LENGTH_SHORT).show()
                    loadBarang(currentSearchQuery)
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Gagal menyimpan barang", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun confirmDelete(barang: Barang) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete)
            .setMessage(getString(R.string.msg_confirm_delete_barang, barang.nama))
            .setPositiveButton(R.string.yes) { _, _ ->
                val result = dbHelper.deleteBarang(barang.id)
                if (result > 0) {
                    Toast.makeText(this, getString(R.string.msg_barang_deleted), Toast.LENGTH_SHORT).show()
                    loadBarang(currentSearchQuery)
                } else {
                    Toast.makeText(this, "Gagal menghapus barang", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
