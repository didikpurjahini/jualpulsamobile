package com.didik.belipulsa.adapter

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.FromTransaksi
import com.didik.belipulsa.R
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.See
import com.didik.belipulsa.model.Menu
import com.didik.belipulsa.model.ResponseHome
import kotlinx.android.synthetic.main.layout_item_menu.view.*


/*Adapter recycler view untuk menu dashboard*/
class RclvItemMenu(val context: Context, var listItemMenu: List<ResponseHome.Data.Menu?>?) :
    RecyclerView.Adapter<RclvItemMenu.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun onBind(menu: ResponseHome.Data.Menu, context: Context) {
//            itemView.iconMenu.setImageDrawable(context.getDrawable(menu.icon_menu!!))

            itemView.iconMenu.setDefaultImageResId(R.drawable.icon)
            itemView.iconMenu.setImageUrl(Cons.BASE_URL_IMAGE+menu.icon_menu)

            if (menu.status_menu.equals("active")){
                itemView.TvClose.visibility = View.GONE
            }else {
                itemView.TvClose.visibility = View.VISIBLE
            }

            itemView.namaMenu.text = menu.nama_menu
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RclvItemMenu.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.layout_item_menu, parent, false)
        )
    }

    override fun getItemCount(): Int = listItemMenu!!.size

    override fun onBindViewHolder(holder: RclvItemMenu.ViewHolder, position: Int) {
        val item = listItemMenu?.get(position)
        item?.let { holder.onBind(it, context) }
        holder.itemView.setOnClickListener {
            if (item?.status_menu.equals("active")){
                val intent = Intent(context, FromTransaksi::class.java)
                intent.putExtra("menu", item?.nama_menu)
                intent.putExtra("id", item?.id)
                context.startActivity(intent)
            }else {
                See.toast(context, "Maaf transaksi saat ini sudah Tutup. \n Silahkan coba Esok hari. \n terima kasih")
            }

        }
    }

}