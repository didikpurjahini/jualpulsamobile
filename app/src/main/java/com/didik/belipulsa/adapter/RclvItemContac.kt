package com.didik.belipulsa.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.R
import com.didik.belipulsa.ViewUrl
import com.didik.belipulsa.databinding.ItemContacBinding
import com.didik.belipulsa.databinding.ItemSliderBinding
import com.didik.belipulsa.model.ResponseContac



/*Adapter recycler view untuk menu dashboard*/
class RclvItemContac(val context: Context, var listItemMenu: List<ResponseContac.Data?>?) :
    RecyclerView.Adapter<RclvItemContac.ViewHolder>() {

    class ViewHolder(private val binding: ItemContacBinding) : RecyclerView.ViewHolder(binding.root) {
        fun onBind(contac: ResponseContac.Data, context: Context) {

            if (contac.id.equals("4")) {
                // Sembunyikan elemen UI tertentu
                binding.imgFotoOperator.visibility = View.GONE
                binding.tvTipe.visibility = View.GONE
                binding.tvNama.visibility = View.GONE
            } else {
                // Tampilkan elemen UI untuk item lain
                binding.imgFotoOperator.visibility = View.VISIBLE
                binding.tvTipe.visibility = View.VISIBLE
                binding.tvNama.visibility = View.VISIBLE

                // Set nilai elemen UI
                binding.imgFotoOperator.setImageUrl(contac.icon_contact)
                binding.tvTipe.text = contac.subject_contact
                binding.tvNama.text = contac.detail_contact
            }


        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
//        return ViewHolder(
//            LayoutInflater.from(parent.context)
//                .inflate(R.layout.layout_item_contac, parent, false)
//        )

        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemContacBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = listItemMenu!!.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listItemMenu?.get(position)
        if (item != null) {
            holder.onBind(item, context)
            holder.itemView.setOnClickListener {
                val intent = Intent(context, ViewUrl::class.java)
                intent.putExtra("url", item.detail_contact)
                context.startActivity(intent)
            }
        }

    }

}