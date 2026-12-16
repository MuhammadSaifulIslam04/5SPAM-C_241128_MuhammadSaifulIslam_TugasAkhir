package com.veltix.tokoatk.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.veltix.tokoatk.R
import com.veltix.tokoatk.adapter.DetailTransaksiAdapter
import com.veltix.tokoatk.adapter.RiwayatAdapter
import com.veltix.tokoatk.database.DatabaseHelper
import com.veltix.tokoatk.databinding.ActivityRiwayatTransaksiBinding
import com.veltix.tokoatk.databinding.DialogDetailTransaksiBinding
import com.veltix.tokoatk.model.Transaksi
import com.veltix.tokoatk.utils.Helper

class RiwayatTransaksiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRiwayatTransaksiBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: RiwayatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRiwayatTransaksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupToolbar()
        setupRecyclerView()
        loadRiwayat()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = RiwayatAdapter(
            onItemClick = { transaksi -> showDetailDialog(transaksi) },
            onDeleteClick = { transaksi -> confirmDelete(transaksi) }
        )
        binding.rvRiwayat.layoutManager = LinearLayoutManager(this)
        binding.rvRiwayat.adapter = adapter
    }

    private fun loadRiwayat() {
        val list = dbHelper.getAllTransaksi()
        if (list.isEmpty()) {
            binding.rvRiwayat.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        } else {
            binding.rvRiwayat.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
            adapter.submitList(list)
        }
    }

    private fun showDetailDialog(transaksi: Transaksi) {
        val details = dbHelper.getDetailTransaksiByTransaksiId(transaksi.id)

        val dialog = BottomSheetDialog(this)
        val dialogBinding = DialogDetailTransaksiBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.tvDetailTitle.text = getString(R.string.label_trx_id, transaksi.id)
        dialogBinding.tvTanggal.text = Helper.formatDateDisplay(transaksi.tanggal)
        val kasirNama = transaksi.namaUser ?: getString(R.string.msg_empty_data)
        dialogBinding.tvKasir.text = getString(R.string.label_kasir, kasirNama)
        dialogBinding.tvTotalBayar.text = Helper.formatRupiah(transaksi.total)

        val detailAdapter = DetailTransaksiAdapter()
        dialogBinding.rvDetailItems.layoutManager = LinearLayoutManager(this)
        dialogBinding.rvDetailItems.adapter = detailAdapter
        detailAdapter.submitList(details)

        dialogBinding.tutupButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun confirmDelete(transaksi: Transaksi) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete)
            .setMessage(getString(R.string.msg_confirm_delete_transaksi, transaksi.id))
            .setPositiveButton(R.string.yes) { _, _ ->
                val result = dbHelper.deleteTransaksi(transaksi.id)
                if (result > 0) {
                    Toast.makeText(this, getString(R.string.msg_transaksi_deleted), Toast.LENGTH_SHORT).show()
                    loadRiwayat()
                } else {
                    Toast.makeText(this, "Gagal menghapus transaksi", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
