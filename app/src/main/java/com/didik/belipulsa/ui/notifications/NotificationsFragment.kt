package com.didik.belipulsa.ui.notifications

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.FromTransaksi
import com.didik.belipulsa.R
import com.didik.belipulsa.adapter.RclvItemContac
import com.didik.belipulsa.databinding.FragmentNotificationsBinding
import com.didik.belipulsa.helper.See.Companion.isAppInstalled
import com.didik.belipulsa.model.Contac


class NotificationsFragment : Fragment() {
    private var _binding: FragmentNotificationsBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    lateinit var   contexts: Context

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val notificationsViewModel =
            ViewModelProvider(this).get(NotificationsViewModel::class.java)

        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textNotifications
        val RvContac: RecyclerView = binding.RvContac
         contexts = binding.root.context
        val btncs : Button = binding.btncs

        var listMenu: MutableList<Contac>
        var colSpan = 1
        listMenu = mutableListOf(
            Contac(R.drawable.ic_baseline_mark_email_read_24, "Email", "belipulsa@gmail.com"),
            Contac(R.drawable.ic_baseline_web_24, "Website", "www.belipulsa.com"),
            Contac(R.drawable.ic_baseline_contact_phone_24, "Phone", "+6285706916051")

        )

        RvContac.apply {
            adapter = RclvItemContac(contexts, listMenu)
            layoutManager = GridLayoutManager(contexts, colSpan)
            setHasFixedSize(true)
        }

        btncs.setOnClickListener {
            sendMessage("Hay, Admin Beli Pulsa Mohon info tentang jual pulsa dong..?")
        }




        notificationsViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }
        return root
    }

    fun sendMessage(message: String) {
        var toNumber = "+62 89686590608" // contains spaces.

        toNumber = toNumber.replace("+", "").replace(" ", "")

        val sendIntent = Intent("android.intent.action.MAIN")
        sendIntent.putExtra("jid", "$toNumber@s.whatsapp.net")
        sendIntent.putExtra(Intent.EXTRA_TEXT, message)
        sendIntent.action = Intent.ACTION_SEND
        sendIntent.setPackage("com.whatsapp")
        sendIntent.type = "text/plain"
//        Checking whether whatsapp is installed or not
        if (contexts.packageManager.isAppInstalled("com.whatsapp")) {
            startActivity(sendIntent)
        }else{
            Toast.makeText(
                contexts,
                "Silahkan Install Whatsapp dahulu.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

    }




    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}