package com.example.tugasku.ui.task

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.tugasku.R
import com.example.tugasku.data.MataKuliah
import com.example.tugasku.data.Tugas
import com.example.tugasku.databinding.ActivityTaskFormBinding
import com.example.tugasku.notif.ReminderScheduler
import com.example.tugasku.ui.main.UiState
import com.example.tugasku.util.DateUtil
import com.example.tugasku.util.NetworkUtil
import com.example.tugasku.util.applySystemBarsPadding
import com.google.android.material.datepicker.MaterialDatePicker

class TaskFormActivity : AppCompatActivity() {
    companion object { const val EXTRA_ID = "extra_id" }

    private lateinit var binding: ActivityTaskFormBinding
    private val vm: TaskFormViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        val editId = intent.getStringExtra(EXTRA_ID)
        binding.toolbar.setTitle(if (editId == null) R.string.title_add_task else R.string.title_edit_task)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val priorities = resources.getStringArray(R.array.priorities)
        binding.actPriority.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, priorities))
        if (binding.actPriority.text.isNullOrEmpty()) binding.actPriority.setText(priorities[1], false)

        if (editId != null) vm.loadForEdit(editId)

        vm.editing.observe(this) { t ->
            if (t != null && !vm.filled) {
                vm.filled = true
                fill(t)
            }
        }
        vm.courses.observe(this) { list ->
            binding.actCourse.setAdapter(
                ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, list.map { it.nama })
            )
        }
        binding.actCourse.setOnItemClickListener { _, _, pos, _ ->
            vm.courses.value?.getOrNull(pos)?.let {
                vm.selectedCourse = it
                binding.tilCourse.error = null
            }
        }

        vm.deadline?.let { binding.etDeadline.setText(DateUtil.format(it)) }
        binding.etDeadline.setOnClickListener { showDatePicker() }
        binding.btnSave.setOnClickListener { attemptSave(editId) }

        vm.state.observe(this) { render(it) }
    }

    private fun fill(t: Tugas) {
        binding.etTitle.setText(t.judul)
        binding.etDescription.setText(t.deskripsi)
        binding.actCourse.setText(t.courseName, false)
        vm.selectedCourse = MataKuliah(id = t.courseId, nama = t.courseName)
        vm.deadline = t.deadline
        binding.etDeadline.setText(DateUtil.format(t.deadline))
        binding.actPriority.setText(t.prioritas, false)
        binding.cbDone.isChecked = t.selesai
    }

    private fun showDatePicker() {
        val selection = vm.deadline?.let { DateUtil.toPickerSelection(it) }
            ?: MaterialDatePicker.todayInUtcMilliseconds()
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.pick_deadline)
            .setSelection(selection)
            .build()
        picker.addOnPositiveButtonClickListener { utc ->
            val local = DateUtil.endOfDayFromPicker(utc)
            vm.deadline = local
            binding.etDeadline.setText(DateUtil.format(local))
            binding.tilDeadline.error = null
        }
        picker.show(supportFragmentManager, "deadline")
    }

    private fun attemptSave(editId: String?) {
        val title = binding.etTitle.text.toString().trim()
        binding.tilTitle.error = null
        binding.tilCourse.error = null
        binding.tilDeadline.error = null
        binding.tvError.visibility = View.GONE

        var valid = true
        if (title.isEmpty()) {
            binding.tilTitle.error = getString(R.string.error_required); valid = false
        }
        val course = vm.selectedCourse
        if (course == null) {
            binding.tilCourse.error = getString(
                if (vm.courses.value.isNullOrEmpty()) R.string.error_no_course else R.string.error_choose_course
            )
            valid = false
        }
        val deadline = vm.deadline
        if (deadline == null) {
            binding.tilDeadline.error = getString(R.string.error_choose_deadline); valid = false
        }
        if (!valid) return

        if (!NetworkUtil.isOnline(this)) {
            binding.tvError.setText(R.string.error_network)
            binding.tvError.visibility = View.VISIBLE
            return
        }

        vm.save(
            Tugas(
                id = editId ?: vm.newId(),
                judul = title,
                deskripsi = binding.etDescription.text.toString().trim(),
                deadline = deadline!!,
                prioritas = binding.actPriority.text.toString(),
                selesai = binding.cbDone.isChecked,
                courseId = course!!.id,
                courseName = course.nama
            )
        )
    }

    private fun render(state: UiState) {
        val loading = state is UiState.Loading
        binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !loading
        when (state) {
            is UiState.Success -> {
                vm.pending?.let { ReminderScheduler.schedule(applicationContext, it) }
                Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
                finish()
            }
            is UiState.Error -> {
                binding.tvError.setText(state.message)
                binding.tvError.visibility = View.VISIBLE
            }
            else -> {}
        }
    }
}
