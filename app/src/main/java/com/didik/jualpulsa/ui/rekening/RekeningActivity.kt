package com.didik.jualpulsa.ui.rekening

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.jualpulsa.R
import com.didik.jualpulsa.adapter.RclvRekening
import com.didik.jualpulsa.databinding.ActivityRekeningBinding
import com.didik.jualpulsa.databinding.DialogAddRekeningBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.See
import com.didik.jualpulsa.model.Rekening
import com.didik.jualpulsa.model.ResponsePayment
import com.didik.jualpulsa.model.ResponseRekening
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import org.json.JSONObject

class RekeningActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRekeningBinding
    private lateinit var progressDialog: Dialog
    private var userId: String = ""
    private var token: String = ""
    private var baseUrl: String = ""

    private var selectedPaymentId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRekeningBinding.inflate(layoutInflater)
        setContentView(binding.root)

        progressDialog = MyUtil.progressDialog(this)
        userId = MyUtil.getPreferencesUtil(this).getString("user_id", "") ?: ""
        token = MyUtil.getPreferencesUtil(this).getString(Cons.TOKEN, "") ?: ""
        baseUrl = MyUtil.getPreferencesUtil(this).getString(Cons.base_url, Cons.BASE_URL) ?: Cons.BASE_URL

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        binding.fabAddRekening.setOnClickListener {
            showAddRekeningDialog()
        }

        getRekeningList()
    }

    private fun getRekeningList() {
        progressDialog.show()
        AndroidNetworking.post(baseUrl + Cons.URLlist_rekening)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .addBodyParameter("id_users_tb", userId)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog.dismiss()
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        val data = Gson().fromJson(response.toString(), ResponseRekening::class.java).data
                        setupRecyclerView(data)
                    } else {
                        binding.rvRekening.adapter = null
                        See.toast(this@RekeningActivity, response?.optString(Cons.API_MESSAGE) ?: "Gagal memuat data")
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog.dismiss()
                    See.log("List Rekening Error: ${anError?.errorDetail}")
                }
            })
    }

    private fun setupRecyclerView(list: List<Rekening>) {
        binding.rvRekening.apply {
            layoutManager = LinearLayoutManager(this@RekeningActivity)
            adapter = RclvRekening(this@RekeningActivity, list, { rekening ->
                showEditRekeningDialog(rekening)
            }, { rekening ->
                showDeleteConfirmDialog(rekening)
            })
        }
    }

    private fun showDeleteConfirmDialog(rekening: Rekening) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Rekening")
            .setMessage("Apakah Anda yakin ingin menghapus rekening ${rekening.paymentTbNamePay} - ${rekening.noRekening}?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteRekening(rekening.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteRekening(id: Int) {
        progressDialog.show()
        AndroidNetworking.post(baseUrl + Cons.URLdelete_rekening)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .addBodyParameter("id", id.toString())
            .addBodyParameter("id_users_tb", userId)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog.dismiss()
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        See.toast(this@RekeningActivity, "Rekening berhasil dihapus")
                        getRekeningList()
                    } else {
                        See.toast(this@RekeningActivity, response?.optString(Cons.API_MESSAGE) ?: "Gagal menghapus")
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog.dismiss()
                    See.log("Delete Rekening Error: ${anError?.errorDetail}")
                }
            })
    }

    private fun showAddRekeningDialog() {
        selectedPaymentId = -1

        val dialogBinding = DialogAddRekeningBinding.inflate(layoutInflater)
        loadPaymentList(dialogBinding)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Tambah Rekening Baru")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            val btnSimpan = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val btnBatal = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            btnSimpan.setTextColor(
                ContextCompat.getColor(this, R.color.colorPrimary)
            )
            btnBatal.setTextColor(
                ContextCompat.getColor(this, R.color.colorPrimaryDark)
            )

            btnSimpan.setOnClickListener {
                val accNumber =
                    dialogBinding.etAccountNumber.text.toString().trim()
                val accHolder =
                    dialogBinding.etAccountHolder.text.toString().trim()

                when {
                    selectedPaymentId == -1 -> {
                        See.toast(this, "Silakan pilih bank atau metode pembayaran")
                    }

                    accNumber.isEmpty() -> {
                        dialogBinding.etAccountNumber.error =
                            "Nomor rekening wajib diisi"
                        dialogBinding.etAccountNumber.requestFocus()
                    }

                    accHolder.isEmpty() -> {
                        dialogBinding.etAccountHolder.error =
                            "Nama pemilik rekening wajib diisi"
                        dialogBinding.etAccountHolder.requestFocus()
                    }

                    else -> {
                        addRekening(
                            selectedPaymentId,
                            accNumber,
                            accHolder
                        )
                        dialog.dismiss()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun showEditRekeningDialog(rekening: Rekening) {
        selectedPaymentId = rekening.idPaymentTb

        val dialogBinding = DialogAddRekeningBinding.inflate(layoutInflater)

        dialogBinding.etAccountNumber.setText(rekening.noRekening)
        dialogBinding.etAccountHolder.setText(rekening.namaRekening)

        loadPaymentList(dialogBinding, rekening.idPaymentTb)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Edit Rekening")
            .setView(dialogBinding.root)
            .setPositiveButton("Update", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            val btnUpdate = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val btnBatal = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            btnUpdate.setTextColor(
                ContextCompat.getColor(this, R.color.colorPrimary)
            )
            btnBatal.setTextColor(
                ContextCompat.getColor(this, R.color.colorPrimaryDark)
            )

            btnUpdate.setOnClickListener {
                val accNumber =
                    dialogBinding.etAccountNumber.text.toString().trim()
                val accHolder =
                    dialogBinding.etAccountHolder.text.toString().trim()

                when {
                    selectedPaymentId == -1 -> {
                        See.toast(this, "Silakan pilih bank atau metode pembayaran")
                    }

                    accNumber.isEmpty() -> {
                        dialogBinding.etAccountNumber.error =
                            "Nomor rekening wajib diisi"
                        dialogBinding.etAccountNumber.requestFocus()
                    }

                    accHolder.isEmpty() -> {
                        dialogBinding.etAccountHolder.error =
                            "Nama pemilik rekening wajib diisi"
                        dialogBinding.etAccountHolder.requestFocus()
                    }

                    else -> {
                        updateRekening(
                            rekening.id,
                            selectedPaymentId,
                            accNumber,
                            accHolder
                        )
                        dialog.dismiss()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun loadPaymentList(dialogBinding: DialogAddRekeningBinding, initialId: Int? = null) {
        AndroidNetworking.post(baseUrl + Cons.URLpayment_list)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        try {
                            val payments = Gson().fromJson(response.toString(), ResponsePayment::class.java).data
                            val listSatuan = mutableListOf<String>()

                            var initialIndex = -1
                            payments.forEachIndexed { index, it ->
                                val costFormatted = try {
                                    MyUtil.numberToCurrency(it.costPay.toDouble())
                                } catch (e: Exception) {
                                    it.costPay
                                }
                                listSatuan.add("${it.namePay} - $costFormatted")
                                if (initialId != null && it.id == initialId) {
                                    initialIndex = index
                                }
                            }

                            val adapter = ArrayAdapter(this@RekeningActivity, android.R.layout.simple_spinner_dropdown_item, listSatuan)
                            dialogBinding.spnBank.adapter = adapter

                            if (initialIndex != -1) {
                                dialogBinding.spnBank.selection = initialIndex
                                selectedPaymentId = payments[initialIndex].id
                            }

                            dialogBinding.spnBank.onItemSelectedListener = object : com.tiper.MaterialSpinner.OnItemSelectedListener {
                                override fun onItemSelected(parent: com.tiper.MaterialSpinner, view: View?, position: Int, id: Long) {
                                    selectedPaymentId = payments[position].id
                                }

                                override fun onNothingSelected(parent: com.tiper.MaterialSpinner) {
                                    selectedPaymentId = -1
                                }
                            }
                        } catch (e: Exception) {
                            See.log("Error processing payment list: ${e.message}")
                        }
                    }
                }

                override fun onError(anError: ANError?) {
                    See.log("Payment List Error: ${anError?.errorDetail}")
                }
            })
    }

    private fun addRekening(paymentId: Int, accountNumber: String, accountHolder: String) {
        progressDialog.show()
        AndroidNetworking.post(baseUrl + Cons.URLadd_rekening)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .addBodyParameter("id_users_tb", userId)
            .addBodyParameter("id_payment_tb", paymentId.toString())
            .addBodyParameter("no_rekening", accountNumber)
            .addBodyParameter("nama_rekening", accountHolder)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog.dismiss()
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        See.toast(this@RekeningActivity, "Rekening berhasil ditambahkan")
                        getRekeningList()
                    } else {
                        See.toast(this@RekeningActivity, response?.optString(Cons.API_MESSAGE) ?: "Gagal menambahkan")
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog.dismiss()
                    See.log("Add Rekening Error: ${anError?.errorDetail}")
                }
            })
    }

    private fun updateRekening(id: Int, paymentId: Int, accountNumber: String, accountHolder: String) {
        progressDialog.show()
        AndroidNetworking.post(baseUrl + Cons.URLupdate_rekening)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .addBodyParameter("id", id.toString())
            .addBodyParameter("id_users_tb", userId)
            .addBodyParameter("id_payment_tb", paymentId.toString())
            .addBodyParameter("no_rekening", accountNumber)
            .addBodyParameter("nama_rekening", accountHolder)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog.dismiss()
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        See.toast(this@RekeningActivity, "Rekening berhasil diupdate")
                        getRekeningList()
                    } else {
                        See.toast(this@RekeningActivity, response?.optString(Cons.API_MESSAGE) ?: "Gagal mengupdate")
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog.dismiss()
                    See.log("Update Rekening Error: ${anError?.errorDetail}")
                }
            })
    }
}
