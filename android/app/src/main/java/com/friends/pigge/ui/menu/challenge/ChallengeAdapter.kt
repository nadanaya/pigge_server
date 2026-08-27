package com.friends.pigge.ui.menu.challenge

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.friends.pigge.databinding.ItemChallengeBinding
import com.friends.pigge.data.entity.ChallengeProgress

data class ChallengeUiItem(
    val challenge: Challenge,
    val progress: ChallengeProgress?
)

class ChallengeAdapter(
    private val onJoin: (Challenge) -> Unit,
    private val onComplete: (Challenge, ChallengeProgress) -> Unit,
    private val onOpenLink: (Challenge) -> Unit
) : RecyclerView.Adapter<ChallengeAdapter.ViewHolder>() {

    private var items: List<ChallengeUiItem> = emptyList()

    fun submitList(newItems: List<ChallengeUiItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChallengeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemChallengeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ChallengeUiItem) {
            val challenge = item.challenge
            val progress = item.progress

            binding.tvEmoji.text = challenge.emoji
            binding.tvTitle.text = challenge.title
            binding.tvDescription.text = challenge.description
            binding.tvReward.text = "+${challenge.rewardPoints}P"

            when {
                progress == null -> {
                    binding.btnAction.text = "참가하기"
                    binding.btnAction.isEnabled = true
                    binding.btnAction.setOnClickListener { onJoin(challenge) }
                }
                progress.completedAt != null -> {
                    if (challenge.link != ChallengeLink.NONE) {
                        // 완료된 챌린지는 관련 화면으로 바로 이동할 수 있게 클릭 가능한 상태로 둔다.
                        binding.btnAction.text = "✅ 완료! 바로가기"
                        binding.btnAction.isEnabled = true
                        binding.btnAction.setOnClickListener { onOpenLink(challenge) }
                    } else {
                        binding.btnAction.text = "✅ 완료!"
                        binding.btnAction.isEnabled = false
                        binding.btnAction.setOnClickListener(null)
                    }
                }
                else -> {
                    binding.btnAction.text = "완료 인증"
                    binding.btnAction.isEnabled = true
                    binding.btnAction.setOnClickListener { onComplete(challenge, progress) }
                }
            }
        }
    }
}
