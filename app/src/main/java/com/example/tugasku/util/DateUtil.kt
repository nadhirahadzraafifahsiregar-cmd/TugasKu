package com.example.tugasku.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtil {
    private val fmt = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    fun format(millis: Long): String = fmt.format(Date(millis))

    /** MaterialDatePicker memberi tanggal dalam UTC; ubah jadi akhir hari (23:59:59) waktu lokal. */
    fun endOfDayFromPicker(utcMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
        return Calendar.getInstance().apply {
            clear()
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 23, 59, 59)
        }.timeInMillis
    }

    /** Kebalikannya: untuk mengisi pilihan awal di date picker. */
    fun toPickerSelection(localMillis: Long): Long {
        val c = Calendar.getInstance().apply { timeInMillis = localMillis }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }
}
