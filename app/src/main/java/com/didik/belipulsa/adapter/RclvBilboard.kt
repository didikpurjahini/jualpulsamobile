package com.didik.belipulsa.adapter


import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.ViewUrl
import com.didik.belipulsa.databinding.ItemSliderBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.MyUtil
import com.didik.belipulsa.model.ResponseHome


/*Adapter recycler view untuk menu dashboard*/
class RclvBilboard(val context: Context, var listItemMenu: List<ResponseHome.Data.Bilboard?>?) :
    RecyclerView.Adapter<RclvBilboard.ViewHolder>() {

    class ViewHolder(private val binding: ItemSliderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun onBind(dataBilboard: ResponseHome.Data.Bilboard, context: Context) {

//            itemView.image.setDefaultImageResId(R.drawable.icon)
            val url_image = MyUtil.getPreferencesUtil(context).getString(Cons.base_url_image,"")
            binding.image.setImageUrl(url_image+ dataBilboard.icon_bilboard)
            itemView.setOnClickListener {
                val intent = Intent(context, ViewUrl::class.java)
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
    ): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemSliderBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = listItemMenu!!.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listItemMenu?.get(position)
        if (item != null) {
            holder.onBind(item, context)
        }

    }

}