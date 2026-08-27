package com.friends.pigge.ui.menu.community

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
import com.friends.pigge.databinding.FragmentCommunityBinding

class CommunityFragment : Fragment() {

    private var _binding: FragmentCommunityBinding? = null
    private val binding get() = _binding!!
    private val communityViewModel: CommunityViewModel by viewModels()
    private lateinit var adapter: CommunityPostAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCommunityBinding.inflate(inflater, container, false)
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
        communityViewModel.setCurrentUser(userEmail)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        adapter = CommunityPostAdapter { post ->
            val action = CommunityFragmentDirections.actionCommunityFragmentToCommunityPostDetailFragment(
                postId = post.id,
                postAuthor = post.userEmail,
                postContent = post.content,
                postDate = post.createdAt?.take(10) ?: ""
            )
            findNavController().navigate(action)
        }
        binding.rvPosts.apply {
            adapter = this@CommunityFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        binding.btnPost.setOnClickListener {
            binding.btnPost.isEnabled = false
            communityViewModel.submit(binding.etContent.text.toString().trim())
        }

        communityViewModel.posts.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        communityViewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                communityViewModel.clearToast()
                binding.btnPost.isEnabled = true
                if (message.contains("등록됐어요")) {
                    binding.etContent.text.clear()
                }
            }
        }

        communityViewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
