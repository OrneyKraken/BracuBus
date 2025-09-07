package com.example.bracubus.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bracubus.databinding.ItemEmergencyBinding
import com.example.bracubus.model.entity.Emergency
import java.text.SimpleDateFormat
import java.util.Locale

class EmergencyAdapter(
    private val onResolve: (id: String) -> Unit
) : ListAdapter<Emergency, EmergencyAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemEmergencyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding, onResolve)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        private val binding: ItemEmergencyBinding,
        private val onResolve: (id: String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        fun bind(item: Emergency) {
            binding.tvUser.text = item.userName.ifBlank { item.userId }
            binding.tvMessage.text = item.message

            val route = item.routeId ?: "—"
            val stop  = item.stopId ?: "—"
            val whenStr = item.createdAt?.toDate()?.let { fmt.format(it) } ?: "—"
            binding.tvMeta.text = "Route: $route  •  Stop: $stop  •  $whenStr"

            binding.btnResolve.isEnabled = !item.resolved
            binding.btnResolve.setOnClickListener { onResolve(item.id) }
        }
    }

    private object DIFF : DiffUtil.ItemCallback<Emergency>() {
        override fun areItemsTheSame(oldItem: Emergency, newItem: Emergency): Boolean =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Emergency, newItem: Emergency): Boolean =
            oldItem == newItem
    }
}
