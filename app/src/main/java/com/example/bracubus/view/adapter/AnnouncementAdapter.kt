package com.example.bracubus.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bracubus.databinding.ItemAnnouncementBinding
import com.example.bracubus.model.entity.Announcement

class AnnouncementAdapter :
    ListAdapter<Announcement, AnnouncementAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Announcement>() {
            override fun areItemsTheSame(o: Announcement, n: Announcement) = o.id == n.id
            override fun areContentsTheSame(o: Announcement, n: Announcement) = o == n
        }
    }

    inner class VH(val bind: ItemAnnouncementBinding) : RecyclerView.ViewHolder(bind.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemAnnouncementBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val a = getItem(position)
        holder.bind.tvTitle.text = a.title
        holder.bind.tvBody.text  = a.body
        holder.bind.tvMeta.text  = a.createdAt?.toDate()?.toString() ?: ""
    }
}
