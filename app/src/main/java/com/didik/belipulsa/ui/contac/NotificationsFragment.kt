package com.didik.belipulsa.ui.contac

import android.app.Activity
import android.app.Dialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.R
import com.didik.belipulsa.adapter.RclvItemContac
import com.didik.belipulsa.databinding.FragmentNotificationsBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.MyUtil
import com.didik.belipulsa.helper.See
import com.didik.belipulsa.model.Contac
import com.didik.belipulsa.model.ResponseContac
import com.google.gson.Gson
import org.json.JSONObject
import java.net.URLEncoder


class NotificationsFragment : Fragment() {
    private var _binding: FragmentNotificationsBinding? = null
    lateinit var progressDialog: Dialog
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    lateinit var contexts: Context
    var nohp =""
    lateinit var btncs : Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val notificationsViewModel =
            ViewModelProvider(this).get(NotificationsViewModel::class.java)

        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        val root: View = binding.root
        btncs = binding.btncs

        val textView: TextView = binding.textNotifications
        val RvContac: RecyclerView = binding.RvContac
        contexts = binding.root.context

        progressDialog = MyUtil.progressDialog(binding.root.context)


        loadContac()

        var listMenu: MutableList<Contac>
        var colSpan = 1
        listMenu = mutableListOf(
            Contac(R.drawable.ic_baseline_mark_email_read_24, "Email", "belipulsadigital@gmail.com"),
            Contac(R.drawable.ic_baseline_web_24, "Website", "www.belipulsadigital.com"),
            Contac(R.drawable.ic_baseline_contact_phone_24, "Phone", "+6289686590700")

        )

//        RvContac.apply {
//            adapter = RclvItemContac(contexts, listMenu)
//            layoutManager = GridLayoutManager(contexts, colSpan)
//            setHasFixedSize(true)
//        }

//        btncs.setOnClickListener {
//
//        }




        notificationsViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }
        return root
    }

    private fun loadContac() {
        val token = MyUtil.getPreferencesUtil(binding.root.context).getString(Cons.TOKEN, "")
        progressDialog?.show()
        val url = MyUtil.getPreferencesUtil(binding.root.context).getString(Cons.base_url,"")
        AndroidNetworking.post(url+Cons.URLcontac_list)
            .addHeaders(Cons.AUTHORIZATION, token)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog?.dismiss()
                    val respon = response?.toString()
                    See.log("response rate : $respon")
                    val json = JSONObject(respon)
                    val apiStatus = json.getInt(Cons.API_STATUS)
                    if (apiStatus.equals(Cons.INT_STATUS)) {
                        val data = Gson().fromJson(respon, ResponseContac::class.java).data
                        if (data.isNullOrEmpty()) {

                        } else {
                            data.forEach {
                                if (it != null) {
                                    if (it.id!!.equals("4")) {
                                        nohp = it.subject_contact.toString()
                                        var message = it.detail_contact

                                        if (nohp.isNullOrEmpty()) {
                                            btncs.visibility = View.INVISIBLE
                                        } else {
                                            btncs.visibility = View.VISIBLE
                                            btncs.setOnClickListener {
                                                sendMessage(message.toString(),nohp)
                                            }
                                        }


                                    }

                                }
                            }
                            binding.RvContac.apply {
                                adapter = RclvItemContac(binding.root.context, data)
                                layoutManager = GridLayoutManager(binding.root.context, 1)
                                setHasFixedSize(true)
                            }

                        }
                    } else {
                        See.toast(
                            binding.root.context,
                            "Kontak Belum di tampilkan atau data Belum ada."
                        )
                    }

                }

                override fun onError(anError: ANError?) {
                    progressDialog?.dismiss()
                    val json = JSONObject(anError?.errorBody)
                    val apiMessage = json.getString(Cons.API_MESSAGE)
                    if (apiMessage != null) {
                        if (apiMessage.equals(Cons.FORBIDDEN)) {
                            MyUtil.getToken(binding.root.context as Activity)
                        }
                    }
                    See.toast(binding.root.context, "Mohon Cek internet anda!/ Hub Cs Beli Pulsa.")
                    See.log("onError hitHOme errorCode : ${anError?.errorCode}")
                    See.log("onError hitHOme errorBody : ${anError?.errorBody}")
                    See.log("onError hitHOme errorDetail : ${anError?.errorDetail}")
                }

            })

    }

    fun sendMessage(message: String,nohp:String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW) // setting action

            val url =
                "https://api.whatsapp.com/send?phone=${nohp}" + "&text=" + URLEncoder.encode(
                    message,
                    "UTF-8"
                )
            intent.data = Uri.parse(url)

            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                contexts,
                "Silahkan Install Whatsapp dahulu. / silahkan hub call center Beli Pulsa",
                Toast.LENGTH_SHORT
            ).show()
            See.log(e.message.toString())
        }


    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}