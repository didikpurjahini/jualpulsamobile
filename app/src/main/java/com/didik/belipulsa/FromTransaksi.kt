package com.didik.belipulsa

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.helper.*
import com.didik.belipulsa.model.ResponseRateAndPayment
import com.google.gson.Gson
import kotlinx.android.synthetic.main.activity_from_transaksi.*
import org.json.JSONObject

class FromTransaksi : AppCompatActivity() {
    lateinit var adapterSpinnerSatuan: ArrayAdapter<String>
    var progressDialog: ProgressDialog? = null
    var listSatuan = mutableListOf<String>()
    var id = ""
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

        btnSend.setOnClickListener {


            when {
//                spnSatuan. -> {
//                    See.toast(this, "Pilihan bank Belum dipilih")
//                    return@setOnClickListener
//                }
                Etnominal.editText?.editableText.toString().isEmpty() -> {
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

                else -> {
                    var bank = spnSatuan.selectedItem as String
                    sendMessage(
                        "Nominal : ${Etnominal.editText?.editableText.toString()} \n" +
                                "Provider : $menu \n" +
                                "Nomor Pengirim : ${EtNoPengirim.editText?.editableText.toString()} \n" +
                                "Bank : $bank \n" +
                                "NoRek : ${EtnoRekening.editText?.editableText.toString()} \n" +
                                "Atas Nama : ${EtAtasNama.editText?.editableText.toString()}"
                    )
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
                        val data = Gson().fromJson(respon, ResponseRateAndPayment::class.java).data
                        if (data != null) {
                            data.rate_id?.map {
                                if (it != null) {
                                    imgFotoOperator.setImageUrl(Cons.BASE_URL_IMAGE + it.icon_provider)
                                    tvNominalOne.text = "Rp. ${it.nominal_one}"
                                    tvNominalTwo.text = "Rp. ${it.nominal_two}"
                                    tvNominalThree.text = "Rp. " + it.nominal_three
                                    tvRateOne.text = it.rate_one + "%"
                                    tvRateTwo.text = it.rate_two + "%"
                                    tvRateThree.text = it.rate_three + "%"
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
        var toNumber = "+62 89686590608" // contains spaces.

        toNumber = toNumber.replace("+", "").replace(" ", "")

        val sendIntent = Intent("android.intent.action.MAIN")
        sendIntent.putExtra("jid", "$toNumber@s.whatsapp.net")
        sendIntent.putExtra(Intent.EXTRA_TEXT, message)
        sendIntent.action = Intent.ACTION_SEND
        sendIntent.setPackage("com.whatsapp")
        sendIntent.type = "text/plain"
//        Checking whether whatsapp is installed or not
        if (intent.resolveActivity(packageManager) == null) {
            Toast.makeText(
                this,
                "Silahkan Install Whatsapp dahulu.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        startActivity(sendIntent)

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