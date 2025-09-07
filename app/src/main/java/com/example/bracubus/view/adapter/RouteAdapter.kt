package com.example.bracubus.view.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bracubus.databinding.ItemRouteBinding
import com.example.bracubus.model.entity.Route


class RouteAdapter(private val onClick: (Route) -> Unit) :
    ListAdapter<Route, RouteAdapter.VH>(DIFF) {


    companion object { val DIFF = object : DiffUtil.ItemCallback<Route>() {
        override fun areItemsTheSame(o: Route, n: Route) = o.id == n.id
        override fun areContentsTheSame(o: Route, n: Route) = o == n
    }}


    inner class VH(val bind: ItemRouteBinding) : RecyclerView.ViewHolder(bind.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemRouteBinding.inflate(LayoutInflater.from(parent.context), parent, false))


    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.bind.tvCode.text = item.code
        holder.bind.tvName.text = item.name
        holder.bind.root.setOnClickListener { onClick(item) }
    }
}