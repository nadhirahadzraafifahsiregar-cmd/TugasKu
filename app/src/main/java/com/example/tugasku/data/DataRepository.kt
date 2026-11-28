package com.example.tugasku.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

/** Satu-satunya kelas yang bicara ke Firestore. Data tiap user: users/{uid}/courses dan users/{uid}/tasks */
class DataRepository {
    private val db = FirebaseFirestore.getInstance()

    private fun userDoc() = db.collection("users")
        .document(FirebaseAuth.getInstance().currentUser?.uid ?: "anonim")
    private fun courseCol() = userDoc().collection("courses")
    private fun taskCol() = userDoc().collection("tasks")

    fun newTugasId(): String = taskCol().document().id
    fun newMataKuliahId(): String = courseCol().document().id

    // ---------- Mata Kuliah ----------
    fun listenMataKuliah(onResult: (List<MataKuliah>?) -> Unit): ListenerRegistration =
        courseCol().orderBy("nama").addSnapshotListener { snap, e ->
            if (e != null || snap == null) onResult(null)
            else onResult(snap.toObjects(MataKuliah::class.java))
        }

    fun getMataKuliah(id: String, onResult: (MataKuliah?) -> Unit) {
        courseCol().document(id).get()
            .addOnSuccessListener { onResult(it.toObject(MataKuliah::class.java)) }
            .addOnFailureListener { onResult(null) }
    }

    fun saveMataKuliah(m: MataKuliah, onDone: (Exception?) -> Unit) {
        courseCol().document(m.id).set(m).addOnCompleteListener { onDone(it.exception) }
    }

    fun deleteMataKuliah(id: String) {
        courseCol().document(id).delete()
    }

    // ---------- Tugas ----------
    fun listenTugas(onResult: (List<Tugas>?) -> Unit): ListenerRegistration =
        taskCol().orderBy("deadline").addSnapshotListener { snap, e ->
            if (e != null || snap == null) onResult(null)
            else onResult(snap.toObjects(Tugas::class.java))
        }

    fun listenTugasById(id: String, onResult: (Tugas?) -> Unit): ListenerRegistration =
        taskCol().document(id).addSnapshotListener { snap, e ->
            if (e == null) onResult(snap?.toObject(Tugas::class.java))
        }

    fun getTugas(id: String, onResult: (Tugas?) -> Unit) {
        taskCol().document(id).get()
            .addOnSuccessListener { onResult(it.toObject(Tugas::class.java)) }
            .addOnFailureListener { onResult(null) }
    }

    fun saveTugas(t: Tugas, onDone: (Exception?) -> Unit) {
        taskCol().document(t.id).set(t).addOnCompleteListener { onDone(it.exception) }
    }

    fun deleteTugas(id: String) {
        taskCol().document(id).delete()
    }
}
