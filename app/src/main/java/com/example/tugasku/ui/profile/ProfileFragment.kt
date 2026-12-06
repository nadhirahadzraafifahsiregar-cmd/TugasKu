package com.example.tugasku.ui.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.tugasku.R
import com.example.tugasku.data.AuthRepository
import com.example.tugasku.data.DataRepository
import com.example.tugasku.databinding.FragmentProfileBinding
import com.example.tugasku.notif.ReminderScheduler
import com.example.tugasku.ui.auth.LoginActivity
import com.example.tugasku.ui.main.MainViewModel
import com.example.tugasku.util.ThemeManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!

    private val vm: MainViewModel by activityViewModels()
    private val auth = AuthRepository()
    private val repo = DataRepository()

    private var aboutText = ""

    // =========================
    // PHOTO PICKER
    // =========================

    private val photoPicker =
        registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null && isAdded && _b != null) {
                saveProfilePhoto(uri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _b = FragmentProfileBinding.inflate(
            inflater,
            container,
            false
        )
        return b.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        showUserInformation()
        loadProfile()
        loadProfilePhoto()
        setupDarkMode()

        b.profilePhotoContainer.setOnClickListener {
            openPhotoPicker()
        }

        // Statistik tugas
        vm.tasks.observe(viewLifecycleOwner) { list ->

            val now = System.currentTimeMillis()

            val pending = list.count { !it.selesai }
            val done = list.count { it.selesai }

            val overdue = list.count {
                !it.selesai && it.deadline < now
            }

            val total = list.size

            val progress = if (total > 0) {
                done * 100 / total
            } else {
                0
            }

            b.tvPending.text = pending.toString()
            b.tvDone.text = done.toString()
            b.tvOverdue.text = overdue.toString()

            b.tvProgress.text = "$progress%"
            b.progressTasks.setProgress(progress, true)

            b.tvStats.text =
                "$total tugas tercatat • $done selesai"
        }

        b.cardPending.setOnClickListener {
            openTaskCategory(MainViewModel.FILTER_PENDING)
        }

        b.cardDone.setOnClickListener {
            openTaskCategory(MainViewModel.FILTER_DONE)
        }

        b.cardOverdue.setOnClickListener {
            openTaskCategory(MainViewModel.FILTER_OVERDUE)
        }

        b.ivEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        b.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    // =========================
    // FOTO PROFIL
    // =========================

    private fun openPhotoPicker() {
        photoPicker.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    private fun saveProfilePhoto(uri: Uri) {

        val userId = FirebaseAuth.getInstance()
            .currentUser?.uid

        if (userId.isNullOrBlank()) {
            Toast.makeText(
                requireContext(),
                "Akun pengguna tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            requireContext().contentResolver
                .takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
        } catch (_: Exception) {
            // Izin permanen tidak selalu didukung penyedia foto.
        }

        val preferences = requireContext()
            .getSharedPreferences(
                "tugasku_profile_photos",
                Context.MODE_PRIVATE
            )

        preferences.edit()
            .putString("photo_$userId", uri.toString())
            .apply()

        displayProfilePhoto(uri)

        Toast.makeText(
            requireContext(),
            "Foto profil berhasil diperbarui.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun loadProfilePhoto() {

        val userId = FirebaseAuth.getInstance()
            .currentUser?.uid ?: return

        val preferences = requireContext()
            .getSharedPreferences(
                "tugasku_profile_photos",
                Context.MODE_PRIVATE
            )

        val savedUri = preferences.getString(
            "photo_$userId",
            null
        ) ?: return

        displayProfilePhoto(Uri.parse(savedUri))
    }

    private fun displayProfilePhoto(uri: Uri) {

        if (_b == null) return

        try {
            b.ivProfilePhoto.setImageURI(uri)
            b.ivProfilePhoto.visibility = View.VISIBLE
            b.tvAvatar.visibility = View.GONE
        } catch (_: Exception) {
            b.ivProfilePhoto.visibility = View.GONE
            b.tvAvatar.visibility = View.VISIBLE
        }
    }

    // =========================
    // INFORMASI PROFIL
    // =========================

    private fun showUserInformation() {

        val userName = auth.currentName()

        b.tvHeader.text = userName
        b.tvEmail.text = auth.currentEmail()

        b.tvAvatar.text = userName
            .firstOrNull { it.isLetterOrDigit() }
            ?.uppercaseChar()
            ?.toString() ?: "T"

        b.tvAbout.text = aboutText.ifBlank {
            "Belum ada deskripsi"
        }
    }

    private fun loadProfile() {

        repo.getProfile { about ->

            if (!isAdded || _b == null) {
                return@getProfile
            }

            if (about != null) {
                aboutText = about

                b.tvAbout.text = about.ifBlank {
                    "Belum ada deskripsi"
                }
            }
        }
    }

    // =========================
    // EDIT PROFIL
    // =========================

    private fun showEditProfileDialog() {

        val dialogView = LayoutInflater.from(requireContext())
            .inflate(
                R.layout.dialog_edit_profile,
                null,
                false
            )

        val tilEditName = dialogView.findViewById<TextInputLayout>(
            R.id.tilEditName
        )

        val etEditName = dialogView.findViewById<TextInputEditText>(
            R.id.etEditName
        )

        val tvEditEmail = dialogView.findViewById<TextView>(
            R.id.tvEditEmail
        )

        val tilEditAbout = dialogView.findViewById<TextInputLayout>(
            R.id.tilEditAbout
        )

        val etEditAbout = dialogView.findViewById<TextInputEditText>(
            R.id.etEditAbout
        )

        etEditName.setText(auth.currentName())
        tvEditEmail.text = auth.currentEmail()
        etEditAbout.setText(aboutText)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Profil")
            .setView(dialogView)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()

        dialog.show()

        dialog.getButton(
            android.app.AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            val newName = etEditName.text
                ?.toString()?.trim().orEmpty()

            val newAbout = etEditAbout.text
                ?.toString()?.trim().orEmpty()

            tilEditName.error = null
            tilEditAbout.error = null

            when {

                newName.isBlank() -> {
                    tilEditName.error = "Nama wajib diisi"
                }

                newName.length < 2 -> {
                    tilEditName.error =
                        "Nama minimal 2 karakter"
                }

                else -> {

                    val saveButton = dialog.getButton(
                        android.app.AlertDialog.BUTTON_POSITIVE
                    )

                    saveButton.isEnabled = false

                    auth.updateName(newName) { nameError ->

                        if (!isAdded || _b == null) {
                            return@updateName
                        }

                        if (nameError != null) {

                            saveButton.isEnabled = true

                            Toast.makeText(
                                requireContext(),
                                "Gagal memperbarui nama: ${nameError.localizedMessage}",
                                Toast.LENGTH_LONG
                            ).show()

                            return@updateName
                        }

                        repo.saveProfile(newAbout) { profileError ->

                            if (!isAdded || _b == null) {
                                return@saveProfile
                            }

                            if (profileError != null) {

                                showUserInformation()
                                saveButton.isEnabled = true

                                Toast.makeText(
                                    requireContext(),
                                    "Nama tersimpan, tetapi deskripsi gagal disimpan.",
                                    Toast.LENGTH_LONG
                                ).show()

                            } else {

                                aboutText = newAbout
                                showUserInformation()

                                Toast.makeText(
                                    requireContext(),
                                    "Profil berhasil diperbarui.",
                                    Toast.LENGTH_SHORT
                                ).show()

                                dialog.dismiss()
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================
    // STATISTIK DAN NAVIGASI
    // =========================

    private fun openTaskCategory(filter: Int) {

        vm.query.value = ""

        val bottomNav = requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottomNav)

        bottomNav.selectedItemId = R.id.nav_tasks

        vm.statusFilter.value = filter
    }

    // =========================
    // DARK MODE
    // =========================

    private fun setupDarkMode() {

        b.switchDarkMode.isChecked =
            ThemeManager.isDarkMode(requireContext())

        b.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->

            ThemeManager.setDarkMode(
                requireContext(),
                isChecked
            )
        }
    }

    // =========================
    // LOGOUT
    // =========================

    private fun showLogoutDialog() {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Keluar dari akun?")
            .setMessage(
                "Apakah kamu yakin ingin keluar dari akun TugasKu?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ ->

                ReminderScheduler.cancelAll(requireContext())
                auth.logout()

                startActivity(
                    Intent(
                        requireContext(),
                        LoginActivity::class.java
                    )
                )

                requireActivity().finishAffinity()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}