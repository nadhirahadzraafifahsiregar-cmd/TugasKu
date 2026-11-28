package com.example.tugasku.ui.course

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tugasku.R
import com.example.tugasku.data.MataKuliah
import com.example.tugasku.databinding.ItemCourseBinding

class CourseAdapter(private val onClick: (MataKuliah) -> Unit) :
    ListAdapter<MataKuliah, CourseAdapter.VH>(Diff) {

    class VH(val b: ItemCourseBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemCourseBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = getItem(position)
        val ctx = holder.itemView.context
        with(holder.b) {
            tvName.text = c.nama
            tvLecturer.text = c.dosen
            tvSchedule.text = ctx.getString(R.string.course_schedule, c.hari, c.jam)
            tvRoom.text = ctx.getString(R.string.course_room, c.ruangan)
            root.setOnClickListener { onClick(c) }
        }
    }

    object Diff : DiffUtil.ItemCallback<MataKuliah>() {
        override fun areItemsTheSame(a: MataKuliah, b: MataKuliah) = a.id == b.id
        override fun areContentsTheSame(a: MataKuliah, b: MataKuliah) = a == b
    }
}
