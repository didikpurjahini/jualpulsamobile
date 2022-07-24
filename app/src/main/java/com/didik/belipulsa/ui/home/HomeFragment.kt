package com.didik.belipulsa.ui.home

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
import androidx.viewpager.widget.ViewPager
import com.didik.belipulsa.R
import com.didik.belipulsa.adapter.AdapterSlider
import com.didik.belipulsa.adapter.RclvItemMenu
import com.didik.belipulsa.databinding.FragmentHomeBinding
import com.didik.belipulsa.model.Menu
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    lateinit var timer: Timer

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val homeViewModel =
            ViewModelProvider(this).get(HomeViewModel::class.java)

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textHome
        val RvMenuHome : RecyclerView = binding.RvMenuHome
        val vpSlider : ViewPager = binding.vpSlider
        val contexts : Context = binding.root.context

        val arrSlider = ArrayList<Int>()
        arrSlider.add(R.drawable.slider1)
        arrSlider.add(R.drawable.slider2)
        arrSlider.add(R.drawable.slider3)

        val adapterSlider = AdapterSlider(arrSlider, contexts)
        vpSlider.adapter = adapterSlider


        val timerTask: TimerTask = object : TimerTask() {
            override fun run() {
                vpSlider.post(Runnable { vpSlider.setCurrentItem((vpSlider.getCurrentItem() + 1) % arrSlider.size) })
            }
        }
        timer = Timer()
        timer.schedule(timerTask, 3000, 3000)
        var listMenu : MutableList<Menu>


        var colSpan = 3
        listMenu = mutableListOf(
            Menu(R.drawable.axisxl,"Axis"),
            Menu(R.drawable.three,"Three"),
            Menu(R.drawable.telkomsel,"Telkomsel"),
            Menu(R.drawable.indosat,"Indosat")
        )

        RvMenuHome.apply {
            adapter = RclvItemMenu(contexts,listMenu)
            layoutManager = GridLayoutManager(contexts, colSpan)
            setHasFixedSize(true)
        }



        homeViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}