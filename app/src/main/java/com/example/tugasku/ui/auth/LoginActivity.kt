package com.example.tugasku.ui.auth

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.tugasku.MainActivity
import com.example.tugasku.R
import com.example.tugasku.data.AuthRepository
import com.example.tugasku.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi ViewBinding
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ==========================================
        // PENGATURAN STATUS BAR
        // ==========================================

        // Mengubah warna status bar menjadi biru pastel
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.rgb(233, 238, 255)

        // Mengubah ikon status bar menjadi gelap
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // ==========================================
        // CEK SESI LOGIN
        // ==========================================

        // Jika pengguna sudah login,
        // langsung masuk ke halaman utama
        if (AuthRepository().isLoggedIn()) {
            goToMain()
            return
        }

        // ==========================================
        // TOMBOL LOGIN
        // ==========================================

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        // ==========================================
        // TOMBOL REGISTER
        // ==========================================

        binding.tvGoRegister.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }

        // ==========================================
        // OBSERVE STATUS LOGIN
        // ==========================================

        viewModel.state.observe(this) { state ->
            render(state)
        }
    }

    // ==========================================
    // VALIDASI DAN PROSES LOGIN
    // ==========================================

    private fun attemptLogin() {

        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        // Menghapus pesan error sebelumnya
        binding.tilEmail.error = null
        binding.tilPassword.error = null

        when {

            // Email kosong
            email.isEmpty() -> {
                binding.tilEmail.error =
                    getString(R.string.error_email_empty)
            }

            // Format email tidak valid
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error =
                    getString(R.string.error_email_format)
            }

            // Password kosong
            password.isEmpty() -> {
                binding.tilPassword.error =
                    getString(R.string.error_password_empty)
            }

            // Semua validasi berhasil
            else -> {
                viewModel.login(email, password)
            }
        }
    }

    // ==========================================
    // MENAMPILKAN STATUS LOGIN
    // ==========================================

    private fun render(state: AuthState) {

        val loading = state is AuthState.Loading

        // Menampilkan loading saat proses login
        binding.progress.visibility =
            if (loading) View.VISIBLE else View.GONE

        // Menonaktifkan tombol ketika loading
        binding.btnLogin.isEnabled = !loading

        // Menyembunyikan pesan error sebelumnya
        binding.tvError.visibility = View.GONE

        when (state) {

            // Login berhasil
            is AuthState.Success -> {
                goToMain()
            }

            // Login gagal
            is AuthState.Error -> {

                binding.tvError.setText(state.message)

                binding.tvError.visibility = View.VISIBLE
            }

            else -> {}
        }
    }

    // ==========================================
    // PINDAH KE HALAMAN UTAMA
    // ==========================================

    private fun goToMain() {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        startActivity(intent)

        // Menutup halaman login
        finish()
    }
}