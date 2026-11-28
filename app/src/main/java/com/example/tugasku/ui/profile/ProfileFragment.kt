package com.example.tugasku.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.tugasku.data.AuthRepository
import com.example.tugasku.databinding.FragmentProfileBinding
import com.example.tugasku.notif.ReminderScheduler
import com.example.tugasku.ui.auth.LoginActivity
import com.example.tugasku.ui.main.MainViewModel

class ProfileFragment : Fragment() {

    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!

    private val vm: MainViewModel by activityViewModels()
    private val auth = AuthRepository()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _b = FragmentProfileBinding.inflate(
            inflater,
            container,
            false
        )
        return b.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        // INFORMASI AKUN
        b.tvEmail.text = auth.currentEmail()

        val initial = b.tvEmail.text.toString()
            .trim()
            .firstOrNull()
            ?.uppercaseChar()
            ?.toString() ?: "T"

        b.tvAvatar.text = initial

        // STATISTIK TUGAS
        vm.tasks.observe(viewLifecycleOwner) { list ->

            val now = System.currentTimeMillis()

            val pending = list.count {
                !it.selesai
            }

            val done = list.count {
                it.selesai
            }

            val overdue = list.count {
                !it.selesai && it.deadline < now
            }

            val total = list.size

            val progress = if (total > 0) {
                (done * 100) / total
            } else {
                0
            }

            // UPDATE KARTU STATISTIK
            b.tvPending.text = pending.toString()
            b.tvDone.text = done.toString()
            b.tvOverdue.text = overdue.toString()

            // UPDATE PROGRESS
            b.tvProgress.text = "$progress%"
            b.progressTasks.progress = progress

            // RINGKASAN
            b.tvStats.text =
                "$total tugas tercatat • $done selesai"
        }

        // LOGOUT
        b.btnLogout.setOnClickListener {

            ReminderScheduler.cancelAll(requireContext())

            auth.logout()

            startActivity(
                Intent(
                    requireContext(),
                    LoginActivity::class.java
                )
            )

            requireActivity().finishAffinity()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}