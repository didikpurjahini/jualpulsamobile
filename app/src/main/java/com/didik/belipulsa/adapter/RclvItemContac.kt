package com.didik.belipulsa.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.R
import com.didik.belipulsa.WebviewActivity
import com.didik.belipulsa.model.ResponseContac
import kotlinx.android.synthetic.main.layout_item_contac.view.*


/*Adapter recycler view untuk menu dashboard*/
class RclvItemContac(val context: Context, var listItemMenu: List<ResponseContac.Data?>?) :
    RecyclerView.Adapter<RclvItemContac.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun onBind(contac: ResponseContac.Data, context: Context) {
            itemView.imgFotoOperator.setImageUrl(contac.icon_contact)
            itemView.tvTipe.text = contac.subject_contact
            itemView.tvNama.text = contac.detail_contact


        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RclvItemContac.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.layout_item_contac, parent, false)
        )
    }

    override fun getItemCount(): Int = listItemMenu!!.size

    override fun onBindViewHolder(holder: RclvItemContac.ViewHolder, position: Int) {
        val item = listItemMenu?.get(position)
        if (item != null) {
            holder.onBind(item, context)
            holder.itemView.setOnClickListener {
                val intent = Intent(context, WebviewActivity::class.java)
                intent.putExtra("url", item.detail_contact)
                context.startActivity(intent)
            }
        }

    }

}