package com.didik.belipulsa

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.See
import com.didik.belipulsa.helper.getPreferencesUtil
import com.didik.belipulsa.helper.savePreferencesUtil
import com.didik.belipulsa.model.ResponseToken
import com.google.gson.Gson
import kotlinx.android.synthetic.main.activity_splash.*
import org.json.JSONObject

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_splash)
        AndroidNetworking.initialize(applicationContext)
        val token = getPreferencesUtil(this).getString(Cons.TOKEN, "")
        val setuju = getPreferencesUtil(this).getBoolean(Cons.SETUJU, false)
        tvVersion.text = getString(R.string.app_name)+" Ver. "+BuildConfig.VERSION_NAME
        See.log("token $token")

        when {
            token.isNullOrEmpty() -> hitToken(setuju)
            token.isNotEmpty() && token.isNotBlank() && setuju == true -> loadMenu()
            setuju == false -> loadSyarat()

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
        AndroidNetworking.post(Cons.URLgettoken)
            .addBodyParameter(Cons.PARAMSECRET, Cons.SECRET)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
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
                                savePreferencesUtil(this@SplashActivity, Cons.TOKEN, tokens)

                                when (setuju) {
                                    true -> loadMenu()
                                    false -> loadSyarat()
                                }

                            }
                        }
                    }

                }

                override fun onError(anError: ANError?) {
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