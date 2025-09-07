package com.example.bracubus.view.fragment.admin

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bracubus.controller.AdminRoutesController
import com.example.bracubus.controller.AdminRoutesView
import com.example.bracubus.databinding.FragmentManageRoutesBinding
import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.repository.AdminRepository
import com.example.bracubus.model.repository.RouteRepository
import com.example.bracubus.view.adapter.AdminRouteAdapter
import kotlinx.coroutines.launch

class ManageRoutesFragment : Fragment(), AdminRoutesView {
    private var _binding: FragmentManageRoutesBinding? = null
    private val binding get() = _binding!!
    private val adapter = AdminRouteAdapter(
        onDelete = { id ->
            viewLifecycleOwner.lifecycleScope.launch { controller.deleteRoute(id) }
        }
    )
    private val controller by lazy {
        AdminRoutesController(RouteRepository(), AdminRepository(), this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentManageRoutesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvRoutes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRoutes.adapter = adapter

        binding.btnCreate.setOnClickListener {
            val code = binding.etCode.text.toString().trim()
            val name = binding.etName.text.toString().trim()
            if (code.isEmpty() || name.isEmpty()) {
                Toast.makeText(requireContext(), "Code and name required", Toast.LENGTH_LONG).show()
            } else {
                viewLifecycleOwner.lifecycleScope.launch { controller.createRoute(code, name) }
            }
        }
    }

    override fun onStart() { super.onStart(); viewLifecycleOwner.lifecycleScope.launch { controller.loadRoutes() } }

    // AdminRoutesView
    override fun showRoutes(routes: List<Route>) { adapter.submitList(routes) }
    override fun showRoutesError(msg: String) { Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show() }
    override fun showOpMessage(msg: String) { Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show() }
    override fun showOpError(msg: String) { Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show() }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
