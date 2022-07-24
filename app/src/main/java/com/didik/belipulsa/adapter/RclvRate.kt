package com.didik.belipulsa.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.R
import com.didik.belipulsa.model.Rate
import kotlinx.android.synthetic.main.layout_item_rate.view.*


/*Adapter recycler view untuk menapilkan item user*/
class RclvRate(val context: Context, var listUser : MutableList<Rate>): RecyclerView.Adapter<RclvRate.ViewHolder>() {
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(rate: Rate, context: Context){

            itemView.tvNominalOne.text = rate.nominalOne
            itemView.tvNominalTwo.text = rate.nominalTwo
            itemView.tvRateOne.text = rate.rateOne
            itemView.tvRateTwo.text = rate.rateTwo
            itemView.imgFotoOperator.setImageDrawable(context.getDrawable(rate.image!!))


        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.layout_item_rate, parent, false))
    }

    override fun getItemCount(): Int = listUser.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = listUser[position]
        holder.bind(user , context)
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