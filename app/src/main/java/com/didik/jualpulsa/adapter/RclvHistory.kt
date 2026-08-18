package com.didik.jualpulsa.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.didik.jualpulsa.R
import com.didik.jualpulsa.databinding.ItemHistoryBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.model.ResponseListTrxV2
import com.didik.jualpulsa.ui.history.DetailHistoryActivity


/*Adapter recycler view untuk menapilkan item user*/
class RclvHistory(val context: Context, var listUser: List<ResponseListTrxV2.Data?>?) :
    RecyclerView.Adapter<RclvHistory.ViewHolder>() {
    class ViewHolder(private val binding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(rate: ResponseListTrxV2.Data, context: Context) {

//            binding.tvNominalOne.text = "Rp. ${rate.nominal_one}"
//            binding.tvNominalTwo.text = "Rp. ${rate.nominal_two}"
//            binding.tvNominalThree.text = "Rp. " + rate.nominal_three
//            binding.tvRateOne.text = rate.rate_one + "%"
//            binding.tvRateTwo.text = rate.rate_two + "%"
//            binding.tvRateThree.text = rate.rate_three + "%"
            val url_image = MyUtil.getPreferencesUtil(context).getString(Cons.base_url_image,"")
            binding.imgFotoOperator.setImageUrl(url_image+rate.icon_menu)
            binding.tvStatusTrx.setText(rate.status)
            when (rate.status) {
                "SUKSES" -> {
                    binding.tvStatusTrx.text = rate.status
                    binding.tvStatusTrx.setTextColor(ContextCompat.getColor(context, R.color.green))
                }
                "PENDING" -> {
                    binding.tvStatusTrx.text = rate.status
                    binding.tvStatusTrx.setTextColor(ContextCompat.getColor(context, R.color.yello))
                }
                "GAGAL" -> {
                    binding.tvStatusTrx.text = rate.status
                    binding.tvStatusTrx.setTextColor(ContextCompat.getColor(context, R.color.red))
                }
            }

            binding.tvJumlahTrx.setText(MyUtil.numberToCurrency(rate.nominal.toInt()))
            binding.tvTipeTrx.setText(rate.bank)


        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemHistoryBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = listUser?.size!!

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = listUser?.get(position)
        if (user != null) {
            holder.bind(user, context)
        }
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetailHistoryActivity::class.java)
            if (user != null) {
                intent.putExtra(Cons.id, user.id)
                intent.putExtra(Cons.user_id, user.user_id)
                intent.putExtra(Cons.atasnama, user.atasnama)
                intent.putExtra(Cons.bank, user.bank)
                intent.putExtra(Cons.nominal, user.nominal)
                intent.putExtra(Cons.norekening, user.norekening)
                intent.putExtra(Cons.transfer, user.transfer)
                intent.putExtra(Cons.nocenter, user.nocenter)
                intent.putExtra(Cons.noadmin, user.noadmin)
                intent.putExtra(Cons.nohp,user.nohp)
                intent.putExtra(Cons.upload, user.upload)
                intent.putExtra(Cons.icon_menu, user.icon_menu)
            }
            context.startActivity(intent)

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
        }
    }


}