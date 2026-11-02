package com.didik.jualpulsa

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AlertDialog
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
import com.didik.jualpulsa.ui.login.LoginActivity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.google.gson.Gson
import org.json.JSONObject

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var dialog: Dialog

    private val handler = Handler(Looper.getMainLooper())

    // Status proses
    private var splashStarted = false
    private var requestTokenInProgress = false
    private var navigationCompleted = false
    private var navigationScheduled = false
    private var activityResumed = false

    // Tujuan navigasi
    private var targetActivity: Class<*>? = null

    // Status persetujuan
    private var savedSetuju = false

    private var pendingNavigation: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)

        supportActionBar?.hide()

        setContentView(binding.root)

        AndroidNetworking.initialize(applicationContext)

        dialog = MyUtil.progressDialog(this)

        binding.tvVersion.text =
            "${getString(R.string.app_name)} Ver. ${BuildConfig.VERSION_NAME}"

        // Jalankan proses Splash satu kali
        if (!splashStarted) {
            splashStarted = true
            startSplashProcess()
        }
    }

    // ==========================================
    // PROSES AWAL SPLASH
    // ==========================================

    private fun startSplashProcess() {

        if (isFinishing || isDestroyed || navigationCompleted) return

        if (requestTokenInProgress) return

        setRemoteConfig {

            if (isFinishing || isDestroyed || navigationCompleted) {
                return@setRemoteConfig
            }

            val preferences = MyUtil.getPreferencesUtil(this)

            val token = preferences.getString(Cons.TOKEN, "")

            savedSetuju = preferences.getBoolean(Cons.SETUJU, false)

            when {
                token.isNullOrBlank() -> {
                    hitToken(savedSetuju)
                }

                !savedSetuju -> {
                    loadSyarat()
                }

                else -> {
                    loadMenu()
                }
            }
        }
    }

    // ==========================================
    // FIREBASE REMOTE CONFIG
    // ==========================================

    private fun setRemoteConfig(callback: (Boolean) -> Unit) {

        val remoteConfig = Firebase.remoteConfig

        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 60
        }

        remoteConfig.setConfigSettingsAsync(configSettings)

        remoteConfig.fetchAndActivate()
            .addOnCompleteListener(this) { task ->

                if (isFinishing || isDestroyed) return@addOnCompleteListener

                if (task.isSuccessful) {

                    try {

                        if (remoteConfig.getBoolean("status_url_api")) {

                            val baseUrl = remoteConfig.getString("base_url")
                            val imageUrl = remoteConfig.getString("base_url_image")

                            if (baseUrl.isNotBlank()) {
                                MyUtil.savePreferencesUtil(
                                    this,
                                    Cons.base_url,
                                    baseUrl
                                )
                            }

                            if (imageUrl.isNotBlank()) {
                                MyUtil.savePreferencesUtil(
                                    this,
                                    Cons.base_url_image,
                                    imageUrl
                                )
                            }

                        } else {
                            saveDefaultUrl()
                        }

                    } catch (e: Exception) {

                        See.log("Remote Config error: ${e.message}")

                        saveDefaultUrl()
                    }

                    callback(true)

                } else {

                    See.log(
                        "Remote Config gagal: ${task.exception?.message}"
                    )

                    saveDefaultUrl()

                    // Tetap lanjut dengan URL default
                    callback(false)
                }
            }
    }

    private fun saveDefaultUrl() {

        MyUtil.savePreferencesUtil(
            this,
            Cons.base_url,
            Cons.BASE_URL
        )

        MyUtil.savePreferencesUtil(
            this,
            Cons.base_url_image,
            Cons.BASE_URL_IMAGE
        )
    }

    // ==========================================
    // REQUEST TOKEN
    // ==========================================

    private fun hitToken(setuju: Boolean) {

        if (requestTokenInProgress || navigationCompleted) return

        requestTokenInProgress = true

        if (!isFinishing && !isDestroyed) {
            dialog.show()
        }

        val url = MyUtil.getPreferencesUtil(this)
            .getString(Cons.base_url, "")

        AndroidNetworking.post(url + Cons.URLgettoken)
            .addBodyParameter(Cons.PARAMSECRET, Cons.SECRET)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {

                override fun onResponse(response: JSONObject?) {

                    requestTokenInProgress = false

                    if (isFinishing || isDestroyed) return

                    if (dialog.isShowing) {
                        dialog.dismiss()
                    }

                    try {

                        if (response == null) {

                            showTokenError(
                                setuju,
                                "Respons server kosong"
                            )

                            return
                        }

                        See.log("Response HitToken: $response")

                        val apiStatus = response.optInt(
                            Cons.API_STATUS,
                            0
                        )

                        if (apiStatus == Cons.INT_STATUS) {

                            val data = Gson().fromJson(
                                response.toString(),
                                ResponseToken::class.java
                            ).data

                            val token = data?.access_token

                            if (!token.isNullOrBlank()) {

                                MyUtil.savePreferencesUtil(
                                    this@SplashActivity,
                                    Cons.TOKEN,
                                    token
                                )

                                if (setuju) {
                                    loadMenu()
                                } else {
                                    loadSyarat()
                                }

                            } else {

                                showTokenError(
                                    setuju,
                                    "Token tidak ditemukan"
                                )
                            }

                        } else {

                            showTokenError(
                                setuju,
                                response.optString(
                                    Cons.API_MESSAGE,
                                    "Gagal mendapatkan token"
                                )
                            )
                        }

                    } catch (e: Exception) {

                        See.log("Parsing token error: ${e.message}")

                        showTokenError(
                            setuju,
                            "Terjadi kesalahan membaca respons server"
                        )
                    }
                }

                override fun onError(anError: ANError?) {

                    requestTokenInProgress = false

                    if (isFinishing || isDestroyed) return

                    if (dialog.isShowing) {
                        dialog.dismiss()
                    }

                    See.log("Token error: ${anError?.errorBody}")
                    See.log("Token detail: ${anError?.errorDetail}")

                    showTokenError(
                        setuju,
                        anError?.message
                            ?: "Tidak dapat terhubung ke server"
                    )
                }
            })
    }

    // ==========================================
    // DIALOG ERROR TOKEN
    // ==========================================

    private fun showTokenError(
        setuju: Boolean,
        message: String
    ) {

        if (isFinishing || isDestroyed || navigationCompleted) return

        AlertDialog.Builder(this)
            .setTitle("Koneksi Bermasalah")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Coba Lagi") { _, _ ->
                hitToken(setuju)
            }
            .setNegativeButton("Keluar") { _, _ ->
                finish()
            }
            .show()
    }

    // ==========================================
    // NAVIGASI
    // ==========================================

    private fun loadMenu() {

        if (navigationCompleted || isFinishing || isDestroyed) return

        val user = FirebaseAuth.getInstance().currentUser

        val userId = MyUtil.getPreferencesUtil(this)
            .getString(Cons.user_id, "")
            .orEmpty()

        val validSession =
            user != null &&
                    !user.uid.isNullOrBlank() &&
                    !user.email.isNullOrBlank() &&
                    userId.isNotBlank() &&
                    userId != "null" &&
                    userId != "0"

        See.log("Firebase UID tersedia: ${user != null}")
        See.log("Server User ID tersedia: ${userId.isNotBlank()}")

        targetActivity = if (validSession) {

            MainActivity::class.java

        } else {

            if (user != null) {
                FirebaseAuth.getInstance().signOut()

                MyUtil.savePreferencesUtil(
                    this,
                    Cons.user_id,
                    ""
                )
            }

            LoginActivity::class.java
        }

        scheduleNavigation()
    }

    private fun loadSyarat() {

        if (navigationCompleted || isFinishing || isDestroyed) return

        targetActivity = SyaratActivity::class.java

        scheduleNavigation()
    }

    // ==========================================
    // PENJADWALAN NAVIGASI
    // ==========================================

    private fun scheduleNavigation() {

        if (navigationCompleted || navigationScheduled) return

        if (isFinishing || isDestroyed) return

        if (!activityResumed) return

        val destination = targetActivity ?: return

        navigationScheduled = true

        pendingNavigation?.let {
            handler.removeCallbacks(it)
        }

        val runnable = Runnable {

            navigationScheduled = false
            pendingNavigation = null

            if (
                activityResumed &&
                !isFinishing &&
                !isDestroyed &&
                !navigationCompleted
            ) {

                // Validasi ulang sebelum membuka MainActivity
                val firebaseUser = FirebaseAuth.getInstance().currentUser

                val destination = if (
                    targetActivity == MainActivity::class.java &&
                    firebaseUser == null
                ) {
                    LoginActivity::class.java
                } else {
                    targetActivity
                }

                if (destination == null) return@Runnable

                See.log("Final Firebase UID: ${firebaseUser?.uid}")
                See.log("Final Destination: ${destination.simpleName}")

                navigationCompleted = true

                startActivity(
                    Intent(this, destination)
                )

                finish()
            }
        }

        pendingNavigation = runnable

        handler.postDelayed(runnable, 1500)
    }

    // ==========================================
    // ACTIVITY LIFECYCLE
    // ==========================================

    override fun onResume() {
        super.onResume()

        activityResumed = true

        See.log("SplashActivity onResume")

        if (navigationCompleted) return

        // Jika tujuan navigasi sudah tersedia,
        // lanjutkan navigasi yang sebelumnya tertunda.
        if (targetActivity != null) {
            scheduleNavigation()
        }
    }

    override fun onPause() {

        activityResumed = false

        // Batalkan navigasi tertunda ketika Activity
        // masuk ke background.
        pendingNavigation?.let {
            handler.removeCallbacks(it)
        }

        pendingNavigation = null
        navigationScheduled = false

        super.onPause()

        See.log("SplashActivity onPause")
    }

    override fun onRestart() {
        super.onRestart()

        See.log("SplashActivity onRestart")

        // Tidak mengulang Remote Config atau request token.
        // onResume akan melanjutkan navigasi jika diperlukan.
    }

    override fun onDestroy() {

        activityResumed = false

        handler.removeCallbacksAndMessages(null)

        pendingNavigation = null
        navigationScheduled = false

        if (::dialog.isInitialized && dialog.isShowing) {
            dialog.dismiss()
        }

        super.onDestroy()

        See.log("SplashActivity onDestroy")
    }
}
