package com.example.bracubus.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bracubus.databinding.ItemTripBinding
import com.example.bracubus.model.entity.Trip

class TripAdapter(
    private val onBook: (Trip) -> Unit
) : ListAdapter<Trip, TripAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Trip>() {
            override fun areItemsTheSame(o: Trip, n: Trip) = o.id == n.id
            override fun areContentsTheSame(o: Trip, n: Trip) = o == n
        }
    }

    inner class VH(val b: ItemTripBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemTripBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = getItem(position)
        val available = (t.capacity - t.bookedCount).coerceAtLeast(0)

        holder.b.tvTitle.text = "Dep ${t.departureTime} → Arr ${t.arrivalTime}"
        holder.b.tvMeta.text  = "Capacity: ${t.capacity} • Booked: ${t.bookedCount} • Available: $available"

        holder.b.tvStatus.apply {
            visibility = if (t.status == "SCHEDULED") View.GONE else View.VISIBLE
            text = t.status
        }

        holder.b.btnBook.apply {
            isEnabled = (available > 0) && (t.status == "SCHEDULED")
            text = if (available > 0) "Book" else "Full"
            setOnClickListener {
                if (!isEnabled) return@setOnClickListener
                // Debounce UI right away to avoid spamming multiple bookings
                isEnabled = false
                onBook(t)
            }
        }
    }
}
