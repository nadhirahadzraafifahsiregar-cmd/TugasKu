package com.example.tugasku.ui.task

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.tugasku.R
import com.example.tugasku.data.DataRepository
import com.example.tugasku.data.MataKuliah
import com.example.tugasku.data.Tugas
import com.example.tugasku.ui.main.UiState
import com.google.firebase.firestore.ListenerRegistration

/** Menyimpan state form (tidak hilang saat layar diputar). */
class TaskFormViewModel : ViewModel() {
    private val repo = DataRepository()

    val courses = MutableLiveData<List<MataKuliah>>(emptyList())
    val editing = MutableLiveData<Tugas?>(null)
    val state = MutableLiveData<UiState>(UiState.Idle)

    var selectedCourse: MataKuliah? = null
    var deadline: Long? = null
    var filled = false
    var pending: Tugas? = null
    private var loadedId: String? = null

    private val reg: ListenerRegistration = repo.listenMataKuliah { list ->
        if (list != null) courses.value = list
    }

    fun newId(): String = repo.newTugasId()

    fun loadForEdit(id: String) {
        if (loadedId == id) return
        loadedId = id
        repo.getTugas(id) { editing.value = it }
    }

    fun save(t: Tugas) {
        pending = t
        state.value = UiState.Loading
        repo.saveTugas(t) { e ->
            state.value = if (e == null) UiState.Success else UiState.Error(R.string.error_save)
        }
    }

    override fun onCleared() {
        reg.remove()
    }
}
