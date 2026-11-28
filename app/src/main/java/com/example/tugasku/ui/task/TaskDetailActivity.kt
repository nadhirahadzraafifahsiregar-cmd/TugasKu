package com.example.tugasku.ui.task

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.tugasku.R
import com.example.tugasku.data.DataRepository
import com.example.tugasku.data.Tugas
import com.example.tugasku.databinding.ActivityTaskDetailBinding
import com.example.tugasku.notif.ReminderScheduler
import com.example.tugasku.util.DateUtil
import com.example.tugasku.util.applySystemBarsPadding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration

class TaskDetailActivity : AppCompatActivity() {
    companion object { const val EXTRA_ID = "extra_id" }

    private lateinit var binding: ActivityTaskDetailBinding
    private val repo = DataRepository()
    private var registration: ListenerRegistration? = null
    private var current: Tugas? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra(EXTRA_ID)
        if (id == null) { finish(); return }

        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnEdit.setOnClickListener {
            startActivity(Intent(this, TaskFormActivity::class.java).putExtra(TaskFormActivity.EXTRA_ID, id))
        }
        binding.btnToggle.setOnClickListener {
            current?.let {
                val updated = it.copy(selesai = !it.selesai)
                repo.saveTugas(updated) { }
                ReminderScheduler.schedule(applicationContext, updated)
            }
        }
        binding.btnDelete.setOnClickListener { current?.let { confirmDelete(it) } }

        // Memantau dokumen: setelah diedit, tampilan ikut ter-update
        registration = repo.listenTugasById(id) { t ->
            if (t == null) finish() else { current = t; bind(t) }
        }
    }

    private fun bind(t: Tugas) {
        val overdue = !t.selesai && t.deadline < System.currentTimeMillis()
        binding.tvTitle.text = t.judul
        binding.tvCourse.text = getString(R.string.label_course, t.courseName)
        binding.tvDeadline.text = getString(R.string.label_deadline, DateUtil.format(t.deadline))
        binding.tvPriority.text = getString(R.string.label_priority, t.prioritas)
        binding.tvStatus.setText(
            when {
                t.selesai -> R.string.status_done
                overdue -> R.string.status_overdue
                else -> R.string.status_pending
            }
        )
        binding.tvDescription.text = t.deskripsi.ifBlank { getString(R.string.no_description) }
        binding.btnToggle.setText(if (t.selesai) R.string.btn_mark_pending else R.string.btn_mark_done)
    }

    private fun confirmDelete(t: Tugas) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_delete_task_title)
            .setMessage(getString(R.string.dialog_delete_task_msg, t.judul))
            .setNegativeButton(R.string.btn_cancel, null)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                ReminderScheduler.cancel(applicationContext, t.id)
                repo.deleteTugas(t.id)
                finish()
            }
            .show()
    }

    override fun onDestroy() {
        registration?.remove()
        super.onDestroy()
    }
}
