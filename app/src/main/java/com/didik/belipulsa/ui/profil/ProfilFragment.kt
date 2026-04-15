package com.didik.belipulsa.ui.profil

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.didik.belipulsa.databinding.FragmentProfilBinding
import com.didik.belipulsa.ui.rekening.RekeningActivity
import com.github.dhaval2404.imagepicker.ImagePicker

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Fitur Edit Foto
        binding.btnEditPhoto.setOnClickListener {
            ImagePicker.with(this)
                .crop()
                .compress(1024)
                .maxResultSize(1080, 1080)
                .start()
        }

        // Fitur Edit Nama
        binding.btnEditName.setOnClickListener {
            showEditDialog("Nama Lengkap", binding.tvFullName.text.toString()) { newValue ->
                binding.tvFullName.text = newValue
                // Panggil API Update Profil di sini
            }
        }

        // Fitur Edit Email
        binding.btnEditEmail.setOnClickListener {
            showEditDialog("Email", binding.tvEmail.text.toString()) { newValue ->
                binding.tvEmail.text = newValue
                // Panggil API Update Profil di sini
            }
        }

        // Klik Rekening -> Pindah ke RekeningActivity
        binding.tvBankAccount.parent.let { 
            (it as View).setOnClickListener {
                startActivity(Intent(requireContext(), RekeningActivity::class.java))
            }
        }
        
        // Logout
        binding.btnLogout.setOnClickListener {
            // Logika logout
        }
    }

    private fun showEditDialog(title: String, currentValue: String, onSave: (String) -> Unit) {
        val editText = EditText(requireContext())
        editText.setText(currentValue)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Ubah $title")
            .setView(editText)
            .setPositiveButton("Simpan") { _, _ ->
                val newValue = editText.text.toString()
                if (newValue.isNotEmpty()) {
                    onSave(newValue)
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
