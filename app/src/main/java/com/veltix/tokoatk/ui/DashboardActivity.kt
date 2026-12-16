package com.veltix.tokoatk.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.veltix.tokoatk.R
import com.veltix.tokoatk.database.DatabaseHelper
import com.veltix.tokoatk.databinding.ActivityDashboardBinding
import com.veltix.tokoatk.utils.Helper
import com.veltix.tokoatk.utils.SessionManager

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        checkSession()
        setupUI()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadSummaryData()
    }

    private fun checkSession() {
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun setupUI() {
        val namaUser = sessionManager.getNama()
        binding.tvGreeting.text = getString(R.string.greeting, namaUser)
        loadSummaryData()
    }

    private fun loadSummaryData() {
        val totalBarang = dbHelper.getBarangCount()
        val totalSalesToday = dbHelper.getTodayTotalSales()

        binding.tvTotalBarang.text = totalBarang.toString()
        binding.tvTotalSalesToday.text = Helper.formatRupiah(totalSalesToday)
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        binding.menuBarang.setOnClickListener {
            startActivity(Intent(this, BarangActivity::class.java))
        }

        binding.menuKategori.setOnClickListener {
            startActivity(Intent(this, KategoriActivity::class.java))
        }

        binding.menuTransaksi.setOnClickListener {
            startActivity(Intent(this, TransaksiBaruActivity::class.java))
        }

        binding.menuRiwayat.setOnClickListener {
            startActivity(Intent(this, RiwayatTransaksiActivity::class.java))
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.btn_logout)
            .setMessage(R.string.msg_logout_confirm)
            .setPositiveButton(R.string.yes) { _, _ ->
                sessionManager.logoutUser()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
