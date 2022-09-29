package com.didik.belipulsa.ui.home

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.BuildConfig
import com.didik.belipulsa.adapter.RclvBilboard
import com.didik.belipulsa.adapter.RclvItemMenu
import com.didik.belipulsa.databinding.FragmentHomeBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.See
import com.didik.belipulsa.helper.getPreferencesUtil
import com.didik.belipulsa.helper.getToken
import com.didik.belipulsa.model.ResponseHome
import com.google.gson.Gson
import org.json.JSONObject
import java.net.URLEncoder


class HomeFragment : Fragment() {
    var progressDialog: ProgressDialog? = null

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    private var boolean: Boolean = false


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val homeViewModel =
            ViewModelProvider(this).get(HomeViewModel::class.java)

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        progressDialog = ProgressDialog(binding.root.context)
        progressDialog!!.setTitle("Proses")
        progressDialog!!.setMessage("Mohon Menunggu...")
        progressDialog!!.setProgressStyle(ProgressDialog.STYLE_SPINNER)
        progressDialog!!.setCancelable(false)
        progressDialog!!.isIndeterminate = true

        loadHome()

        val textView: TextView = binding.textHome


        homeViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }
        return root
    }

    private fun loadHome() {
        var token = getPreferencesUtil(binding.root.context).getString(Cons.TOKEN, "")
        See.log("token $token")
        progressDialog?.show()
        AndroidNetworking.post(Cons.URLprofil_working)
            .addHeaders(Cons.AUTHORIZATION, token)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog?.dismiss()
                    val respon = response?.toString()
                    See.Companion.log("response HitHome : $respon")
                    val json = JSONObject(respon)
                    val apiStatus = json.getInt(Cons.API_STATUS)
                    if (apiStatus.equals(Cons.INT_STATUS)) {
                        val data = Gson().fromJson(respon, ResponseHome::class.java).data
                        if (data != null) {

                            val adapterSlider = RclvBilboard(binding.root.context, data.bilboard)
                            binding.RvSlider.apply {
                                adapter = adapterSlider
                                layoutManager = LinearLayoutManager(
                                    binding.root.context,
                                    LinearLayoutManager.HORIZONTAL, true
                                )
                                setHasFixedSize(true)
                            }
                            val speedScroll = 5000
                            val handler = Handler()
                            val runnable: Runnable = object : Runnable {
                                var count = 0
                                var flag = true
                                override fun run() {
                                    if (count < adapterSlider.itemCount && boolean == false) {
                                        if (count == adapterSlider.itemCount - 1) {
                                            flag = false
                                        } else if (count == 0) {
                                            flag = true
                                        }
                                        if (flag) count++ else count--

                                        binding.RvSlider.smoothScrollToPosition(count)


                                        handler.postDelayed(this, speedScroll.toLong())
                                    }
                                }
                            }

                            handler.postDelayed(runnable, speedScroll.toLong())

                            data.profil_working?.map {
                                if (it != null) {
                                    if (it.status_working.equals(Cons.ONLINE)) {
                                        binding.TvStatusKerja.text = it.status_working
                                        binding.TvStatusKerja.setTextColor(Color.parseColor("#56E308"))
                                    } else {
                                        binding.TvStatusKerja.text = it.status_working
                                        binding.TvStatusKerja.setTextColor(Color.parseColor("#F3062B"))
                                    }
                                    binding.TvWarning.text = it.warning
                                    binding.TvJamKerja.text =
                                        "Jam Kerja : ${it.working_start} - ${it.working_close} WIB"

                                    var versi = BuildConfig.VERSION_CODE

                                    if (versi < it.versi!!.toInt()){
                                        val alertDialog = AlertDialog.Builder(binding.root.context)
                                        alertDialog.setTitle("Warning")
                                        alertDialog.setMessage("Mohon Update Aplikasi ")

                                        alertDialog.setPositiveButton("Update") { dialog, which ->

                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW) // setting action

                                                val url =
                                                    "https://play.google.com/store/apps/details?id=com.didik.belipulsa"
                                                intent.data = Uri.parse(url)

                                                startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    binding.root.context,
                                                    "Silahkan Install Playstore terlebih dahulu",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                See.log(e.message.toString())
                                            }


                                        }

                                        alertDialog.setNegativeButton("Close") {dialog, which ->


                                        }
                                        alertDialog.show()
                                    }


                                }

                            }

                            binding.RvMenuHome.apply {
                                adapter = RclvItemMenu(binding.root.context, data.menu)
                                layoutManager = GridLayoutManager(binding.root.context, 3)
                                setHasFixedSize(true)
                            }
                        }
                    } else {
                        See.toast(
                            binding.root.context,
                            "Mohon check Koneksi Internet anda / Hubungi administrator"
                        )
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog?.dismiss()
                    val json = JSONObject(anError?.errorBody)
                    See.log("Result HomeFragment : ${anError?.errorBody}")
                    val apiMessage = json.getString(Cons.API_MESSAGE)
                    if (apiMessage != null) {
                        if (apiMessage.equals(Cons.FORBIDDEN)) {
                            getToken(binding.root.context as Activity)
                        }
                    }
                    See.toast(
                        binding.root.context,
                        "Mohon check Koneksi Internet anda / Hubungi Cs Beli Pulsa"
                    )
                    See.log("onError hitHOme errorCode : ${anError?.errorCode}")
                    See.log("onError hitHOme errorBody : ${anError?.errorBody}")
                    See.log("onError hitHOme errorDetail : ${anError?.errorDetail}")
                }


            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        boolean = true
        _binding = null
    }

}