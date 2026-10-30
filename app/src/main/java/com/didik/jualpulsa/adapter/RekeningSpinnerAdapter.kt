package com.didik.jualpulsa.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.didik.jualpulsa.R
import com.didik.jualpulsa.model.Rekening

class RekeningSpinnerAdapter(
    context: Context,
    private val rekeningList: List<Rekening>
) : ArrayAdapter<Rekening>(context, 0, rekeningList) {

    var selectedPosition: Int = -1

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        return createItemView(position, convertView, parent)
    }

    override fun getDropDownView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        return createItemView(position, convertView, parent)
    }

    private fun createItemView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {

        val view = convertView ?: LayoutInflater.from(context).inflate(
            R.layout.item_spinner_rekening,
            parent,
            false
        )

        val rekening = rekeningList[position]

        val formattedCost = try {
            "Rp " + String.format(
                "%,d",
                rekening.paymentTbCostPay.toDouble().toLong()
            )
        } catch (e: Exception) {
            rekening.paymentTbCostPay
        }

        view.findViewById<TextView>(R.id.tvNamaBank).text =
            "${rekening.paymentTbNamePay} - $formattedCost"

        view.findViewById<TextView>(R.id.tvNoRekening).text =
            "No. Rekening: ${rekening.noRekening}"

        view.findViewById<TextView>(R.id.tvAtasNama).text =
            "Atas Nama: ${rekening.namaRekening}"

        val backgroundRes = if (position == selectedPosition) {
            R.drawable.bg_rekening_selected
        } else {
            R.drawable.bg_rekening_normal
        }

        view.setBackgroundResource(backgroundRes)

        return view
    }

    fun setSelectedItem(position: Int) {
        selectedPosition = position
        notifyDataSetChanged()
    }
}
