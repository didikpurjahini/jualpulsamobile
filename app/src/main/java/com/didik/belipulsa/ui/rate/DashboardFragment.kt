package com.didik.belipulsa.ui.rate

import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.R
import com.didik.belipulsa.adapter.RclvRate
import com.didik.belipulsa.databinding.FragmentDashboardBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.See
import com.didik.belipulsa.helper.getPreferencesUtil
import com.didik.belipulsa.helper.getToken
import com.didik.belipulsa.model.Rate
import com.didik.belipulsa.model.ResponseRate
import com.google.gson.Gson
import org.json.JSONObject

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    var progressDialog: ProgressDialog? = null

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

        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textDashboard
        val RvRate : RecyclerView = binding.RvRate
        val contexts : Context = binding.root.context

        progressDialog = ProgressDialog(binding.root.context)
        progressDialog!!.setTitle("Proses")
        progressDialog!!.setMessage("Mohon Menunggu...")
        progressDialog!!.setProgressStyle(ProgressDialog.STYLE_SPINNER)
        progressDialog!!.setCancelable(false)
        progressDialog!!.isIndeterminate = true


        loadRate()
        var listMenu : MutableList<Rate>


        var colSpan = 1
        listMenu = mutableListOf(
            Rate(1, R.drawable.telkomsel,"Rp.30.000,00-Rp.2.500.001,00","0.73","Rp.2.501.000,00-Unlimited", "0.75"),
            Rate(2,R.drawable.axisxl,"Rp.30.000,00-Rp.2.500.001,00","0.75","Rp.2.501.000,00-Unlimited", "0.77"),
            Rate(3,R.drawable.three,"Rp.30.000,00-Rp.2.500.001,00","0.80","Rp.2.501.000,00-Unlimited", "0.82"),
            Rate(4,R.drawable.indosat,"Rp.30.000,00-Rp.2.500.001,00","0.75","Rp.2.501.000,00-Unlimited", "0.76")

        )

//        RvRate.apply {
//            adapter = RclvRate(contexts,listMenu)
//            layoutManager = GridLayoutManager(contexts, colSpan)
//            setHasFixedSize(true)
//        }




        dashboardViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }
        return root
    }

    private fun loadRate() {
        val token = getPreferencesUtil(binding.root.context).getString(Cons.TOKEN,"")
        progressDialog?.show()
        AndroidNetworking.post(Cons.URLrate_list)
            .addHeaders(Cons.AUTHORIZATION,token)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener{
                override fun onResponse(response: JSONObject?) {
                    progressDialog?.dismiss()
                   val respon = response?.toString()
                    See.log("response rate : $respon")
                    val json = JSONObject(respon)
                    val apiStatus = json.getInt(Cons.API_STATUS)
                    if (apiStatus.equals(Cons.INT_STATUS)) {
                        val data = Gson().fromJson(respon, ResponseRate::class.java).data
                        if (data.isNullOrEmpty()) {

                        } else {
                           binding.RvRate.apply {
                                adapter = RclvRate(binding.root.context,data)
                                layoutManager =  GridLayoutManager(binding.root.context, 1)
                                setHasFixedSize(true)
                            }

                        }
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog?.dismiss()
                    val json = JSONObject(anError?.errorBody)
                    val apiMessage = json.getString(Cons.API_MESSAGE)
                    if (apiMessage != null) {
                        if (apiMessage.equals(Cons.FORBIDDEN)) {
                            getToken(binding.root.context as Activity)
                        }
                    }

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
}