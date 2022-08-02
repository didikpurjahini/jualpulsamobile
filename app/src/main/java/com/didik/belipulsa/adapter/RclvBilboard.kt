package com.didik.belipulsa.adapter


import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.R
import com.didik.belipulsa.WebviewActivity

import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.model.ResponseHome
import kotlinx.android.synthetic.main.item_slider.view.*


/*Adapter recycler view untuk menu dashboard*/
class RclvBilboard(val context: Context, var listItemMenu: List<ResponseHome.Data.Bilboard?>?) :
    RecyclerView.Adapter<RclvBilboard.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun onBind(dataBilboard: ResponseHome.Data.Bilboard, context: Context) {

//            itemView.image.setDefaultImageResId(R.drawable.icon)
            itemView.image.setImageUrl(Cons.BASE_URL_IMAGE + dataBilboard.icon_bilboard)
            itemView.setOnClickListener {
                val intent = Intent(context, WebviewActivity::class.java)
                intent.putExtra("url", dataBilboard.link)
                context.startActivity(intent)
            }


//            itemView.tvTotal.text = numberToCurrency(dataTodays.total.toInt())
//            itemView.tvTanggal.text = dataTodays.tanggal
//            itemView.tvTrx.text = dataTodays.jumlah_trx+" Invoice"
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RclvBilboard.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_slider, parent, false)
        )
    }

    override fun getItemCount(): Int = listItemMenu!!.size

    override fun onBindViewHolder(holder: RclvBilboard.ViewHolder, position: Int) {
        val item = listItemMenu?.get(position)
        if (item != null) {
            holder.onBind(item, context)
        }

    }

}