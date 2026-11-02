package com.didik.jualpulsa.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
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
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        supportActionBar?.hide()
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(com.didik.jualpulsa.R.string.default_web_client_id))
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                Log.w("LoginActivity", "Google sign in failed", e)
                Toast.makeText(this, "Google sign in failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnGoogleSignIn.visibility = View.GONE
        
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.let {

                        sendUserDataToServer(it.displayName ?: "", it.email ?: "")
                    }
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.btnGoogleSignIn.visibility = View.VISIBLE
                    Toast.makeText(this, "Authentication Failed.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun sendUserDataToServer( name: String, email: String) {
        val url = MyUtil.getPreferencesUtil(this).getString(Cons.base_url, Cons.BASE_URL)
        val token = MyUtil.getPreferencesUtil(this).getString(Cons.TOKEN, "")
        val device = android.os.Build.MODEL

        // Alur: Coba register dulu, jika sudah ada biasanya API akan mengembalikan data user yang ada
        AndroidNetworking.post(url + Cons.URLregister)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .addBodyParameter(Cons.name, name)
            .addBodyParameter(Cons.email, email)
            .addBodyParameter(Cons.DEVICE, device)
            .setPriority(Priority.MEDIUM)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    See.log("Register Response: $response")
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        // Ambil objek "data" terlebih dahulu
                        val dataObj = response.optJSONObject("data")
                        // Ambil "id" dari dalam dataObj
                        val userId = dataObj?.optString("id")
                            ?.takeIf {
                                it.isNotBlank() &&
                                        it != "null" &&
                                        it != "0"
                            }

                        if (userId != null) {
                            MyUtil.savePreferencesUtil(
                                this@LoginActivity,
                                Cons.user_id,
                                userId
                            )

                            proceedToMain()
                        } else {
                            rejectLogin("ID pengguna tidak ditemukan di server.")
                        }
                    } else {
                        // Jika register gagal (misal email sudah ada), coba update_profil atau langsung masuk
                        // Di sini kita langsung masuk karena user sudah terautentikasi di Firebase
                        rejectLogin(
                            response?.optString(
                                Cons.API_MESSAGE,
                                "Akun belum terdaftar atau tidak diizinkan."
                            ) ?: "Respons server kosong"
                        )
                    }
                }

                override fun onError(anError: ANError?) {
                    See.log("Register Error: ${anError?.errorDetail}")

                    rejectLogin(
                        anError?.errorBody
                            ?: "Tidak dapat menghubungi server."
                    )
                }
            })
    }

    private fun rejectLogin(message: String) {

        MyUtil.savePreferencesUtil(
            this,
            Cons.user_id,
            ""
        )

        FirebaseAuth.getInstance().signOut()

        googleSignInClient.signOut()

        binding.progressBar.visibility = View.GONE
        binding.btnGoogleSignIn.visibility = View.VISIBLE
        binding.btnGoogleSignIn.isEnabled = true

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun proceedToMain() {
        MyUtil.savePreferencesUtil(this@LoginActivity, Cons.SETUJU, true)
        val intent = Intent(this@LoginActivity, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}