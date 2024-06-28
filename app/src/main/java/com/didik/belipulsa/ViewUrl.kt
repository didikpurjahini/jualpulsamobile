package com.didik.belipulsa

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.didik.belipulsa.databinding.ViewUrlBinding

class ViewUrl : AppCompatActivity() {
    private lateinit var binding: ViewUrlBinding
    var url = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ViewUrlBinding.inflate(layoutInflater)
        setContentView(binding.root)
        url = intent.getStringExtra("url").toString()
        binding.webview.visibility = View.VISIBLE
        binding.webview.settings.javaScriptEnabled = true
        requestForWebview()

        binding.btnTryAgain.setOnClickListener {
            binding.webview.visibility = View.GONE
            binding.progressBar.visibility = View.VISIBLE
            binding.layoutSplash.visibility = View.VISIBLE
            binding.layoutNoInternet.visibility = View.GONE
            requestForWebview()
        }


    }

    private fun requestForWebview() {
        if (isOnline(this)) {
            binding.webview.visibility = View.VISIBLE
            binding.layoutNoInternet.visibility = View.GONE
            binding.webview.loadUrl(url)
        } else {
            binding.progressBar.visibility = View.GONE
            binding.webview.visibility = View.GONE
            binding.layoutSplash.visibility = View.GONE
            binding.layoutNoInternet.visibility = View.VISIBLE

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