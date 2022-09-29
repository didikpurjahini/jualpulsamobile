package com.didik.belipulsa

import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.helper.*
import com.didik.belipulsa.model.ResponseRatePayAdmin
import com.google.gson.Gson
import kotlinx.android.synthetic.main.activity_from_transaksi.*
import org.json.JSONObject
import java.net.URLEncoder

class FromTransaksi : AppCompatActivity() {
    lateinit var adapterSpinnerSatuan: ArrayAdapter<String>
    var progressDialog: ProgressDialog? = null
    var listSatuan = mutableListOf<String>()
    var id = ""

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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_from_transaksi)
        val menu = intent.getStringExtra("menu")
        id = intent.getStringExtra("id").toString()
        supportActionBar?.title = "Form Transaksi Pulsa $menu"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        See.Companion.log("menu aktif $menu")

        progressDialog = ProgressDialog(this)
        progressDialog!!.setTitle("Proses")
        progressDialog!!.setMessage("Mohon Menunggu...")
        progressDialog!!.setProgressStyle(ProgressDialog.STYLE_SPINNER)
        progressDialog!!.setCancelable(false)
        progressDialog!!.isIndeterminate = true

        loadRateId(id)



        adapterSpinnerSatuan = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            listSatuan
        )

        spnSatuan.adapter = adapterSpinnerSatuan

        Etnominal.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                if (s.toString().isNullOrEmpty()) {

                } else {
                    when {
                        s.toString().toInt() < nominal_new_one_min -> {
                            ResultNominal.visibility = View.VISIBLE
                            ResultNominal.text = "Untuk Transaksi nominal Minimal ${numberToCurrency(nominal_new_one_min)}"
                        }
                        s.toString().toInt() >= nominal_new_one_min && s.toString()
                            .toInt() <= nominal_new_one_max -> {
                            ResultNominal.visibility = View.VISIBLE
                            val hasil = s.toString().toInt() * rate_new_one
                             result_bagi = hasil / 100
                              rate = rate_new_one
                            ResultNominal.text =
                                "Beli Pulsa Bayar ${numberToCurrency(result_bagi)}"
                        }
                        s.toString().toInt() >= nominal_new_two_min  && s.toString()
                            .toInt() <= nominal_new_two_max -> {
                            ResultNominal.visibility = View.VISIBLE
                            val hasil = s.toString().toInt() * rate_new_two
                            result_bagi = hasil / 100
                            rate = rate_new_two
                            ResultNominal.text =
                                "Beli Pulsa Bayar ${numberToCurrency(result_bagi)}"
                        }
                         s.toString().toInt() >= nominal_new_three_min && s.toString()
                            .toInt() <= nominal_new_three_max -> {
                            ResultNominal.visibility = View.VISIBLE
                             val hasil = s.toString().toInt() * rate_new_three
                             result_bagi = hasil / 100
                             rate= rate_new_three

                             ResultNominal.text =
                                 "Beli Pulsa Bayar ${numberToCurrency(result_bagi)}"
                        }

                        s.toString().toInt() > nominal_new_three_max -> {
                            ResultNominal.visibility = View.VISIBLE
                            val hasil = s.toString().toInt() * rate_new_three
                            result_bagi = hasil / 100
                            rate = rate_new_three



                            ResultNominal.text =
                                "Beli Pulsa Bayar ${numberToCurrency(result_bagi)}"
                        }
                    }

                }

            }


            override fun afterTextChanged(s: Editable?) {

            }

        })

        btnSend.setOnClickListener {


            when {
//                spnSatuan. -> {
//                    See.toast(this, "Pilihan bank Belum dipilih")
//                    return@setOnClickListener
//                }
                Etnominal.text.toString().isEmpty() -> {
                    Etnominal.error = "Harus diisi"
                    return@setOnClickListener
                }
                EtNoPengirim.editText?.editableText.toString().isEmpty() -> {
                    EtNoPengirim.error = "Harus diisi"
                    return@setOnClickListener
                }
                EtnoRekening.editText?.editableText.toString().isEmpty() -> {
                    EtnoRekening.error = "Harus diisi"
                    return@setOnClickListener
                }
                EtAtasNama.editText?.editableText.toString().isEmpty() -> {
                    EtAtasNama.error = "harus di isi"
                    return@setOnClickListener
                }
                Etnominal.text.toString().toInt() < nominal_new_one_min -> {
                    Etnominal.error = "minimal transaksi $nominal_new_one_min"
                    return@setOnClickListener
                }

                else -> {
                    var bank = spnSatuan.selectedItem as String
                    progressDialog?.show()
                    val token = getPreferencesUtil(this).getString(Cons.TOKEN, "")

                    AndroidNetworking.post(Cons.UrlTransaksi)
                        .addHeaders(Cons.AUTHORIZATION, token)
                        .addBodyParameter("nohp","${EtNoPengirim.editText?.editableText.toString()}" )
                        .addBodyParameter("nominal", "${Etnominal.text}")
                        .addBodyParameter("rate", "$rate")
                        .addBodyParameter("transfer","$result_bagi")
                        .addBodyParameter("bank","$bank")
                        .addBodyParameter("norekening","${EtnoRekening.editText?.editableText.toString()}")
                        .addBodyParameter("atasnama","${EtAtasNama.editText?.editableText.toString()}")
                        .addBodyParameter("noadmin",no_admin)
                        .addBodyParameter("status","PENDING")
                        .setPriority(Priority.HIGH)
                        .build()
                        .getAsJSONObject(object : JSONObjectRequestListener{
                            override fun onResponse(response: JSONObject?) {
                                progressDialog?.dismiss()
                                val respon = response?.toString()
                                See.log("response post trx : $respon")
                                val json = JSONObject(respon)
                                val apiStatus = json.getInt(Cons.API_STATUS)
                                if (apiStatus.equals(Cons.INT_STATUS)) {
                                    sendMessage(
                                        "Nominal : ${Etnominal.text.toString()} \n" +
                                                "Provider : $menu \n" +
                                                "Nomor Pengirim : ${EtNoPengirim.editText?.editableText.toString()} \n" +
                                                "Bank : $bank \n" +
                                                "NoRek : ${EtnoRekening.editText?.editableText.toString()} \n" +
                                                "Atas Nama : ${EtAtasNama.editText?.editableText.toString()}"
                                    )
                                }
                            }

                            override fun onError(anError: ANError?) {
                                progressDialog?.dismiss()
                                val json = JSONObject(anError?.errorBody)
                                val apiMessage = json.getString(Cons.API_MESSAGE)
                                if (apiMessage != null) {
                                    if (apiMessage.equals(Cons.FORBIDDEN)) {
                                        getToken(this@FromTransaksi)
                                    }
                                }

                                See.log("onError fromTransaki errorCode : ${anError?.errorCode}")
                                See.log("onError fromTransaksi errorBody : ${anError?.errorBody}")
                                See.log("onError fromTransaksi errorDetail : ${anError?.errorDetail}")
                            }

                        })


                }

            }


        }


    }

    private fun loadRateId(id: String?) {
        progressDialog?.show()
        val token = getPreferencesUtil(this).getString(Cons.TOKEN, "")
        AndroidNetworking.post(Cons.URLrateid)
            .addHeaders(Cons.AUTHORIZATION, token)
            .addBodyParameter(Cons.NAMA_PROVIDER, id)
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
                                    imgFotoOperator.setImageUrl(Cons.BASE_URL_IMAGE + it.icon_provider)
                                    nominal_new_one_min = it.nominal_new_one_min!!
                                    nominal_new_one_max = it.nominal_new_one_max!!
                                    nominal_new_two_min = it.nominal_new_two_min!!
                                    nominal_new_two_max = it.nominal_new_two_max!!
                                    nominal_new_three_min = it.nominal_new_three_min!!
                                    nominal_new_three_max = it.nominal_new_three_max!!
                                    rate_new_one = it.rate_new_one!!
                                    rate_new_two = it.rate_new_two!!
                                    rate_new_three = it.rate_new_three!!

                                    tvNominalOne.text =
                                        "Rp. $nominal_new_one_min - $nominal_new_one_max"
                                    tvNominalTwo.text =
                                        "Rp. $nominal_new_two_min - $nominal_new_two_max"
                                    tvNominalThree.text =
                                        "Rp. $nominal_new_three_min - $nominal_new_three_max"
                                    tvRateOne.text = "$rate_new_one %"
                                    tvRateTwo.text = "$rate_new_two %"
                                    tvRateThree.text = "$rate_new_three %"

                                }
                            }
                            val dataPay = data.payment
                            listSatuan.clear()
                            dataPay?.forEach {
                                if (it != null) {
                                    listSatuan.add(it.name_pay + " - " + it.cost_pay)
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
                            getToken(this@FromTransaksi)
                        }
                    }

                    See.log("onError fromTransaki errorCode : ${anError?.errorCode}")
                    See.log("onError fromTransaksi errorBody : ${anError?.errorBody}")
                    See.log("onError fromTransaksi errorDetail : ${anError?.errorDetail}")
                }

            })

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
    }


    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return super.onSupportNavigateUp()
    }


}