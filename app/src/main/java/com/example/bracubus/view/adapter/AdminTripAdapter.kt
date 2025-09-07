package com.example.bracubus.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bracubus.databinding.ItemAdminTripBinding
import com.example.bracubus.model.entity.Trip

class AdminTripAdapter :
    ListAdapter<Trip, AdminTripAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Trip>() {
            override fun areItemsTheSame(o: Trip, n: Trip) = o.id == n.id
            override fun areContentsTheSame(o: Trip, n: Trip) = o == n
        }
    }

    inner class VH(val b: ItemAdminTripBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemAdminTripBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = getItem(position)

        val day = t.serviceDate?.toDate()?.toString()?.substring(0, 10) ?: "—"
        val cap = "${t.bookedCount}/${t.capacity}"
        val title = if (t.routeName.isNotBlank()) t.routeName else t.routeId
        val bus = if (t.busPlate.isNotBlank()) " • Bus ${t.busPlate}" else ""

        holder.b.tvTitle.text = "$title • $day ${t.departureTime}$bus"
        holder.b.tvMeta.text = "Seats: $cap"
        holder.b.tvStatus.apply {
            visibility = if (t.status == "SCHEDULED") View.GONE else View.VISIBLE
            text = t.status
        }
    }
}
