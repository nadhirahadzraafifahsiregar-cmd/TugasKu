package com.example.tugasku.ui.main

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.tugasku.R
import com.example.tugasku.data.DataRepository
import com.example.tugasku.data.MataKuliah
import com.example.tugasku.data.Tugas
import com.google.firebase.firestore.ListenerRegistration

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    object Success : UiState()
    class Error(@StringRes val message: Int) : UiState()
}

/** Dipakai bersama oleh 3 tab (Tugas, Mata Kuliah, Profil). */
class MainViewModel : ViewModel() {
    companion object {
        const val FILTER_ALL = 0
        const val FILTER_PENDING = 1
        const val FILTER_DONE = 2
    }

    private val repo = DataRepository()
    private val registrations = mutableListOf<ListenerRegistration>()

    private val _tasks = MutableLiveData<List<Tugas>>(emptyList())
    val tasks: LiveData<List<Tugas>> = _tasks
    private val _courses = MutableLiveData<List<MataKuliah>>(emptyList())
    val courses: LiveData<List<MataKuliah>> = _courses

    private val _taskState = MutableLiveData<UiState>(UiState.Loading)
    val taskState: LiveData<UiState> = _taskState
    private val _courseState = MutableLiveData<UiState>(UiState.Loading)
    val courseState: LiveData<UiState> = _courseState

    val query = MutableLiveData("")
    val statusFilter = MutableLiveData(FILTER_ALL)
    val filteredTasks = MediatorLiveData<List<Tugas>>()

    init {
        registrations += repo.listenTugas { list ->
            if (list != null) {
                _tasks.value = list
                _taskState.value = UiState.Success
            } else _taskState.value = UiState.Error(R.string.error_load)
        }
        registrations += repo.listenMataKuliah { list ->
            if (list != null) {
                _courses.value = list
                _courseState.value = UiState.Success
            } else _courseState.value = UiState.Error(R.string.error_load)
        }
        filteredTasks.addSource(_tasks) { applyFilter() }
        filteredTasks.addSource(query) { applyFilter() }
        filteredTasks.addSource(statusFilter) { applyFilter() }
    }

    private fun applyFilter() {
        val q = query.value.orEmpty().trim().lowercase()
        val f = statusFilter.value ?: FILTER_ALL
        filteredTasks.value = _tasks.value.orEmpty().filter { t ->
            val statusOk = when (f) {
                FILTER_PENDING -> !t.selesai
                FILTER_DONE -> t.selesai
                else -> true
            }
            val queryOk = q.isEmpty() || t.judul.lowercase().contains(q) || t.courseName.lowercase().contains(q)
            statusOk && queryOk
        }
    }

    override fun onCleared() {
        registrations.forEach { it.remove() }
    }
}
