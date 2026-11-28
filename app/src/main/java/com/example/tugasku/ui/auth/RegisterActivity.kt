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
import com.example.tugasku.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // =====================================
        // INISIALISASI VIEW BINDING
        // =====================================

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // =====================================
        // PENGATURAN STATUS BAR
        // =====================================

        // Warna status bar biru pastel
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.rgb(233, 238, 255)

        // Ikon status bar menjadi gelap
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // =====================================
        // TOMBOL KEMBALI
        // =====================================

        binding.tvBack.setOnClickListener {
            finish()
        }

        // =====================================
        // TOMBOL DAFTAR
        // =====================================

        binding.btnRegister.setOnClickListener {
            attemptRegister()
        }

        // =====================================
        // PINDAH KE HALAMAN LOGIN
        // =====================================

        binding.tvGoLogin.setOnClickListener {
            finish()
        }

        // =====================================
        // OBSERVE STATUS REGISTRASI
        // =====================================

        viewModel.state.observe(this) { state ->
            render(state)
        }
    }

    // =====================================
    // VALIDASI DAN PROSES REGISTRASI
    // =====================================

    private fun attemptRegister() {

        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirm = binding.etConfirm.text.toString()

        // Menghapus pesan error sebelumnya
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirm.error = null

        when {

            // Email tidak boleh kosong
            email.isEmpty() -> {
                binding.tilEmail.error =
                    getString(R.string.error_email_empty)
            }

            // Format email harus valid
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error =
                    getString(R.string.error_email_format)
            }

            // Password minimal 6 karakter
            password.length < 6 -> {
                binding.tilPassword.error =
                    getString(R.string.error_password_short)
            }

            // Konfirmasi password harus sama
            password != confirm -> {
                binding.tilConfirm.error =
                    getString(R.string.error_password_mismatch)
            }

            // Jika semua validasi berhasil
            else -> {
                viewModel.register(email, password)
            }
        }
    }

    // =====================================
    // MENAMPILKAN STATUS REGISTRASI
    // =====================================

    private fun render(state: AuthState) {

        val loading = state is AuthState.Loading

        // Menampilkan loading saat mendaftar
        binding.progress.visibility =
            if (loading) View.VISIBLE else View.GONE

        // Menonaktifkan tombol saat loading
        binding.btnRegister.isEnabled = !loading

        // Menyembunyikan pesan error sebelumnya
        binding.tvError.visibility = View.GONE

        when (state) {

            // Registrasi berhasil
            is AuthState.Success -> {

                val intent = Intent(
                    this,
                    MainActivity::class.java
                )

                startActivity(intent)

                // Menutup halaman sebelumnya
                finishAffinity()
            }

            // Registrasi gagal
            is AuthState.Error -> {

                binding.tvError.setText(state.message)

                binding.tvError.visibility = View.VISIBLE
            }

            else -> {}
        }
    }
}