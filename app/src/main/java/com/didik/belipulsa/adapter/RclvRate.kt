package com.didik.belipulsa.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.R
import com.didik.belipulsa.databinding.ItemRateBinding
import com.didik.belipulsa.model.ResponseRate



/*Adapter recycler view untuk menapilkan item user*/
class RclvRate(val context: Context, var listUser: List<ResponseRate.Data?>?) :
    RecyclerView.Adapter<RclvRate.ViewHolder>() {
    class ViewHolder(private val binding: ItemRateBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(rate: ResponseRate.Data, context: Context) {

            binding.tvNominalOne.text = "Rp. ${rate.nominal_one}"
            binding.tvNominalTwo.text = "Rp. ${rate.nominal_two}"
            binding.tvNominalThree.text = "Rp. "+rate.nominal_three
            binding.tvRateOne.text = rate.rate_one+"%"
            binding.tvRateTwo.text = rate.rate_two+"%"
            binding.tvRateThree.text = rate.rate_three+"%"
            binding.imgFotoOperator.setImageUrl(rate.icon_provider)


        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
      val inflater = LayoutInflater.from(parent.context)
        val binding = ItemRateBinding.inflate(inflater,parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = listUser?.size!!

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = listUser?.get(position)
        if (user != null) {
            holder.bind(user, context)
        }
//        holder.itemView.setOnClickListener {
//            val popupMenu = PopupMenu(context, it)
//            popupMenu.menuInflater.inflate(R.menu.menu_edit_item, popupMenu.menu)
//            popupMenu.setOnMenuItemClickListener {item ->
//                when(item.itemId){
//                    R.id.menuEdit -> editItem(user)
//                    R.id.menuHapus -> hapusItem(user)
//                }
//                return@setOnMenuItemClickListener true
//            }
//            popupMenu.show()
//        }
    }


}