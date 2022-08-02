package com.didik.belipulsa.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.R
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.model.ResponseRate
import kotlinx.android.synthetic.main.layout_item_rate.view.*


/*Adapter recycler view untuk menapilkan item user*/
class RclvRate(val context: Context, var listUser: List<ResponseRate.Data?>?) :
    RecyclerView.Adapter<RclvRate.ViewHolder>() {
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(rate: ResponseRate.Data, context: Context) {

            itemView.tvNominalOne.text = "Rp. ${rate.nominal_one}"
            itemView.tvNominalTwo.text = "Rp. ${rate.nominal_two}"
            itemView.tvNominalThree.text = "Rp. "+rate.nominal_three
            itemView.tvRateOne.text = rate.rate_one+"%"
            itemView.tvRateTwo.text = rate.rate_two+"%"
            itemView.tvRateThree.text = rate.rate_three+"%"
            itemView.imgFotoOperator.setImageUrl(rate.icon_provider)


        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.layout_item_rate, parent, false)
        )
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