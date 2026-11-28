package com.example.tugasku.ui.course

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tugasku.R
import com.example.tugasku.databinding.FragmentCourseListBinding
import com.example.tugasku.ui.main.MainViewModel
import com.example.tugasku.ui.main.UiState

class CourseListFragment : Fragment() {
    private var _b: FragmentCourseListBinding? = null
    private val b get() = _b!!
    private val vm: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _b = FragmentCourseListBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = CourseAdapter { c ->
            startActivity(
                Intent(requireContext(), CourseFormActivity::class.java)
                    .putExtra(CourseFormActivity.EXTRA_ID, c.id)
            )
        }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter
        b.fab.setOnClickListener { startActivity(Intent(requireContext(), CourseFormActivity::class.java)) }

        vm.courses.observe(viewLifecycleOwner) { adapter.submitList(it); updateState() }
        vm.courseState.observe(viewLifecycleOwner) { updateState() }
    }

    private fun updateState() {
        val state = vm.courseState.value
        val list = vm.courses.value.orEmpty()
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
                b.tvEmpty.setText(R.string.empty_courses)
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
