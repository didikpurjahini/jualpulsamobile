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

                        sendUserDataToServer(it.photoUrl?.toString() ?: "", it.displayName ?: "", it.email ?: "")
                    }
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.btnGoogleSignIn.visibility = View.VISIBLE
                    Toast.makeText(this, "Authentication Failed.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun sendUserDataToServer(foto: String, name: String, email: String) {
        val url = MyUtil.getPreferencesUtil(this).getString(Cons.base_url, Cons.BASE_URL)
        val token = MyUtil.getPreferencesUtil(this).getString(Cons.TOKEN, "")
        val device = android.os.Build.MODEL

        // Alur: Coba register dulu, jika sudah ada biasanya API akan mengembalikan data user yang ada
        AndroidNetworking.post(url + Cons.URLregister)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .addBodyParameter(Cons.name, name)
            .addBodyParameter(Cons.email, email)
            .addBodyParameter(Cons.DEVICE, device)
            .addBodyParameter(Cons.foto, foto)
            .setPriority(Priority.MEDIUM)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    See.log("Register Response: $response")
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        // Simpan ID user dari server jika diperlukan untuk update_profil nanti
                        val userId = response.optString("id")
                        MyUtil.savePreferencesUtil(this@LoginActivity, "user_id", userId)
                        
                        proceedToMain()
                    } else {
                        // Jika register gagal (misal email sudah ada), coba update_profil atau langsung masuk
                        // Di sini kita langsung masuk karena user sudah terautentikasi di Firebase
                        proceedToMain()
                    }
                }

                override fun onError(anError: ANError?) {
                    See.log("Register Error: ${anError?.errorDetail}")
                    // Tetap masuk ke aplikasi jika autentikasi Firebase sudah berhasil
                    proceedToMain()
                }
            })
    }

    private fun proceedToMain() {
        MyUtil.savePreferencesUtil(this@LoginActivity, Cons.SETUJU, true)
        val intent = Intent(this@LoginActivity, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}