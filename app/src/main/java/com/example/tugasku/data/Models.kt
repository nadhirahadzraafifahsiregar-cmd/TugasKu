package com.example.tugasku.data

import com.google.firebase.firestore.DocumentId

data class MataKuliah(
    @DocumentId val id: String = "",
    val nama: String = "",
    val dosen: String = "",
    val hari: String = "",
    val jam: String = "",
    val ruangan: String = ""
)

data class Tugas(
    @DocumentId val id: String = "",
    val judul: String = "",
    val deskripsi: String = "",
    val deadline: Long = 0L,
    val prioritas: String = "Sedang",
    val selesai: Boolean = false,
    val courseId: String = "",
    val courseName: String = ""
)
