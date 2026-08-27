package com.friends.pigge.ui.menu.challenge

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
import com.friends.pigge.R
import com.friends.pigge.databinding.FragmentChallengeBinding

class ChallengeFragment : Fragment() {

    private var _binding: FragmentChallengeBinding? = null
    private val binding get() = _binding!!
    private val challengeViewModel: ChallengeViewModel by viewModels()
    private lateinit var adapter: ChallengeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChallengeBinding.inflate(inflater, container, false)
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
        challengeViewModel.setCurrentUser(userEmail)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        adapter = ChallengeAdapter(
            onJoin = { challenge -> challengeViewModel.join(challenge.key) },
            onComplete = { challenge, progress ->
                challengeViewModel.verifyAndComplete(challenge, progress.id)
            },
            onOpenLink = { challenge -> navigateToLink(challenge.link) }
        )
        binding.rvChallenges.apply {
            adapter = this@ChallengeFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        challengeViewModel.progressList.observe(viewLifecycleOwner) { progressList ->
            val byKey = progressList.associateBy { it.challengeKey }
            val items = ChallengeCatalog.all.map { challenge ->
                ChallengeUiItem(challenge, byKey[challenge.key])
            }
            adapter.submitList(items)
        }

        challengeViewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                challengeViewModel.clearToast()
            }
        }
    }

    /** 완료된 챌린지의 "바로가기"를 눌렀을 때 관련 화면으로 이동한다. */
    private fun navigateToLink(link: ChallengeLink) {
        val destinationId = when (link) {
            ChallengeLink.HOME -> R.id.homeFragment
            ChallengeLink.GOAL -> R.id.goalFragment
            ChallengeLink.REPORT -> R.id.reportFragment
            ChallengeLink.STORE -> R.id.storeFragment
            ChallengeLink.CHAT -> R.id.analysisFragment
            ChallengeLink.NONE -> null
        } ?: return
        findNavController().navigate(destinationId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
