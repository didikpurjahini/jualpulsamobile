package com.didik.belipulsa.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.FromTransaksi
import com.didik.belipulsa.R
import com.didik.belipulsa.databinding.ItemMenuBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.MyUtil
import com.didik.belipulsa.helper.See

import com.didik.belipulsa.model.ResponseMenu


/*Adapter recycler view untuk menu dashboard*/
class RclvItemMenuSheet(val context: Context, var listItemMenu: List<ResponseMenu.Data>) :
    RecyclerView.Adapter<RclvItemMenuSheet.ViewHolder>() {

    class ViewHolder(private val binding: ItemMenuBinding) : RecyclerView.ViewHolder(binding.root) {
        fun onBind(menu: ResponseMenu.Data, context: Context) {
//            itemView.iconMenu.setImageDrawable(context.getDrawable(menu.icon_menu!!))

            binding.iconMenu.setDefaultImageResId(R.drawable.icon)

            binding.iconMenu.setImageUrl(menu.icon_menu)

            if (menu.status_menu.equals("active")) {
                binding.TvClose.visibility = View.GONE
            } else {
                binding.TvClose.visibility = View.VISIBLE
            }

            binding.namaMenu.text = menu.nama_menu
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemMenuBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = listItemMenu.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listItemMenu.get(position)
        item.let { holder.onBind(it, context) }
        holder.itemView.setOnClickListener {
            if (item.status_menu.equals("active")) {
                val intent = Intent(context, FromTransaksi::class.java)
                intent.putExtra("menu", item.nama_menu)
                intent.putExtra("id", item.id)
//                Toast.makeText(context,"{item.id} "+ item.id, Toast.LENGTH_SHORT).show()
                context.startActivity(intent)
            } else {
                See.toast(
                    context,
                    "Maaf transaksi saat ini sudah Tutup. \n Silahkan coba Esok hari. \n terima kasih"
                )
            }

        }
    }

}