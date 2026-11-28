package com.example.tugasku.notif

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.tugasku.data.Tugas
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Menjadwalkan pengingat lokal dengan WorkManager.
 * Waktu pengingat: H-1 pukul 08.00. Jika waktunya sudah lewat tetapi deadline belum,
 * pengingat muncul 1 menit setelah disimpan (berguna untuk demo).
 */
object ReminderScheduler {
    private fun name(id: String) = "reminder_$id"

    fun schedule(context: Context, t: Tugas) {
        val wm = WorkManager.getInstance(context.applicationContext)
        wm.cancelUniqueWork(name(t.id))
        val now = System.currentTimeMillis()
        if (t.selesai || t.deadline <= now) return

        val hMinus1 = Calendar.getInstance().apply {
            timeInMillis = t.deadline
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val trigger = maxOf(hMinus1, now + 60_000)

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(trigger - now, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("id" to t.id, "title" to t.judul, "course" to t.courseName))
            .build()
        wm.enqueueUniqueWork(name(t.id), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, id: String) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(name(id))
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelAllWork()
    }
}
