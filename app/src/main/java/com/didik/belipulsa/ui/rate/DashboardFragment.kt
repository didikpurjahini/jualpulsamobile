package com.didik.belipulsa.ui.rate

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.adapter.RclvRate
import com.didik.belipulsa.databinding.FragmentProfilBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.MyUtil
import com.didik.belipulsa.helper.See
import com.didik.belipulsa.model.ResponseRate
import com.didik.belipulsa.ui.rekening.RekeningActivity
import com.google.gson.Gson
import org.json.JSONObject

class DashboardFragment : Fragment() {
    private var _binding: FragmentProfilBinding? = null

    //    var progressDialog: ProgressDialog? = null
    lateinit var progressDialog: Dialog

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val dashboardViewModel =
            ViewModelProvider(this).get(DashboardViewModel::class.java)

        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        val root: View = binding.root

        progressDialog = MyUtil.progressDialog(binding.root.context)

        binding.Llrekening.setOnClickListener {
            val intent = Intent(binding.root.context, RekeningActivity::class.java)
            startActivity(intent)
        }


//        loadRate()
        return root
    }

//    private fun loadRate() {
//        val token = MyUtil.getPreferencesUtil(binding.root.context).getString(Cons.TOKEN, "")
//        progressDialog?.show()
//        val url = MyUtil.getPreferencesUtil(binding.root.context).getString(Cons.base_url,"")
//        AndroidNetworking.post(url+Cons.URLrate_list)
//            .addHeaders(Cons.AUTHORIZATION, token)
//            .setPriority(Priority.HIGH)
//            .build()
//            .getAsJSONObject(object : JSONObjectRequestListener {
//                override fun onResponse(response: JSONObject?) {
//                    progressDialog?.dismiss()
//                    val respon = response?.toString()
//                    See.log("response rate : $respon")
//                    val json = JSONObject(respon)
//                    val apiStatus = json.getInt(Cons.API_STATUS)
//                    if (apiStatus.equals(Cons.INT_STATUS)) {
//                        val data = Gson().fromJson(respon, ResponseRate::class.java).data
//                        if (data.isNullOrEmpty()) {
//
//                        } else {
//                            binding.RvRate.apply {
//                                adapter = RclvRate(binding.root.context, data)
//                                layoutManager = GridLayoutManager(binding.root.context, 1)
//                                setHasFixedSize(true)
//                            }
//
//                        }
//                    } else {
//                        See.toast(binding.root.context, "Data Rate Belum di tampilkan")
//                    }
//                }
//
//                override fun onError(anError: ANError?) {
//                    progressDialog?.dismiss()
//                    val json = JSONObject(anError?.errorBody)
//                    val apiMessage = json.getString(Cons.API_MESSAGE)
//                    if (apiMessage != null) {
//                        if (apiMessage.equals(Cons.FORBIDDEN)) {
//                            MyUtil.getToken(binding.root.context as Activity)
//                        }
//                    }
//                    See.toast(binding.root.context, "Mohon Cek internet anda!/ Hub Cs Beli Pulsa.")
//                    See.log("onError hitHOme errorCode : ${anError?.errorCode}")
//                    See.log("onError hitHOme errorBody : ${anError?.errorBody}")
//                    See.log("onError hitHOme errorDetail : ${anError?.errorDetail}")
//                }
//
//            })
//
//    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}