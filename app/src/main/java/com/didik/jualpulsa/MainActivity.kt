package com.didik.jualpulsa

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.didik.jualpulsa.databinding.ActivityMainBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.See
import com.didik.jualpulsa.model.ResponseMenu
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import com.didik.jualpulsa.adapter.RclvItemMenuSheet
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.didik.jualpulsa.ui.login.LoginActivity
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var redirectingToLogin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!checkLogin()) return
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView
      binding.fabMenu.setOnClickListener {
          var token = MyUtil.getPreferencesUtil(binding.root.context).getString(Cons.TOKEN, "")

          val url = MyUtil.getPreferencesUtil(binding.root.context).getString(Cons.base_url,"")
          AndroidNetworking.post(url+Cons.URLmenu_sheet)
              .addHeaders(Cons.AUTHORIZATION, token)
              .build()
              .getAsJSONObject(object : JSONObjectRequestListener {
                  override fun onResponse(p0: JSONObject?) {
                  val respon = p0.toString()
                  See.log("response HitHome : $respon")
                  val json = JSONObject(respon)
                  val apiStatus = json.getInt(Cons.API_STATUS)
                  if (apiStatus.equals(Cons.INT_STATUS)){
                      val data = Gson().fromJson(respon, ResponseMenu::class.java).data
                      if (data != null) {
                          val dialog = BottomSheetDialog(this@MainActivity)
                          val view = layoutInflater.inflate(R.layout.bottom_sheet_menu, null)
                          dialog.setContentView(view)

                          val rvMenu = view.findViewById<RecyclerView>(R.id.rvmenu)
                          val tvClose = view.findViewById<TextView>(R.id.TvClose)

                          rvMenu.layoutManager = GridLayoutManager(this@MainActivity, 2)
                          val adapter = RclvItemMenuSheet(this@MainActivity, data)
                          rvMenu.adapter = adapter

                          tvClose.setOnClickListener {
                              dialog.dismiss()
                          }

                          dialog.show()
                      }
                  }
                      
                         
                  }

                  override fun onError(p0: ANError?) {
                     
                  }

              })


      }


        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home,R.id.navigation_history, R.id.navigation_profil, R.id.navigation_contac
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
    }

    private fun redirectToLogin() {

        if (redirectingToLogin || isFinishing || isDestroyed) return

        redirectingToLogin = true

        MyUtil.savePreferencesUtil(
            this,
            Cons.user_id,
            ""
        )

        FirebaseAuth.getInstance().signOut()

        startActivity(
            Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )

        finish()
    }

    private fun checkLogin(): Boolean {

        val user = FirebaseAuth.getInstance().currentUser

        val userId = MyUtil.getPreferencesUtil(this)
            .getString(Cons.user_id, "")
            .orEmpty()

        See.log("Firebase UID: ${user?.uid}")
        See.log("Server User ID tersedia: ${userId.isNotBlank()}")

        val validSession =
            user != null &&
                    !user.uid.isNullOrBlank() &&
                    !user.email.isNullOrBlank() &&
                    userId.isNotBlank() &&
                    userId != "null" &&
                    userId != "0"

        if (!validSession) {
            redirectToLogin()
            return false
        }

        return true
    }

    override fun onStart() {
        super.onStart()

        if (!redirectingToLogin) {
            checkLogin()
        }
    }

    override fun onResume() {
        super.onResume()

        if (!redirectingToLogin) {
            checkLogin()
        }
    }

    @SuppressLint("GestureBackNavigation")
    override fun onBackPressed() {
        val mBuilder = AlertDialog.Builder(this)
        val mView = layoutInflater.inflate(R.layout.dialog_keluar, null)
        mBuilder.setView(mView)
        val btnClose = mView.findViewById<View>(R.id.btnClose) as TextView
        val btnYa = mView.findViewById<View>(R.id.btnYa) as TextView
        val alertDialog = mBuilder.create()
        btnClose.setOnClickListener {
            alertDialog.dismiss()
        }
        btnYa.setOnClickListener {
//            super.onBackPressed()
            finishAffinity()
        }
        alertDialog.show()
    }
}