package com.didik.jualpulsa

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.jualpulsa.databinding.ActivitySplashBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.See
import com.didik.jualpulsa.model.ResponseToken
import com.google.firebase.auth.FirebaseAuth
import com.didik.jualpulsa.ui.login.LoginActivity
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.google.gson.Gson
import org.json.JSONObject


class SplashActivity : AppCompatActivity() {
    lateinit var binding: ActivitySplashBinding
    lateinit var dialog: Dialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
       // supportActionBar?.hide()
        setContentView(binding.root)
        AndroidNetworking.initialize(applicationContext)
        dialog = MyUtil.progressDialog(binding.root.context)

        setRemoteConfig {isSuccessful ->
            if (isSuccessful) {
                val token = MyUtil.getPreferencesUtil(this).getString(Cons.TOKEN, "")
                val setuju = MyUtil.getPreferencesUtil(this).getBoolean(Cons.SETUJU, false)
                binding.tvVersion.text = getString(R.string.app_name) + " Ver. " + BuildConfig.VERSION_NAME




                when {
                    token.isNullOrEmpty() -> hitToken(setuju)
                    token.isNotEmpty() && token.isNotBlank() && setuju == true -> loadMenu()
                    setuju == false -> loadSyarat()

                }
            } else {
                MyUtil.savePreferencesUtil(this, Cons.base_url, Cons.BASE_URL)
                MyUtil.savePreferencesUtil(this, Cons.base_url_image, Cons.BASE_URL_IMAGE)

                val token = MyUtil.getPreferencesUtil(this).getString(Cons.TOKEN, "")
                val setuju = MyUtil.getPreferencesUtil(this).getBoolean(Cons.SETUJU, false)
                binding.tvVersion.text = getString(R.string.app_name) + " Ver. " + BuildConfig.VERSION_NAME




                when {
                    token.isNullOrEmpty() -> hitToken(setuju)
                    token.isNotEmpty() && token.isNotBlank() && setuju == true -> loadMenu()
                    setuju == false -> loadSyarat()

                }

            }
        }



    }

    private fun setRemoteConfig(callback: (Boolean) -> Unit) {

        val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 60
        }
        remoteConfig.setConfigSettingsAsync(configSettings)

        remoteConfig.fetchAndActivate()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val update = task.result
                    See.toast(this, "Fetch and activate success")

                    remoteConfig.getBoolean("status_url_api").let {

                        if (it) {
                            remoteConfig.getString("base_url").let {
                                MyUtil.savePreferencesUtil(this, Cons.base_url, it)
                            }

                            remoteConfig.getString("base_url_image").let {
                                MyUtil.savePreferencesUtil(this, Cons.base_url_image, it)
                            }

                            val url = MyUtil.getPreferencesUtil(this).getString(Cons.base_url,"")
                            val url_image = MyUtil.getPreferencesUtil(this).getString(Cons.base_url_image,"")

                        } else {
                            MyUtil.savePreferencesUtil(this, Cons.base_url, Cons.BASE_URL)
                            MyUtil.savePreferencesUtil(this, Cons.base_url_image, Cons.BASE_URL_IMAGE)
                        }
                    }
                    callback(true) // Panggil callback dengan nilai true
                } else {
                    See.toast(this, "Fetch failed")
                    callback(false) // Panggil callback dengan nilai false
                }
            }
    }



    private fun loadMenu() {
        Handler().postDelayed({
            val user = FirebaseAuth.getInstance().currentUser
            See.log("Splash current "+user)
            if (user == null) {
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
            } else {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
            finish()

        }, 3000)
    }

    private fun hitToken(setuju: Boolean) {
        dialog.show()
        val url = MyUtil.getPreferencesUtil(this).getString(Cons.base_url,"")

        AndroidNetworking.post(url+Cons.URLgettoken)
            .addBodyParameter(Cons.PARAMSECRET, Cons.SECRET)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    dialog.dismiss()
                    val respon = response?.toString()
                    See.Companion.log("Response HitToken $respon")
                    val json = JSONObject(respon)
                    val apiStatus = json.getInt(Cons.API_STATUS)
                    if (apiStatus.equals(Cons.INT_STATUS)) {
                        val data = Gson().fromJson(respon, ResponseToken::class.java).data
                        if (data != null) {
                            var tokens = data.access_token
                            See.log("token : $tokens")

                            if (tokens != null) {
                                MyUtil.savePreferencesUtil(this@SplashActivity, Cons.TOKEN, tokens)

                                when (setuju) {
                                    true -> loadMenu()
                                    false -> loadSyarat()
                                }

                            }
                        }
                    }

                }

                override fun onError(anError: ANError?) {
                    dialog.dismiss()
                    if (anError != null) {
                        See.toast(binding.root.context, anError.message.toString())
                    }

                    See.log("onError errorCode : ${anError?.errorCode}")
                    See.log("onError errorBody : ${anError?.errorBody}")
                    See.log("onError errorDetail : ${anError?.errorDetail}")

                }

            })
    }

    private fun loadSyarat() {
        Handler().postDelayed({
            val intent = Intent(this, SyaratActivity::class.java)
            startActivity(intent)
            finish()

        }, 3000)
    }
}