package com.example.ujian

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ujian.data.DatabaseHelper
import com.example.ujian.data.SessionManager
import com.example.ujian.databinding.DialogEditProfileBinding
import com.example.ujian.databinding.FragmentProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        loadUserProfile()

        binding.btnEditProfile.setOnClickListener {
            showEditDialog()
        }

        binding.btnLogout.setOnClickListener {
            sessionManager.clearSession()
            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            activity?.finish()
        }
    }

    private fun loadUserProfile() {
        val user = dbHelper.getUserById(sessionManager.getUserId())
        if (user == null) {
            Toast.makeText(requireContext(), "Data user tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }
        binding.tvUserId.text = "#${user.id}"
        binding.tvUsername.text = user.username
        binding.tvNama.text = user.nama
        binding.tvTelepon.text = user.nomorTelepon
    }

    private fun showEditDialog() {
        val user = dbHelper.getUserById(sessionManager.getUserId()) ?: return
        val dialogBinding = DialogEditProfileBinding.inflate(layoutInflater)
        dialogBinding.etEditNama.setText(user.nama)
        dialogBinding.etEditTelepon.setText(user.nomorTelepon)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Profil")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val newNama = dialogBinding.etEditNama.text?.toString()?.trim().orEmpty()
                val newTelepon = dialogBinding.etEditTelepon.text?.toString()?.trim().orEmpty()
                val newPassword = dialogBinding.etEditPassword.text?.toString().orEmpty()

                if (newNama.isEmpty() || newTelepon.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Nama dan nomor telepon wajib diisi",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (newPassword.isNotEmpty() && newPassword.length < 4) {
                    Toast.makeText(
                        requireContext(),
                        "Password baru minimal 4 karakter",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val updated = dbHelper.updateUser(
                    userId = user.id,
                    nama = newNama,
                    nomorTelepon = newTelepon,
                    newPlainPassword = newPassword.ifEmpty { null }
                )
                if (updated) {
                    Toast.makeText(requireContext(), "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    loadUserProfile()
                } else {
                    Toast.makeText(requireContext(), "Gagal memperbarui profil", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
