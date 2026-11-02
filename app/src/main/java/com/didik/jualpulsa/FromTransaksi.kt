package com.didik.jualpulsa

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.jualpulsa.databinding.ActivityFromTransaksiBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.MyUtil.Companion.getPreferencesUtil
import com.didik.jualpulsa.helper.MyUtil.Companion.numberToCurrency
import com.didik.jualpulsa.helper.See
import com.didik.jualpulsa.model.Rekening
import com.didik.jualpulsa.model.ResponseHitungAturanKirim
import com.didik.jualpulsa.model.ResponseRatePayAdmin
import com.didik.jualpulsa.model.ResponseRekening
import com.didik.jualpulsa.model.ResponseTransaksiNew
import com.didik.jualpulsa.ui.rekening.RekeningActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.tiper.MaterialSpinner
import org.json.JSONObject
import java.net.URLEncoder
import com.didik.jualpulsa.adapter.RekeningSpinnerAdapter

class FromTransaksi : AppCompatActivity() {
    private lateinit var adapterSpinnerRekening: RekeningSpinnerAdapter
    var listRekening = mutableListOf<Rekening>()
    var id = 0

    var no_admin = ""

    var nominal_new_one_min = 0
    var nominal_new_one_max = 0
    var nominal_new_two_min = 0
    var nominal_new_two_max = 0
    var nominal_new_three_min = 0
    var nominal_new_three_max = 0
    var rate_new_one = 0
    var rate_new_two = 0
    var rate_new_three = 0

    var rate = 0
    var result_bagi = 0
    var menu = ""
    private lateinit var binding: ActivityFromTransaksiBinding
    lateinit var progressDialog: Dialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFromTransaksiBinding.inflate(layoutInflater)
        setContentView(binding.root)
        menu = intent.getStringExtra("menu").toString()
        id = intent.getIntExtra("id",0)
        supportActionBar?.title = "Form Transaksi Pulsa $menu"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        See.Companion.log("menu aktif $menu")

        progressDialog = MyUtil.progressDialog(this)

        loadRateId(id)
        loadListRekening()

        adapterSpinnerRekening = RekeningSpinnerAdapter(
            this,
            listRekening
        )

        binding.spnBank.adapter = adapterSpinnerRekening

