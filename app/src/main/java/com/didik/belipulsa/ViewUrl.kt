package com.didik.belipulsa

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import kotlinx.android.synthetic.main.view_url.*

class ViewUrl : AppCompatActivity() {
    var url = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.view_url)
        url = intent.getStringExtra("url").toString()
        webview.visibility = View.VISIBLE
        webview.settings.setJavaScriptEnabled(true)
        requestForWebview()

        btn_try_again.setOnClickListener {
            webview.visibility = View.GONE
            progressBar.visibility = View.VISIBLE
            layout_splash.visibility = View.VISIBLE
            layout_no_internet.visibility = View.GONE
            requestForWebview()
        }


    }

    private fun requestForWebview() {
        if (isOnline(this)) {
            webview.visibility = View.VISIBLE
            layout_no_internet.visibility = View.GONE
            webview.loadUrl(url)
        } else {
            progressBar.visibility = View.GONE
            webview.visibility = View.GONE
            layout_splash.visibility = View.GONE
            layout_no_internet.visibility = View.VISIBLE

            return
        }
    }

    fun isOnline(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (connectivityManager != null) {
            val capabilities =
                connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
            if (capabilities != null) {
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                    Log.i("Internet", "NetworkCapabilities.TRANSPORT_CELLULAR")
                    return true
                } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    Log.i("Internet", "NetworkCapabilities.TRANSPORT_WIFI")
                    return true
                } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                    Log.i("Internet", "NetworkCapabilities.TRANSPORT_ETHERNET")
                    return true
                }
            }
        }
        return false
    }

}