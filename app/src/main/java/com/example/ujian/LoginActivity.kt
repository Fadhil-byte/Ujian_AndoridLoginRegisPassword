package com.example.ujian

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ujian.data.DatabaseHelper
import com.example.ujian.data.SessionManager
import com.example.ujian.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        if (sessionManager.isLoggedIn()) {
            navigateToHome()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        intent.getStringExtra(EXTRA_MESSAGE)?.let { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        }

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val username = binding.etUsername.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        binding.tilUsername.error = null
        binding.tilPassword.error = null

        var valid = true
        if (username.isEmpty()) {
            binding.tilUsername.error = "Username wajib diisi"
            valid = false
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = "Password wajib diisi"
            valid = false
        }
        if (!valid) return

        val user = dbHelper.loginUser(username, password)
        if (user != null) {
            sessionManager.saveUserId(user.id)
            Toast.makeText(this, "Login berhasil", Toast.LENGTH_SHORT).show()
            navigateToHome()
        } else {
            Toast.makeText(this, "Username atau password salah", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    companion object {
        const val EXTRA_MESSAGE = "extra_message"
    }
}
