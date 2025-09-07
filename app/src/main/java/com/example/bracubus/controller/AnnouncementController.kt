package com.example.bracubus.controller

import com.example.bracubus.model.entity.Announcement
import com.example.bracubus.model.repository.AnnouncementRepository
import com.google.firebase.firestore.ListenerRegistration

interface AnnouncementsView { fun render(list: List<Announcement>) }

class AnnouncementController(
    private val repo: AnnouncementRepository,
    private val view: AnnouncementsView
) {
    private var reg: ListenerRegistration? = null
    fun start() { reg = repo.listenActive { view.render(it) } }
    fun stop() { reg?.remove(); reg = null }
}
