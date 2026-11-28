package com.example.tugasku.ui.course

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tugasku.R
import com.example.tugasku.data.DataRepository
import com.example.tugasku.data.MataKuliah
import com.example.tugasku.databinding.ActivityCourseFormBinding
import com.example.tugasku.util.NetworkUtil
import com.example.tugasku.util.applySystemBarsPadding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CourseFormActivity : AppCompatActivity() {
    companion object { const val EXTRA_ID = "extra_id" }

    private lateinit var binding: ActivityCourseFormBinding
    private val repo = DataRepository()
    private var editId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        editId = intent.getStringExtra(EXTRA_ID)
        binding.toolbar.setTitle(if (editId == null) R.string.title_add_course else R.string.title_edit_course)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val days = resources.getStringArray(R.array.days)
        binding.actDay.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, days))
        if (binding.actDay.text.isNullOrEmpty()) binding.actDay.setText(days[0], false)

        binding.btnDelete.visibility = if (editId == null) View.GONE else View.VISIBLE
        editId?.let { id ->
            if (savedInstanceState == null) {
                repo.getMataKuliah(id) { c -> c?.let { fill(it) } }
            }
        }

        binding.btnSave.setOnClickListener { attemptSave() }
        binding.btnDelete.setOnClickListener { confirmDelete() }
    }

    private fun fill(c: MataKuliah) {
        binding.etName.setText(c.nama)
        binding.etLecturer.setText(c.dosen)
        binding.actDay.setText(c.hari, false)
        binding.etTime.setText(c.jam)
        binding.etRoom.setText(c.ruangan)
    }

    private fun attemptSave() {
        val name = binding.etName.text.toString().trim()
        val lecturer = binding.etLecturer.text.toString().trim()
        val time = binding.etTime.text.toString().trim()
        val room = binding.etRoom.text.toString().trim()
        binding.tilName.error = null
        binding.tilLecturer.error = null
        binding.tilTime.error = null
        binding.tilRoom.error = null
        binding.tvError.visibility = View.GONE

        var valid = true
        val required = getString(R.string.error_required)
        if (name.isEmpty()) { binding.tilName.error = required; valid = false }
        if (lecturer.isEmpty()) { binding.tilLecturer.error = required; valid = false }
        if (time.isEmpty()) { binding.tilTime.error = required; valid = false }
        if (room.isEmpty()) { binding.tilRoom.error = required; valid = false }
        if (!valid) return

        if (!NetworkUtil.isOnline(this)) {
            binding.tvError.setText(R.string.error_network)
            binding.tvError.visibility = View.VISIBLE
            return
        }

        binding.progress.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false
        val course = MataKuliah(
            id = editId ?: repo.newMataKuliahId(),
            nama = name, dosen = lecturer,
            hari = binding.actDay.text.toString(), jam = time, ruangan = room
        )
        repo.saveMataKuliah(course) { e ->
            binding.progress.visibility = View.GONE
            binding.btnSave.isEnabled = true
            if (e == null) {
                Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                binding.tvError.setText(R.string.error_save)
                binding.tvError.visibility = View.VISIBLE
            }
        }
    }

    private fun confirmDelete() {
        val id = editId ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_delete_course_title)
            .setMessage(getString(R.string.dialog_delete_course_msg, binding.etName.text.toString()))
            .setNegativeButton(R.string.btn_cancel, null)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                repo.deleteMataKuliah(id)
                finish()
            }
            .show()
    }
}
