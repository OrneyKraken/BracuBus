package com.example.bracubus.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bracubus.R
import com.example.bracubus.model.entity.Booking
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

class BookingAdapter(
    private val canCancel: (Booking) -> Boolean = { true },
    private val onCancel: (Booking) -> Unit
) : ListAdapter<Booking, BookingAdapter.VH>(DIFF) {

    object DIFF : DiffUtil.ItemCallback<Booking>() {
        override fun areItemsTheSame(oldItem: Booking, newItem: Booking) =
            oldItem.bookingId == newItem.bookingId
        override fun areContentsTheSame(oldItem: Booking, newItem: Booking) =
            oldItem == newItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), canCancel, onCancel)
    }

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvRoute = itemView.findViewById<TextView>(R.id.tvRoute)
        private val chipStatus = itemView.findViewById<Chip>(R.id.chipStatus)
        private val tvWhen = itemView.findViewById<TextView>(R.id.tvWhen)
        private val tvMeta = itemView.findViewById<TextView>(R.id.tvMeta)
        private val btnCancel = itemView.findViewById<MaterialButton>(R.id.btnCancel)

        fun bind(b: Booking, canCancel: (Booking) -> Boolean, onCancel: (Booking) -> Unit) {
            val route = b.routeName?.takeIf { it.isNotBlank() } ?: b.routeId
            tvRoute.text = route

            chipStatus.text = b.status
            chipStatus.isEnabled = false
            chipStatus.isCheckable = false

            val day = b.serviceDate.formatYmd() ?: "—"
            val time = b.departureTime?.takeIf { it.isNotBlank() } ?: "—"
            val bus = b.busPlate?.takeIf { it.isNotBlank() } ?: "—"
            tvWhen.text = "$day $time • ${itemView.context.getString(R.string.bus)} $bus"

            val seats = if (b.seatCount == 1) {
                "1 ${itemView.context.getString(R.string.seat)}"
            } else {
                "${b.seatCount} ${itemView.context.getString(R.string.seats)}"
            }
            val shortId = if (b.bookingId.length > 10) "#${b.bookingId.take(10)}…" else "#${b.bookingId}"
            tvMeta.text = "$seats • $shortId"

            val showCancel = b.status == "CONFIRMED" && canCancel(b)
            btnCancel.visibility = if (showCancel) View.VISIBLE else View.GONE
            btnCancel.setOnClickListener { onCancel(b) }
        }
    }
}

private fun Timestamp?.formatYmd(): String? {
    val d = this?.toDate() ?: return null
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(d)
}
