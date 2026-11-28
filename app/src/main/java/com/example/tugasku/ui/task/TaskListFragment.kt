package com.example.tugasku.ui.task

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tugasku.R
import com.example.tugasku.databinding.FragmentTaskListBinding
import com.example.tugasku.ui.main.MainViewModel
import com.example.tugasku.ui.main.UiState

class TaskListFragment : Fragment() {
    private var _b: FragmentTaskListBinding? = null
    private val b get() = _b!!
    private val vm: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _b = FragmentTaskListBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = TaskAdapter { t ->
            startActivity(
                Intent(requireContext(), TaskDetailActivity::class.java)
                    .putExtra(TaskDetailActivity.EXTRA_ID, t.id)
            )
        }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter
        b.fab.setOnClickListener { startActivity(Intent(requireContext(), TaskFormActivity::class.java)) }

        // Pencarian
        b.searchView.setQuery(vm.query.value, false)
        b.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                vm.query.value = newText.orEmpty()
                return true
            }
        })

        // Filter status
        b.chipGroup.check(
            when (vm.statusFilter.value) {
                MainViewModel.FILTER_PENDING -> R.id.chipPending
                MainViewModel.FILTER_DONE -> R.id.chipDone
                else -> R.id.chipAll
            }
        )
        b.chipGroup.setOnCheckedStateChangeListener { _, ids ->
            vm.statusFilter.value = when (ids.firstOrNull()) {
                R.id.chipPending -> MainViewModel.FILTER_PENDING
                R.id.chipDone -> MainViewModel.FILTER_DONE
                else -> MainViewModel.FILTER_ALL
            }
        }

        vm.filteredTasks.observe(viewLifecycleOwner) { adapter.submitList(it); updateState() }
        vm.taskState.observe(viewLifecycleOwner) { updateState() }
    }

    private fun updateState() {
        val state = vm.taskState.value
        val list = vm.filteredTasks.value.orEmpty()
        b.progress.visibility = View.GONE
        b.rv.visibility = View.GONE
        b.tvEmpty.visibility = View.GONE
        when {
            state is UiState.Loading -> b.progress.visibility = View.VISIBLE
            state is UiState.Error -> {
                b.tvEmpty.setText(state.message)
                b.tvEmpty.visibility = View.VISIBLE
            }
            list.isEmpty() -> {
                b.tvEmpty.setText(if (vm.tasks.value.isNullOrEmpty()) R.string.empty_tasks else R.string.not_found)
                b.tvEmpty.visibility = View.VISIBLE
            }
            else -> b.rv.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
