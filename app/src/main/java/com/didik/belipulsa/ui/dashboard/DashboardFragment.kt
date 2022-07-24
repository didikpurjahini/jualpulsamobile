package com.didik.belipulsa.ui.dashboard

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.R
import com.didik.belipulsa.adapter.RclvRate
import com.didik.belipulsa.databinding.FragmentDashboardBinding
import com.didik.belipulsa.model.Rate

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val dashboardViewModel =
            ViewModelProvider(this).get(DashboardViewModel::class.java)

        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textDashboard
        val RvRate : RecyclerView = binding.RvRate
        val contexts : Context = binding.root.context
        var listMenu : MutableList<Rate>


        var colSpan = 1
        listMenu = mutableListOf(
            Rate(1, R.drawable.telkomsel,"Rp.30.000,00-Rp.2.500.001,00","0.73","Rp.2.501.000,00-Unlimited", "0.75"),
            Rate(2,R.drawable.axisxl,"Rp.30.000,00-Rp.2.500.001,00","0.75","Rp.2.501.000,00-Unlimited", "0.77"),
            Rate(3,R.drawable.three,"Rp.30.000,00-Rp.2.500.001,00","0.80","Rp.2.501.000,00-Unlimited", "0.82"),
            Rate(4,R.drawable.indosat,"Rp.30.000,00-Rp.2.500.001,00","0.75","Rp.2.501.000,00-Unlimited", "0.76")

        )

        RvRate.apply {
            adapter = RclvRate(contexts,listMenu)
            layoutManager = GridLayoutManager(contexts, colSpan)
            setHasFixedSize(true)
        }




        dashboardViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}