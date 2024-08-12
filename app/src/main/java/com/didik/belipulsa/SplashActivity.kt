package com.didik.belipulsa

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.databinding.ActivitySplashBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.MyUtil
import com.didik.belipulsa.helper.See
import com.didik.belipulsa.model.ResponseToken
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
        supportActionBar?.hide()
        setContentView(binding.root)

        setRemoteConfig()
        AndroidNetworking.initialize(applicationContext)
        dialog = MyUtil.progressDialog(binding.root.context)

        val token = MyUtil.getPreferencesUtil(this).getString(Cons.TOKEN, "")
        val setuju = MyUtil.getPreferencesUtil(this).getBoolean(Cons.SETUJU, false)
        binding.tvVersion.text = getString(R.string.app_name) + " Ver. " + BuildConfig.VERSION_NAME
        See.log("token $token")



        when {
            token.isNullOrEmpty() -> hitToken(setuju)
            token.isNotEmpty() && token.isNotBlank() && setuju == true -> loadMenu()
            setuju == false -> loadSyarat()

        }


    }

    private fun setRemoteConfig() {

        var url = ""
        val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 60
        }
        remoteConfig.setConfigSettingsAsync(configSettings)

        remoteConfig.fetchAndActivate()
            .addOnCompleteListener(this) {task ->
                if (task.isSuccessful) {
                    val update = task.result
                    See.toast(this, "Fetch adn activate succes")
                } else {
                    See.toast(this, "fetch failed")
                }

            }
        remoteConfig.getString("base_url").let {
            See.log("response config  base_url $it")
            url = it
        }
        remoteConfig.getString("base_url_image").let {
            See.log("response config base_url_image $it")
        }

        remoteConfig.getBoolean("status_url_api").let {
            See.log("response config status_url_api $it")

            if (it){

            } else {

            }


        }



    }

    private fun loadMenu() {
        Handler().postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()

        }, 3000)
    }

    private fun hitToken(setuju: Boolean) {
        dialog.show()
        AndroidNetworking.post(Cons.URLgettoken)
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