package com.didik.jualpulsa.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.didik.jualpulsa.databinding.ItemRekeningBinding
import com.didik.jualpulsa.model.Rekening

class RclvRekening(
    private val context: Context,
    private val list: List<Rekening>,
    private val onEdit: (Rekening) -> Unit,
    private val onDelete: (Rekening) -> Unit
) : RecyclerView.Adapter<RclvRekening.ViewHolder>() {

    class ViewHolder(val binding: ItemRekeningBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemRekeningBinding.inflate(LayoutInflater.from(context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.apply {
            tvBankName.text = item.paymentTbNamePay+"-"+item.paymentTbCostPay
            tvAccountNumber.text = item.noRekening
            tvAccountHolder.text = item.namaRekening
            
            btnEdit.setOnClickListener { onEdit(item) }
            btnDelete.setOnClickListener { onDelete(item) }
        }
    }

    override fun getItemCount(): Int = list.size
}
