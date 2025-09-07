package com.example.bracubus.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bracubus.databinding.ItemAdminRouteBinding
import com.example.bracubus.model.entity.Route

class AdminRouteAdapter(
    private val onDelete: (String) -> Unit
) : ListAdapter<Route, AdminRouteAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Route>() {
            override fun areItemsTheSame(o: Route, n: Route) = o.id == n.id
            override fun areContentsTheSame(o: Route, n: Route) = o == n
        }
    }

    inner class VH(val b: ItemAdminRouteBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemAdminRouteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = getItem(position)
        holder.b.tvCode.text = r.code
        holder.b.tvName.text = r.name
        holder.b.btnDelete.setOnClickListener { onDelete(r.id) }
    }
}
