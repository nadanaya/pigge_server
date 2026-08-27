package com.friends.pigge.ui.menu.goal

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.friends.pigge.databinding.FragmentGoalBinding
import java.text.NumberFormat
import java.util.Locale

class GoalFragment : Fragment() {

    private var _binding: FragmentGoalBinding? = null
    private val binding get() = _binding!!
    private val goalViewModel: GoalViewModel by viewModels()

    private val numberFormat = NumberFormat.getNumberInstance(Locale.KOREA)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGoalBinding.inflate(inflater, container, false)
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
        goalViewModel.setCurrentUser(userEmail)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.btnCreateGoal.setOnClickListener {
            val title = binding.etGoalTitle.text.toString().trim()
            val target = binding.etGoalTarget.text.toString().trim().toLongOrNull()
            if (title.isBlank() || target == null || target <= 0) {
                Toast.makeText(requireContext(), "목표 이름과 금액을 올바르게 입력해주세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            goalViewModel.createGoal(title, target)
        }

        binding.btnDeleteGoal.setOnClickListener {
            val goal = goalViewModel.activeGoal.value ?: return@setOnClickListener
            goalViewModel.deleteGoal(goal.id)
        }

        binding.btnAddSaving.setOnClickListener {
            val goal = goalViewModel.activeGoal.value ?: return@setOnClickListener
            showAddSavingDialog(goal.id)
        }

        goalViewModel.activeGoal.observe(viewLifecycleOwner) { goal ->
            if (goal == null) {
                binding.createGoalGroup.visibility = View.VISIBLE
                binding.goalProgressGroup.visibility = View.GONE
            } else {
                binding.createGoalGroup.visibility = View.GONE
                binding.goalProgressGroup.visibility = View.VISIBLE
                binding.tvGoalTitle.text = goal.title
                val percent = if (goal.targetAmount > 0)
                    ((goal.savedAmount * 100) / goal.targetAmount).toInt().coerceIn(0, 100)
                else 0
                binding.progressGoal.progress = percent
                binding.tvGoalProgress.text =
                    "${numberFormat.format(goal.savedAmount)} / ${numberFormat.format(goal.targetAmount)}원 ($percent%)"
                if (percent >= 100) {
                    binding.tvGoalProgress.text = "🎉 목표 달성! " + binding.tvGoalProgress.text
                }
            }
        }
    }

    private fun showAddSavingDialog(goalId: Int) {
        val input = EditText(requireContext()).apply {
            hint = "추가할 금액"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(requireContext())
            .setTitle("저축 추가하기")
            .setView(input)
            .setPositiveButton("추가") { _, _ ->
                val amount = input.text.toString().trim().toLongOrNull()
                if (amount != null && amount > 0) {
                    goalViewModel.addToSaved(goalId, amount)
                } else {
                    Toast.makeText(requireContext(), "올바른 금액을 입력해주세요", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("취소", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
