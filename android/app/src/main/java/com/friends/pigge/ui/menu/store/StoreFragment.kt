package com.friends.pigge.ui.menu.store

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.friends.pigge.databinding.FragmentStoreBinding

class StoreFragment : Fragment() {

    private var _binding: FragmentStoreBinding? = null
    private val binding get() = _binding!!
    private val storeViewModel: StoreViewModel by viewModels()
    private lateinit var adapter: StoreAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
        val userEmail = prefs.getString("currentUserEmail", null)
        if (userEmail == null) {
            Toast.makeText(requireContext(), "로그인이 필요해요", Toast.LENGTH_SHORT).show()
            return
        }
        storeViewModel.setCurrentUser(userEmail)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        adapter = StoreAdapter(
            onBuy = { item ->
                storeViewModel.purchase(item) { _, message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            },
            onEquipToggle = { item ->
                storeViewModel.toggleEquip(item) { message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            }
        )
        binding.rvStore.apply {
            adapter = this@StoreFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        storeViewModel.purchasedItems.observe(viewLifecycleOwner) { purchased ->
            adapter.submit(purchased)
        }
        storeViewModel.availablePoints.observe(viewLifecycleOwner) { points ->
            binding.tvPoints.text = "✨ ${points}P"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
