package com.didik.belipulsa.ui.history

import android.app.Activity
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.adapter.RclvHistory
import com.didik.belipulsa.databinding.FragmentHistoryBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.MyUtil
import com.didik.belipulsa.helper.See
import com.didik.belipulsa.model.ResponseListTrxV2
import com.google.gson.Gson
import org.json.JSONObject

class HistoryNewFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null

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


        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        val root: View = binding.root

        progressDialog = MyUtil.progressDialog(binding.root.context)


        loadHistory()
        return root
    }

    private fun loadHistory() {
        val token = MyUtil.getPreferencesUtil(binding.root.context).getString(Cons.TOKEN, "")
        progressDialog?.show()
        See.log("Device id "+MyUtil.getDeviceId(binding.root.context))
        val url = MyUtil.getPreferencesUtil(binding.root.context).getString(Cons.base_url,"")
        AndroidNetworking.post(url+Cons.Urllist_transaksi_v2)
            .addHeaders(Cons.AUTHORIZATION, token)
            .addBodyParameter(Cons.DEVICE,MyUtil.getDeviceId(binding.root.context))
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog?.dismiss()
                    val respon = response?.toString()
                    See.log("response histroy transaksi : $respon")
                    val json = JSONObject(respon)
                    val apiStatus = json.getInt(Cons.API_STATUS)
                    if (apiStatus.equals(Cons.INT_STATUS)) {
                        val data = Gson().fromJson(respon, ResponseListTrxV2::class.java).data
                        if (data.isNullOrEmpty()) {

                        } else {
                            binding.RvHistory.apply {
                                adapter = RclvHistory(binding.root.context, data)
                                layoutManager = GridLayoutManager(binding.root.context, 1)
                                setHasFixedSize(true)
                            }

                        }
                    } else {
                        See.toast(binding.root.context, "Data histrory belum ada silahkan melakukan transaksi")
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()

        loadHistory()
    }
}