        binding.spnBank.onItemSelectedListener =
            object : MaterialSpinner.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: MaterialSpinner,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position != -1 && listRekening.isNotEmpty()) {
                        adapterSpinnerRekening.setSelectedItem(position)

                        val selectedRek = listRekening[position]

                        // Data rekening yang dipilih
                        val idRekening = selectedRek.id
                        val idPayment = selectedRek.idPaymentTb
                    }
                }

                override fun onNothingSelected(parent: MaterialSpinner) {
                }
            }

        binding.Etnominal.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                if (s.toString().isNullOrEmpty()) {

                } else {
                    when {
                        s.toString().toInt() < nominal_new_one_min -> {
                            binding.ResultNominal.visibility = View.VISIBLE
                            binding.ResultNominal.text = "Untuk Transaksi nominal Minimal ${
                                MyUtil.numberToCurrency(nominal_new_one_min)
                            }"
                        }

                        s.toString().toInt() >= nominal_new_one_min && s.toString()
                            .toInt() <= nominal_new_one_max -> {
                            binding.ResultNominal.visibility = View.VISIBLE
                            val hasil = s.toString().toInt() * rate_new_one
                            result_bagi = hasil / 100
                            rate = rate_new_one
                            binding.ResultNominal.text =
                                "Jual Pulsa Bayar ${numberToCurrency(result_bagi)}"
                        }

                        s.toString().toInt() >= nominal_new_two_min && s.toString()
                            .toInt() <= nominal_new_two_max -> {
                            binding.ResultNominal.visibility = View.VISIBLE
                            val hasil = s.toString().toInt() * rate_new_two
                            result_bagi = hasil / 100
                            rate = rate_new_two
                            binding.ResultNominal.text =
                                "Jual Pulsa Bayar ${numberToCurrency(result_bagi)}"
                        }

                        s.toString().toInt() >= nominal_new_three_min && s.toString()
                            .toInt() <= nominal_new_three_max -> {
                            binding.ResultNominal.visibility = View.VISIBLE
                            val hasil = s.toString().toInt() * rate_new_three
                            result_bagi = hasil / 100
                            rate = rate_new_three

                            binding.ResultNominal.text =
                                "Jual Pulsa Bayar ${numberToCurrency(result_bagi)}"
                        }

                        s.toString().toInt() > nominal_new_three_max -> {
                            binding.ResultNominal.visibility = View.VISIBLE
                            val hasil = s.toString().toInt() * rate_new_three
                            result_bagi = hasil / 100
                            rate = rate_new_three



                            binding.ResultNominal.text =
                                "Jual Pulsa Bayar ${numberToCurrency(result_bagi)}"
                        }
                    }

                }

            }


            override fun afterTextChanged(s: Editable?) {

            }

        })

        binding.btnSend.setOnClickListener {
            when {
                binding.Etnominal.text.toString().isEmpty() -> {
                    binding.Etnominal.error = "Harus diisi"
                    return@setOnClickListener
                }

                binding.EtNoPengirim.editText?.editableText.toString().isEmpty() -> {
                    binding.EtNoPengirim.error = "Harus diisi"
                    return@setOnClickListener
                }

                listRekening.isEmpty() -> {
                    showPopupRekening()
                    return@setOnClickListener
                }

                binding.spnBank.selection !in listRekening.indices -> {
                    showPopupRekening()
                    return@setOnClickListener
                }

                listRekening[binding.spnBank.selection].noRekening.isBlank() -> {
                    showPopupRekening()
                    return@setOnClickListener
                }

                binding.Etnominal.text.toString().toInt() < nominal_new_one_min -> {
                    binding.Etnominal.error = "minimal transaksi $nominal_new_one_min"
                    return@setOnClickListener
                }

                else -> {
                    sendAturanKirim()
                }
            }
        }


    }

    private fun loadListRekening() {
        val token = getPreferencesUtil(this).getString(Cons.TOKEN, "")
        val url = getPreferencesUtil(this).getString(Cons.base_url, "")
        val userId = getPreferencesUtil(this).getString(Cons.user_id, "")


        AndroidNetworking.post(url + Cons.URLlist_rekening)
            .addHeaders(Cons.AUTHORIZATION, token)
            .addBodyParameter("id_users_tb", userId)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    if (response == null) return

                    See.log("response list rekening: $response")

                    val apiStatus = response.optInt(Cons.API_STATUS, 0)

                    if (apiStatus == Cons.INT_STATUS) {
                        val res = Gson().fromJson(
                            response.toString(),
                            ResponseRekening::class.java
                        )

                        listRekening.clear()

                        if (res.data.isNullOrEmpty()) {
                            See.toast(
                                this@FromTransaksi,
                                "Silahkan buat rekening di menu profil terlebih dahulu"
                            )

                        }

                        listRekening.addAll(res.data)

                        adapterSpinnerRekening.notifyDataSetChanged()

                        if (listRekening.isNotEmpty()) {
                            binding.spnBank.selection = 0
                        }

                    } else {
                        See.log("API list rekening status tidak berhasil: $response")
                    }
                }

                override fun onError(anError: ANError?) {
                    See.log("onError listRekening: ${anError?.errorBody}")
                }
            })
    }

    private fun sendAturanKirim() {
        progressDialog?.show()
        val token = getPreferencesUtil(this).getString(Cons.TOKEN, "")
        val url = MyUtil.getPreferencesUtil(this).getString(Cons.base_url,"")
        AndroidNetworking.post(url+Cons.UrlHitungBiayaKirimm_v2)
            .addHeaders(Cons.AUTHORIZATION, token)
            .addBodyParameter("nominal", binding.Etnominal.text.toString().toInt().toString())
            .addBodyParameter("provider", id.toString())
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog?.dismiss()
                    val respon = response?.toString()
                    See.log("response post aturan : $respon")
                    val json = JSONObject(respon)
                    val apiStatus = json.getInt(Cons.API_STATUS)
                    val apiMessage = json.getString(Cons.API_MESSAGE)
                    if (apiStatus.equals(Cons.INT_STATUS)) {
                        val data = Gson().fromJson(respon, ResponseHitungAturanKirim::class.java)

                        val dialog = Dialog(this@FromTransaksi)
                        val inflate = LayoutInflater.from(this@FromTransaksi)
                            .inflate(R.layout.progress_dialog_popup, null)
                        dialog.setContentView(inflate)

                        val TvClose = inflate.findViewById<TextView>(R.id.TvClose)
                        val BtnBatal = inflate.findViewById<Button>(R.id.BtnBatal)
                        val BtnYa = inflate.findViewById<Button>(R.id.BtnYa)
                        val TvLabelPopUp = inflate.findViewById<TextView>(R.id.TvLabelPopUp)

                        TvLabelPopUp.setText(
                            "Pastikan pulsa anda ${numberToCurrency(data.total)} atau lebih untuk bisa convert ${
                                numberToCurrency(
                                    data.nominal.toInt()
                                )
                            }, \n pulsa sisa setelah transfer minimal ${numberToCurrency(data.sisa_pulsa)}"
                        )

                        BtnBatal.setOnClickListener {
                            dialog.dismiss()
                        }

                        BtnYa.setOnClickListener {
//                            sendDataTransaksi()
                            dialog.dismiss()

                            val dialogb = BottomSheetDialog(this@FromTransaksi)

                            // on below line we are inflating a layout file which we have created.
                            val view = layoutInflater.inflate(R.layout.bottom_sheet_dialog, null)

                            // on below line we are creating a variable for our button
                            // which we are using to dismiss our dialog.
                            val BtnAdmin = view.findViewById<Button>(R.id.BtnAdmin)
                            val TvClose = view.findViewById<TextView>(R.id.TvClose)
                            val BtnAplikasi = view.findViewById<Button>(R.id.BtnAplikasi)

                            // on below line we are adding on click listener
                            // for our dismissing the dialog button.
                            TvClose.setOnClickListener {
                                // on below line we are calling a dismiss
                                // method to close our dialog.
                                dialogb.dismiss()
                            }
                            BtnAdmin.setOnClickListener {
                                sendDataTransaksi(1)
                                dialogb.dismiss()
                            }

                            BtnAplikasi.setOnClickListener {
                                sendDataTransaksi(2)

                                dialogb.dismiss()


                            }
                            // below line is use to set cancelable to avoid
                            // closing of dialog box when clicking on the screen.
                            dialogb.setCancelable(false)

                            // on below line we are setting
                            // content view to our view.
                            dialogb.setContentView(view)

                            // on below line we are calling
                            // a show method to display a dialog.
                            dialogb.show()


                        }




                        TvClose.setOnClickListener {
                            dialog.dismiss()


                        }

                        dialog.setCancelable(false)
//            dialog.window!!.setBackgroundDrawable(
//                ColorDrawable(Color.TRANSPARENT))
                        dialog.show()


                    } else {
                        if (!apiMessage.isNullOrEmpty()) {
                            sendDataTransaksi(1)

                            See.toast(binding.root.context, apiMessage)
                        }
                    }


                }

                override fun onError(anError: ANError?) {
                    progressDialog?.dismiss()
                    val json = JSONObject(anError?.errorBody)
                    val apiMessage = json.getString(Cons.API_MESSAGE)
                    if (apiMessage != null) {
                        if (apiMessage.equals(Cons.FORBIDDEN)) {
                            MyUtil.getToken(this@FromTransaksi)
                        }
                    }

                    See.log("onError fromTransaki errorCode : ${anError?.errorCode}")
                    See.log("onError fromTransaksi errorBody : ${anError?.errorBody}")
                    See.log("onError fromTransaksi errorDetail : ${anError?.errorDetail}")
                }

            })

    }

    private fun sendDataTransaksi(tipe: Int) {
        var bank = ""
        var noRek = ""
        var atasNama = ""

        if (listRekening.isNotEmpty()) {
            val selectedPos = binding.spnBank.selection
            val pos = if (selectedPos != -1 && selectedPos < listRekening.size) selectedPos else 0
            val selectedRek = listRekening[pos]
            bank = selectedRek.paymentTbNamePay
            noRek = selectedRek.noRekening
            atasNama = selectedRek.namaRekening
        } else {
            bank = binding.spnBank.selectedItem?.toString() ?: ""
        }

        progressDialog?.show()
        val token = getPreferencesUtil(this).getString(Cons.TOKEN, "")
        val url = MyUtil.getPreferencesUtil(this).getString(Cons.base_url, "")
        val user_id = MyUtil.getPreferencesUtil(this).getString(Cons.user_id, "").toString()
        AndroidNetworking.post(url + Cons.Urltransaksi_v2)
            .addHeaders(Cons.AUTHORIZATION, token)
            .addBodyParameter(Cons.user_id, user_id)
            .addBodyParameter("provider", id.toString())
            .addBodyParameter("nohp", "${binding.EtNoPengirim.editText?.editableText.toString()}")
            .addBodyParameter("nominal", "${binding.Etnominal.text}")
            .addBodyParameter("rate", "$rate")
            .addBodyParameter("transfer", "$result_bagi")
            .addBodyParameter("tipe", tipe.toString())
            .addBodyParameter("bank", "$bank")
            .addBodyParameter("norekening", noRek)
            .addBodyParameter("atasnama", atasNama)
            .addBodyParameter("noadmin", no_admin)
            .addBodyParameter("status", "PENDING")
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog?.dismiss()
                    val respon = response?.toString()
                    See.log("response post trx : $respon")
                    val json = JSONObject(respon)
                    val apiStatus = json.getInt(Cons.API_STATUS)
                    if (apiStatus.equals(Cons.INT_STATUS)) {

                        val data = Gson().fromJson(respon, ResponseTransaksiNew::class.java)

                        if (data.kode.equals("1")) {

                            if (tipe.equals(1)) {
                                sendMessage(
                                    "Nominal : ${binding.Etnominal.text} \n" +
                                            "Provider : $menu \n" +
                                            "Nomor Pengirim : ${binding.EtNoPengirim.editText?.editableText.toString()} \n" +
                                            "Bank : $bank \n" +
                                            "NoRek : $noRek \n" +
                                            "Atas Nama : $atasNama"
                                )
                             onBackPressed()

                            } else {

                                ShowDial(data.format)
                                See.log("data format {${data.format}}")
                                onBackPressed()
                            }




                        } else {
                            sendMessage(
                                "Nominal : ${binding.Etnominal.text} \n" +
                                        "Provider : $menu \n" +
                                        "Nomor Pengirim : ${binding.EtNoPengirim.editText?.editableText.toString()} \n" +
                                        "Bank : $bank \n" +
                                        "NoRek : $noRek \n" +
                                        "Atas Nama : $atasNama"
                            )
                            onBackPressed()

                        }


                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog?.dismiss()
                    val json = JSONObject(anError?.errorBody)
                    val apiMessage = json.getString(Cons.API_MESSAGE)
                    if (apiMessage != null) {
                        if (apiMessage.equals(Cons.FORBIDDEN)) {
                            MyUtil.getToken(this@FromTransaksi)
                        }
                    }

                    See.log("onError fromTransaki errorCode : ${anError?.errorCode}")
                    See.log("onError fromTransaksi errorBody : ${anError?.errorBody}")
                    See.log("onError fromTransaksi errorDetail : ${anError?.errorDetail}")
                }

            })

    }

    private fun ShowDial(format: String) {
        val encodedPhoneNumber = Uri.encode(format)
        val uri = Uri.parse("tel:$encodedPhoneNumber")
        val intent = Intent(Intent.ACTION_DIAL, uri)
        startActivity(intent)
    }

    private fun loadRateId(id: Int) {
        progressDialog?.show()
        val token = MyUtil.getPreferencesUtil(this).getString(Cons.TOKEN, "")
        val url = MyUtil.getPreferencesUtil(this).getString(Cons.base_url,"")
        AndroidNetworking.post(url+Cons.URLrateid)
            .addHeaders(Cons.AUTHORIZATION, token)
            .addBodyParameter(Cons.NAMA_PROVIDER, id.toString())
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog?.dismiss()
                    val respon = response?.toString()
                    See.log("response load rate : $respon")
                    val json = JSONObject(respon)
                    val apiStatus = json.getInt(Cons.API_STATUS)
                    if (apiStatus.equals(Cons.INT_STATUS)) {
                        val data = Gson().fromJson(respon, ResponseRatePayAdmin::class.java).data

                        if (data != null) {
                            no_admin = data.no_admin.toString()
                            data.rate_id?.map {
                                if (it != null) {
                                    val url_image = MyUtil.getPreferencesUtil(this@FromTransaksi).getString(Cons.base_url_image,"")
                                    binding.imgFotoOperator.setImageUrl(url_image + it.icon_provider)
                                    nominal_new_one_min = it.nominal_new_one_min!!
                                    nominal_new_one_max = it.nominal_new_one_max!!
                                    nominal_new_two_min = it.nominal_new_two_min!!
                                    nominal_new_two_max = it.nominal_new_two_max!!
                                    nominal_new_three_min = it.nominal_new_three_min!!
                                    nominal_new_three_max = it.nominal_new_three_max!!
                                    rate_new_one = it.rate_new_one!!
                                    rate_new_two = it.rate_new_two!!
                                    rate_new_three = it.rate_new_three!!

                                    binding.tvNominalOne.text =
                                        "Rp. $nominal_new_one_min - $nominal_new_one_max"
                                    binding.tvNominalTwo.text =
                                        "Rp. $nominal_new_two_min - $nominal_new_two_max"
                                    binding.tvNominalThree.text =
                                        "Rp. $nominal_new_three_min - $nominal_new_three_max"
                                    binding.tvRateOne.text = "$rate_new_one %"
                                    binding.tvRateTwo.text = "$rate_new_two %"
                                    binding.tvRateThree.text = "$rate_new_three %"

                                }
                            }
                        }
                    } else {
                        See.toast(
                            this@FromTransaksi,
                            "Rate Belum Muncul Silahkan Hubungi Admin. \n Terimakasih"
                        )
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog?.dismiss()
                    val json = JSONObject(anError?.errorBody)
                    val apiMessage = json.getString(Cons.API_MESSAGE)
                    if (apiMessage != null) {
                        if (apiMessage.equals(Cons.FORBIDDEN)) {
                            MyUtil.getToken(this@FromTransaksi)
                        }
                    }

                    See.log("onError fromTransaki errorCode : ${anError?.errorCode}")
                    See.log("onError fromTransaksi errorBody : ${anError?.errorBody}")
                    See.log("onError fromTransaksi errorDetail : ${anError?.errorDetail}")
                }

            })

    }

    private fun showPopupRekening() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Rekening Belum Tersedia")
            .setMessage("Silakan tambahkan nomor rekening terlebih dahulu sebelum melanjutkan transaksi.")
            .setCancelable(false)
            .setNegativeButton("Nanti", null)
            .setPositiveButton("Tambah Rekening") { _, _ ->
                startActivity(
                    Intent(this, RekeningActivity::class.java)
                )
            }
            .show()
    }

    fun sendMessage(message: String) {


        try {
            val intent = Intent(Intent.ACTION_VIEW) // setting action

            val url =
                "https://api.whatsapp.com/send?phone=$no_admin" + "&text=" + URLEncoder.encode(
                    message,
                    "UTF-8"
                )
            intent.data = Uri.parse(url)

            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Silahkan Install Whatsapp dahulu. / silahkan hub call center Beli Pulsa",
                Toast.LENGTH_SHORT
            ).show()
            See.log(e.message.toString())
        }


    }

    override fun onResume() {
        super.onResume()
        loadRateId(id)
        loadListRekening()
    }


    @SuppressLint("GestureBackNavigation")
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return super.onSupportNavigateUp()
    }


}