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
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.friends.pigge.databinding.FragmentCommunityDetailBinding

class CommunityPostDetailFragment : Fragment() {

    private var _binding: FragmentCommunityDetailBinding? = null
    private val binding get() = _binding!!
    private val detailViewModel: CommunityDetailViewModel by viewModels()
    private val adapter = CommunityCommentAdapter()
    private val args: CommunityPostDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCommunityDetailBinding.inflate(inflater, container, false)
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
        detailViewModel.init(userEmail, args.postId)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.tvAuthor.text = "${args.postAuthor} · ${args.postDate}"
        binding.tvContent.text = args.postContent

        binding.rvComments.apply {
            adapter = this@CommunityPostDetailFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        binding.btnSend.setOnClickListener {
            val text = binding.etComment.text.toString().trim()
            if (text.isBlank()) return@setOnClickListener
            detailViewModel.submitComment(text)
            binding.etComment.text.clear()
        }

        detailViewModel.comments.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            if (list.isNotEmpty()) {
                binding.rvComments.scrollToPosition(list.size - 1)
            }
        }

        detailViewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                detailViewModel.clearToast()
            }
        }

        detailViewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
