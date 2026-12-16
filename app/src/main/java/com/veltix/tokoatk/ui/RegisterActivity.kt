package com.veltix.tokoatk.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.veltix.tokoatk.R
import com.veltix.tokoatk.database.DatabaseHelper
import com.veltix.tokoatk.databinding.ActivityRegisterBinding
import com.veltix.tokoatk.model.User
import com.veltix.tokoatk.utils.Helper

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            handleRegister()
        }

        binding.tvLoginLink.setOnClickListener {
            finish()
        }
    }

    private fun handleRegister() {
        val nama = binding.etNama.text?.toString()?.trim() ?: ""
        val username = binding.etUsername.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString()?.trim() ?: ""
        val confirmPassword = binding.etConfirmPassword.text?.toString()?.trim() ?: ""

        // Reset errors
        binding.tilNama.error = null
        binding.tilUsername.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        var isValid = true

        if (nama.isEmpty()) {
            binding.tilNama.error = getString(R.string.err_empty_field)
            isValid = false
        }

        if (username.isEmpty()) {
            binding.tilUsername.error = getString(R.string.err_empty_field)
            isValid = false
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.err_empty_field)
            isValid = false
        }

        if (confirmPassword.isEmpty()) {
            binding.tilConfirmPassword.error = getString(R.string.err_empty_field)
            isValid = false
        }

        if (!isValid) return

        if (password != confirmPassword) {
            binding.tilConfirmPassword.error = getString(R.string.err_password_not_match)
            return
        }

        if (dbHelper.isUsernameExists(username)) {
            binding.tilUsername.error = getString(R.string.err_username_exists)
            return
        }

        val passwordHash = Helper.hashPassword(password)
        val user = User(username = username, passwordHash = passwordHash, nama = nama)
        val result = dbHelper.registerUser(user)

        if (result != -1L) {
            Toast.makeText(this, getString(R.string.msg_register_success), Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Snackbar.make(binding.root, "Gagal mendaftar akun", Snackbar.LENGTH_LONG).show()
        }
    }
}
