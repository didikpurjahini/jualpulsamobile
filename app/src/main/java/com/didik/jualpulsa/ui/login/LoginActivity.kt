
package com.didik.jualpulsa.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.jualpulsa.MainActivity
import com.didik.jualpulsa.databinding.ActivityLoginBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.See
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    companion object {
        private const val RC_SIGN_IN = 9001
        private const val TAG = "LoginActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        supportActionBar?.hide()
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(
                getString(com.didik.jualpulsa.R.string.default_web_client_id)
            )
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        binding.btnGoogleSignIn.setOnClickListener {
            signIn()
        }
    }

    private fun signIn() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)

            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                Log.w(TAG, "Google sign in failed", e)
                loginFailed()
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        showLoading()

        val credential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->

                if (task.isSuccessful) {
                    val user = auth.currentUser

                    if (user != null) {
                        user.getIdToken(true)
                            .addOnSuccessListener { result ->

                                val firebaseToken = result.token

                                if (!firebaseToken.isNullOrEmpty()) {
                                    sendUserDataToServer(firebaseToken)
                                } else {
                                    loginFailed()
                                }
                            }
                            .addOnFailureListener {
                                loginFailed()
                            }
                    } else {
                        loginFailed()
                    }
                } else {
                    loginFailed()
                }
            }
    }

    private fun sendUserDataToServer(firebaseToken: String) {

        val url = MyUtil.getPreferencesUtil(this)
            .getString(Cons.base_url, Cons.BASE_URL)
            ?: Cons.BASE_URL

        val device = android.os.Build.MODEL

        AndroidNetworking.post(url + Cons.URLAuthGoogle)
            .addHeaders("Accept", "application/json")
            .addBodyParameter(Cons.FIREBASE_TOKEN, firebaseToken)
            .addBodyParameter(Cons.DEVICE, device)
            .setPriority(Priority.MEDIUM)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {

                override fun onResponse(response: JSONObject?) {

                    See.log("Login Response: $response")

                    if (response?.optBoolean("success", false) == true) {
                        handleLoginSuccess(response)
                    } else {
                        rejectLogin(
                            response?.optString("message")
                                ?: "Autentikasi gagal."
                        )
                    }
                }

                override fun onError(anError: ANError?) {

                    See.log("Login Error: ${anError?.errorDetail}")
                    See.log("Login Error Body: ${anError?.errorBody}")

                    // Akun sebelumnya sudah dihapus.
                    // Minta konfirmasi sebelum melakukan pemulihan.
                    if (anError?.errorCode == 409) {

                        try {
                            val errorJson = JSONObject(anError.errorBody ?: "{}")
                            val errorCode = errorJson.optString("code")

                            if (errorCode == "ACCOUNT_DELETED") {
                                showReactivateConfirmation(firebaseToken)
                                return
                            }

                        } catch (e: Exception) {
                            Log.e(TAG, "Gagal membaca respons login", e)
                        }
                    }

                    rejectLogin(
                        parseErrorMessage(anError?.errorBody)
                            ?: "Tidak dapat menghubungi server."
                    )
                }
            })
    }


    private fun showReactivateConfirmation(firebaseToken: String) {

        hideLoading()

        AlertDialog.Builder(this)
            .setTitle("Aktifkan Kembali Akun?")
            .setMessage(
                "Akun dengan email ini sebelumnya telah dihapus. " +
                        "Apakah Anda ingin mengaktifkan kembali akun tersebut?"
            )
            .setCancelable(false)
            .setPositiveButton("Aktifkan Kembali") { _, _ ->
                reactivateAccount(firebaseToken)
            }
            .setNegativeButton("Batal") { _, _ ->
                rejectLogin("Login dibatalkan. Akun Anda tetap dalam status terhapus.")
            }
            .show()
    }

    private fun reactivateAccount(firebaseToken: String) {

        showLoading()

        val baseUrl = MyUtil.getPreferencesUtil(this)
            .getString(Cons.base_url, Cons.BASE_URL)
            ?: Cons.BASE_URL

        val device = android.os.Build.MODEL

        AndroidNetworking.post(baseUrl+"/mobile/auth/reactivate")
            .addHeaders("Accept", "application/json")
            .addBodyParameter(Cons.FIREBASE_TOKEN, firebaseToken)
            .addBodyParameter(Cons.DEVICE, device)
            .setPriority(Priority.MEDIUM)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {

                override fun onResponse(response: JSONObject?) {

                    See.log("Reactivate Response: $response")

                    if (response?.optBoolean("success", false) == true) {

                        handleLoginSuccess(response)

                        Toast.makeText(
                            this@LoginActivity,
                            "Akun berhasil diaktifkan kembali.",
                            Toast.LENGTH_LONG
                        ).show()

                    } else {
                        rejectLogin(
                            response?.optString("message")
                                ?: "Pengaktifan akun gagal."
                        )
                    }
                }

                override fun onError(anError: ANError?) {

                    See.log("Reactivate Error: ${anError?.errorDetail}")
                    See.log("Reactivate Error Body: ${anError?.errorBody}")

                    rejectLogin(
                        parseErrorMessage(anError?.errorBody)
                            ?: "Gagal mengaktifkan akun. Silakan coba kembali."
                    )
                }
            })
    }

    private fun handleLoginSuccess(response: JSONObject) {

        val serverToken = response.optString("token")
        val userObj = response.optJSONObject("user")
        val userId = userObj?.optString("id")

        if (serverToken.isBlank() ||
            serverToken == "null" ||
            userId.isNullOrBlank() ||
            userId == "null" ||
            userId == "0"
        ) {
            rejectLogin("Data autentikasi dari server tidak lengkap.")
            return
        }

        // Simpan token API baru.
        MyUtil.savePreferencesUtil(
            this,
            Cons.TOKEN,
            serverToken
        )

        // Simpan ID pengguna.
        MyUtil.savePreferencesUtil(
            this,
            Cons.user_id,
            userId
        )

        proceedToMain()
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        return try {
            if (errorBody.isNullOrBlank()) {
                null
            } else {
                JSONObject(errorBody).optString("message")
                    .takeIf { it.isNotBlank() && it != "null" }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnGoogleSignIn.visibility = View.GONE
        binding.btnGoogleSignIn.isEnabled = false
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.btnGoogleSignIn.visibility = View.VISIBLE
        binding.btnGoogleSignIn.isEnabled = true
    }

    private fun loginFailed() {
        rejectLogin("Authentication Failed.")
    }

    private fun rejectLogin(message: String) {

        // Hapus token lama agar tidak digunakan kembali.
        MyUtil.savePreferencesUtil(
            this,
            Cons.TOKEN,
            ""
        )

        MyUtil.savePreferencesUtil(
            this,
            Cons.user_id,
            ""
        )

        FirebaseAuth.getInstance().signOut()
        googleSignInClient.signOut()

        hideLoading()

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun proceedToMain() {

        MyUtil.savePreferencesUtil(
            this,
            Cons.SETUJU,
            true
        )

        val intent = Intent(
            this@LoginActivity,
            MainActivity::class.java
        )

        startActivity(intent)
        finish()
    }
}
