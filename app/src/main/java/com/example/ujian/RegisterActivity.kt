package com.example.ujian

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ujian.data.DatabaseHelper
import com.example.ujian.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnDaftar.setOnClickListener {
            attemptRegister()
        }

        binding.btnKembaliLogin.setOnClickListener {
            finish()
        }
    }

    private fun attemptRegister() {
        val username = binding.etUsername.text?.toString()?.trim().orEmpty()
        val nama = binding.etNama.text?.toString()?.trim().orEmpty()
        val telepon = binding.etTelepon.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        binding.tilUsername.error = null
        binding.tilNama.error = null
        binding.tilTelepon.error = null
        binding.tilPassword.error = null

        var valid = true
        if (username.isEmpty()) {
            binding.tilUsername.error = "Username wajib diisi"
            valid = false
        }
        if (nama.isEmpty()) {
            binding.tilNama.error = "Nama wajib diisi"
            valid = false
        }
        if (telepon.isEmpty()) {
            binding.tilTelepon.error = "Nomor telepon wajib diisi"
            valid = false
        }
        if (password.length < 4) {
            binding.tilPassword.error = "Password minimal 4 karakter"
            valid = false
        }
        if (!valid) return

        val inserted = dbHelper.registerUser(username, nama, password, telepon)
        if (inserted) {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                putExtra(LoginActivity.EXTRA_MESSAGE, "Registrasi berhasil")
            }
            startActivity(intent)
            finish()
        } else {
            binding.tilUsername.error = "Username sudah terdaftar"
            Toast.makeText(this, "Username sudah digunakan", Toast.LENGTH_SHORT).show()
        }
    }
}
