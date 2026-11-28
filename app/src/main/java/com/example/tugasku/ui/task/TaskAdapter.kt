package com.example.tugasku.ui.task

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tugasku.R
import com.example.tugasku.data.Tugas
import com.example.tugasku.databinding.ItemTaskBinding
import com.example.tugasku.util.DateUtil

class TaskAdapter(
    private val onClick: (Tugas) -> Unit
) : ListAdapter<Tugas, TaskAdapter.VH>(Diff) {

    class VH(
        val b: ItemTaskBinding
    ) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(
        holder: VH,
        position: Int
    ) {
        val t = getItem(position)
        val ctx = holder.itemView.context

        val overdue = !t.selesai &&
                t.deadline < System.currentTimeMillis()

        with(holder.b) {

            // DATA TUGAS
            tvTitle.text = t.judul
            tvCourse.text = t.courseName

            tvDeadline.text = ctx.getString(
                R.string.label_deadline,
                DateUtil.format(t.deadline)
            )

            tvPriority.text = ctx.getString(
                R.string.label_priority,
                t.prioritas
            )

            // WARNA PRIORITAS
            val priorityColor: Int
            val priorityBg: Int

            when (t.prioritas) {
                "Tinggi" -> {
                    priorityColor = Color.rgb(221, 83, 104)
                    priorityBg = Color.rgb(255, 234, 239)
                }

                "Rendah" -> {
                    priorityColor = Color.rgb(36, 153, 111)
                    priorityBg = Color.rgb(226, 248, 237)
                }

                else -> {
                    priorityColor = Color.rgb(176, 115, 30)
                    priorityBg = Color.rgb(255, 242, 220)
                }
            }

            // GARIS SAMPING KARTU
            viewPriority.setBackgroundColor(priorityColor)

            // BADGE PRIORITAS
            tvPriority.setTextColor(priorityColor)

            tvPriority.background = roundedBackground(
                priorityBg,
                50f * ctx.resources.displayMetrics.density
            )

            // STATUS TUGAS
            val statusTextColor: Int
            val statusBgColor: Int

            when {
                t.selesai -> {
                    tvStatus.setText(R.string.status_done)

                    statusTextColor = Color.rgb(36, 153, 111)
                    statusBgColor = Color.rgb(226, 248, 237)
                }

                overdue -> {
                    tvStatus.setText(R.string.status_overdue)

                    statusTextColor = Color.rgb(221, 83, 104)
                    statusBgColor = Color.rgb(255, 234, 239)
                }

                else -> {
                    tvStatus.setText(R.string.status_pending)

                    statusTextColor = Color.rgb(203, 116, 55)
                    statusBgColor = Color.rgb(255, 241, 227)
                }
            }

            tvStatus.setTextColor(statusTextColor)

            tvStatus.background = roundedBackground(
                statusBgColor,
                50f * ctx.resources.displayMetrics.density
            )

            // JUDUL DICORET JIKA SELESAI
            tvTitle.paintFlags = if (t.selesai) {
                tvTitle.paintFlags or
                        Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvTitle.paintFlags and
                        Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            // WARNA JUDUL
            tvTitle.setTextColor(
                if (t.selesai) {
                    Color.rgb(145, 157, 179)
                } else {
                    Color.rgb(27, 43, 75)
                }
            )

            // KLIK UNTUK DETAIL TUGAS
            root.setOnClickListener {
                onClick(t)
            }
        }
    }

    private fun roundedBackground(
        backgroundColor: Int,
        radius: Float
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(backgroundColor)
            cornerRadius = radius
        }
    }

    object Diff : DiffUtil.ItemCallback<Tugas>() {

        override fun areItemsTheSame(
            a: Tugas,
            b: Tugas
        ): Boolean {
            return a.id == b.id
        }

        override fun areContentsTheSame(
            a: Tugas,
            b: Tugas
        ): Boolean {
            return a == b
        }
    }
}