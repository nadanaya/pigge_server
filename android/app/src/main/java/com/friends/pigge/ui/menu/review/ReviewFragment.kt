package com.friends.pigge.ui.menu.review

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
import com.friends.pigge.databinding.FragmentReviewBinding

class ReviewFragment : Fragment() {

    private var _binding: FragmentReviewBinding? = null
    private val binding get() = _binding!!
    private val reviewViewModel: ReviewViewModel by viewModels()
    private val adapter = ReviewAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReviewBinding.inflate(inflater, container, false)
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
        reviewViewModel.setCurrentUser(userEmail)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.rvReviews.apply {
            adapter = this@ReviewFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        binding.btnSubmit.setOnClickListener {
            binding.btnSubmit.isEnabled = false
            val rating = binding.ratingBar.rating.toInt().coerceIn(1, 5)
            reviewViewModel.submit(rating, binding.etContent.text.toString().trim())
        }

        reviewViewModel.reviews.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        reviewViewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                reviewViewModel.clearToast()
                binding.btnSubmit.isEnabled = true
                if (message.contains("등록됐어요")) {
                    binding.etContent.text.clear()
                }
            }
        }

        reviewViewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
