package com.example.bracubus.view.fragment.admin

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bracubus.databinding.FragmentPostAnnouncementBinding
import com.example.bracubus.model.repository.AnnouncementRepository
import com.example.bracubus.model.repository.AuthRepository
import com.example.bracubus.model.repository.Result
import kotlinx.coroutines.launch

class PostAnnouncementFragment : Fragment() {
    private var _binding: FragmentPostAnnouncementBinding? = null
    private val binding get() = _binding!!

    private val repo = AnnouncementRepository()
    private val auth = AuthRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPostAnnouncementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnPost.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val body = binding.etBody.text.toString().trim()
            val uid = auth.currentUid()

            if (title.isEmpty() || body.isEmpty()) {
                Toast.makeText(requireContext(), "Title and body required", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (uid == null) {
                Toast.makeText(requireContext(), "Not signed in", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            binding.progress.visibility = View.VISIBLE
            binding.btnPost.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                when (val r = repo.post(title, body, uid)) {
                    is Result.Success -> {
                        Toast.makeText(requireContext(), "Announcement posted", Toast.LENGTH_LONG).show()
                        binding.etTitle.setText("")
                        binding.etBody.setText("")
                    }
                    is Result.Error -> {
                        Toast.makeText(requireContext(), r.message, Toast.LENGTH_LONG).show()
                    }
                }
                binding.progress.visibility = View.GONE
                binding.btnPost.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
