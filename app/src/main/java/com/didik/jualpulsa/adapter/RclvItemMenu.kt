package com.didik.jualpulsa.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.jualpulsa.FromTransaksi
import com.didik.jualpulsa.R
import com.didik.jualpulsa.databinding.ItemHomeRateBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.See
import com.didik.jualpulsa.model.ResponseHome



/*Adapter recycler view untuk menu dashboard*/
class RclvItemMenu(val context: Context, var listItemMenu: List<ResponseHome.Data.Menu?>?) :
    RecyclerView.Adapter<RclvItemMenu.ViewHolder>() {

    class ViewHolder(private val binding: ItemHomeRateBinding) : RecyclerView.ViewHolder(binding.root) {
        fun onBind(menu: ResponseHome.Data.Menu, context: Context) {
//            itemView.iconMenu.setImageDrawable(context.getDrawable(menu.icon_menu!!))

            binding.tvNominalOne.text = "Rp. ${menu.nominalOne}"
            binding.tvNominalTwo.text = "Rp. ${menu.nominalTwo}"
            binding.tvNominalThree.text = "Rp. "+menu.nominalThree
            binding.tvRateOne.text = menu.rateOne+"%"
            binding.tvRateTwo.text = menu.rateTwo+"%"
            binding.tvRateThree.text = menu.rateThree+"%"

            binding.iconMenu.setDefaultImageResId(R.drawable.icon)
            val url_image = MyUtil.getPreferencesUtil(context).getString(Cons.base_url_image,"")
            binding.iconMenu.setImageUrl(url_image+menu.iconMenu)

            if (menu.statusMenu.equals("active")){
                binding.TvClose.visibility = View.GONE
            }else {
                binding.TvClose.visibility = View.VISIBLE
            }

            binding.namaMenu.text = menu.namaMenu
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemHomeRateBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = listItemMenu!!.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listItemMenu?.get(position)
        item?.let { holder.onBind(it, context) }
        holder.itemView.setOnClickListener {
            if (item?.statusMenu.equals("active")){
                val intent = Intent(context, FromTransaksi::class.java)
                intent.putExtra("menu", item?.namaMenu)
                intent.putExtra("id", item?.menuId)
                context.startActivity(intent)
            }else {
                See.toast(context, "Maaf transaksi saat ini sudah Tutup. \n Silahkan coba Esok hari. \n terima kasih")
            }

        }
    }

}