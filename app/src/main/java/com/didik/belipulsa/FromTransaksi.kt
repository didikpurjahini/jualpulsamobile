package com.didik.belipulsa

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import com.didik.belipulsa.databinding.ActivityMainBinding
import com.didik.belipulsa.helper.See
import kotlinx.android.synthetic.main.activity_from_transaksi.*

class FromTransaksi : AppCompatActivity() {
    lateinit var adapterSpinnerSatuan: ArrayAdapter<String>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_from_transaksi)
        val menu = intent.getStringExtra("menu")
        supportActionBar?.title = "Form Transaksi Pulsa $menu"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        See.Companion.log("menu aktif $menu")


        val listSatuan = mutableListOf<String>()
//        listSatuan.add(Bank("BRI", "Free"))
//        listSatuan.add(Bank("BNI","Free"))
//        listSatuan.add(Bank("BCA","1000"))
        listSatuan.add("BRI - Free")
        listSatuan.add("BNI - Free")
        listSatuan.add("BCA - 1000")
        adapterSpinnerSatuan = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            listSatuan
        )

        spnSatuan.adapter = adapterSpinnerSatuan

        btnSend.setOnClickListener {
            val bank = spnSatuan.selectedItem as String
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


    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return super.onSupportNavigateUp()
    }


}