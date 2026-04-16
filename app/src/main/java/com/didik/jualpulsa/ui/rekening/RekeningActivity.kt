package com.didik.jualpulsa.ui.rekening

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.didik.jualpulsa.databinding.ActivityRekeningBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.didik.jualpulsa.databinding.DialogAddRekeningBinding

class RekeningActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRekeningBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRekeningBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        binding.fabAddRekening.setOnClickListener {
            showAddRekeningDialog()
        }
    }

    private fun showAddRekeningDialog() {
        val dialogBinding = DialogAddRekeningBinding.inflate(layoutInflater)
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Tambah Rekening Baru")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val bankName = dialogBinding.spnBank.selectedItem?.toString() ?: ""
                val accNumber = dialogBinding.etAccountNumber.text.toString()
                val accHolder = dialogBinding.etAccountHolder.text.toString()
                
                // Logika simpan ke API di sini
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
