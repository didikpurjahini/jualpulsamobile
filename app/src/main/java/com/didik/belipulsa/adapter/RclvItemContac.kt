package com.didik.belipulsa.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.belipulsa.R

import com.didik.belipulsa.model.Contac
import kotlinx.android.synthetic.main.layout_item_contac.view.*


/*Adapter recycler view untuk menu dashboard*/
class RclvItemContac(val context: Context, var listItemMenu: MutableList<Contac>) :
    RecyclerView.Adapter<RclvItemContac.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun onBind(contac: Contac, context: Context) {
            itemView.imgFotoOperator.setImageDrawable(context.getDrawable(contac.icon!!))
            itemView.tvTipe.text = contac.tipe
            itemView.tvNama.text = contac.nama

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

    override fun getItemCount(): Int = listItemMenu.size

    override fun onBindViewHolder(holder: RclvItemContac.ViewHolder, position: Int) {
        val item = listItemMenu[position]
        holder.onBind(item, context)
        holder.itemView.setOnClickListener {
//            when(item.nama){
//                "Penjualan" ->{
//                    context.startActivity(Intent(context,MenuPembelianActivity::class.java))
//                }
//                "Keranjang"  ->{
//                    context.startActivity(Intent(context,MenuKeranjangActivity::class.java))
//                }
//                "Kategori"  ->{
//                    context.startActivity(Intent(context,MenuTambahKategoriActivity::class.java))
//                }
//                "Produk"  ->{
//                    context.startActivity(Intent(context,MenuTambahProdukActivity::class.java))
//                }
//                "Pegawai"  ->{
//                    context.startActivity(Intent(context,MenuTambahPegawaiActivity::class.java))
//                }
//                "Laporan" ->{
//                    context.startActivity(Intent(context,LaporanActivity::class.java))
//                }
//                "Neraca" -> {
//                    See.toast(context,context.getString(R.string.label_underdevelopment))
//                }
//                "TOPUP" -> {
//                    See.toast(context,context.getString(R.string.label_underdevelopment))
//                }
//
//            }
        }
    }

}