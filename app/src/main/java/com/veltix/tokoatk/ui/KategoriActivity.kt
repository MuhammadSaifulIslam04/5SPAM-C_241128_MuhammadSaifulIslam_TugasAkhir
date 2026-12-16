package com.veltix.tokoatk.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.veltix.tokoatk.R
import com.veltix.tokoatk.adapter.KategoriAdapter
import com.veltix.tokoatk.database.DatabaseHelper
import com.veltix.tokoatk.databinding.ActivityKategoriBinding
import com.veltix.tokoatk.databinding.DialogKategoriFormBinding
import com.veltix.tokoatk.model.Kategori

class KategoriActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKategoriBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: KategoriAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKategoriBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupToolbar()
        setupRecyclerView()
        setupListeners()
        loadKategori()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = KategoriAdapter(
            onEditClick = { kategori -> showFormDialog(kategori) },
            onDeleteClick = { kategori -> confirmDelete(kategori) }
        )
        binding.rvKategori.layoutManager = LinearLayoutManager(this)
        binding.rvKategori.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddKategori.setOnClickListener {
            showFormDialog(null)
        }
    }

    private fun loadKategori() {
        val list = dbHelper.getAllKategori()
        if (list.isEmpty()) {
            binding.rvKategori.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        } else {
            binding.rvKategori.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
            adapter.submitList(list)
        }
    }

    private fun showFormDialog(kategori: Kategori?) {
        val dialog = BottomSheetDialog(this)
        val dialogBinding = DialogKategoriFormBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        val isEdit = kategori != null
        if (isEdit) {
            dialogBinding.tvFormTitle.text = getString(R.string.title_edit_kategori)
            dialogBinding.etNamaKategori.setText(kategori.namaKategori)
        } else {
            dialogBinding.tvFormTitle.text = getString(R.string.title_add_kategori)
        }

        dialogBinding.btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSimpan.setOnClickListener {
            val namaKat = dialogBinding.etNamaKategori.text?.toString()?.trim() ?: ""

            if (namaKat.isEmpty()) {
                dialogBinding.tilNamaKategori.error = getString(R.string.err_empty_field)
                return@setOnClickListener
            }

            if (isEdit) {
                val updatedKategori = Kategori(id = kategori!!.id, namaKategori = namaKat)
                val result = dbHelper.updateKategori(updatedKategori)
                if (result > 0) {
                    Toast.makeText(this, getString(R.string.msg_kategori_updated), Toast.LENGTH_SHORT).show()
                    loadKategori()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Gagal memperbarui kategori", Toast.LENGTH_SHORT).show()
                }
            } else {
                val newKategori = Kategori(namaKategori = namaKat)
                val result = dbHelper.insertKategori(newKategori)
                if (result != -1L) {
                    Toast.makeText(this, getString(R.string.msg_kategori_saved), Toast.LENGTH_SHORT).show()
                    loadKategori()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Gagal menyimpan kategori", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun confirmDelete(kategori: Kategori) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete)
            .setMessage(getString(R.string.msg_confirm_delete_kategori, kategori.namaKategori))
            .setPositiveButton(R.string.yes) { _, _ ->
                val result = dbHelper.deleteKategori(kategori.id)
                if (result > 0) {
                    Toast.makeText(this, getString(R.string.msg_kategori_deleted), Toast.LENGTH_SHORT).show()
                    loadKategori()
                } else {
                    Toast.makeText(this, "Gagal menghapus kategori", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
