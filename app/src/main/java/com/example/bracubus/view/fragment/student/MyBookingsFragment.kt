package com.example.bracubus.view.fragment.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bracubus.databinding.FragmentMyBookingsBinding
import com.example.bracubus.model.entity.Booking
import com.example.bracubus.model.repository.BookingRepository
import com.example.bracubus.model.util.Result
import com.example.bracubus.view.adapter.BookingAdapter
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MyBookingsFragment : Fragment() {
    private var _binding: FragmentMyBookingsBinding? = null
    private val binding get() = _binding!!

    private val repo = BookingRepository()
    private val auth by lazy { FirebaseAuth.getInstance() }

    private lateinit var adapter: BookingAdapter
    private var reg: ListenerRegistration? = null
    private var indexHintShown = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = BookingAdapter(
            canCancel = { b -> canCancelNow(b) },
            onCancel = { b -> cancel(b) }
        )
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        val uid = auth.currentUser?.uid ?: return
        binding.progress.visibility = View.VISIBLE

        reg = repo.listenMine(
            uid = uid,
            onChange = { list ->
                adapter.submitList(list)
                binding.empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.progress.visibility = View.GONE
            },
            onError = { err ->
                // If it's the “requires an index” case, we will fall back automatically.
                // Show a small hint once; otherwise, show the generic message.
                binding.progress.visibility = View.GONE
                if (!indexHintShown && err is FirebaseFirestoreException &&
                    err.code == FirebaseFirestoreException.Code.FAILED_PRECONDITION
                ) {
                    indexHintShown = true
                    Toast.makeText(
                        requireContext(),
                        "Building index or using fallback order… your bookings will appear shortly.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Couldn’t load bookings (${err.message}). See Logcat for details.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    override fun onStop() {
        super.onStop()
        reg?.remove(); reg = null
    }

    private fun cancel(b: Booking) {
        val uid = auth.currentUser?.uid ?: return
        binding.progress.visibility = View.VISIBLE
        MainScope().launch {
            when (val r = repo.cancel(b.bookingId, uid)) {
                is Result.Success -> Toast.makeText(requireContext(), "Booking cancelled", Toast.LENGTH_SHORT).show()
                is Result.Error -> Toast.makeText(requireContext(), r.message, Toast.LENGTH_LONG).show()
            }
            binding.progress.visibility = View.GONE
        }
    }

    private fun canCancelNow(b: Booking): Boolean {
        if (b.status != "CONFIRMED") return false
        val nowSec = Timestamp.now().seconds
        val daySec = b.serviceDate?.seconds ?: return true // let rules guard if missing
        return daySec > nowSec // allow cancel only for future trips
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
