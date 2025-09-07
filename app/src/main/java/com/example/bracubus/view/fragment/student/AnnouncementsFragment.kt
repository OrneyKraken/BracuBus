package com.example.bracubus.view.fragment.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bracubus.controller.AnnouncementController
import com.example.bracubus.controller.AnnouncementsView
import com.example.bracubus.databinding.FragmentAnnouncementsBinding
import com.example.bracubus.model.entity.Announcement
import com.example.bracubus.model.repository.AnnouncementRepository
import com.example.bracubus.view.adapter.AnnouncementAdapter

class AnnouncementsFragment : Fragment(), AnnouncementsView {
    private var _binding: FragmentAnnouncementsBinding? = null
    private val binding get() = _binding!!
    private val adapter = AnnouncementAdapter()
    private val controller = AnnouncementController(AnnouncementRepository(), this)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAnnouncementsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvAnnouncements.setLayoutManager(LinearLayoutManager(requireContext()))
        binding.rvAnnouncements.adapter = adapter
    }

    override fun onStart() { super.onStart(); controller.start() }
    override fun onStop() { super.onStop(); controller.stop() }

    override fun render(list: List<Announcement>) { adapter.submitList(list) }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
