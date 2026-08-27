package com.friends.pigge.ui.menu.store

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.friends.pigge.data.db.AppDatabase
import com.friends.pigge.data.entity.PurchasedItem
import com.friends.pigge.ui.menu.challenge.ChallengeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val challengeDao = AppDatabase.getInstance(application).challengeProgressDao()
    private val purchaseDao = AppDatabase.getInstance(application).purchasedItemDao()

    private val _userEmail = MutableLiveData<String>()

    private val completedChallenges = _userEmail.switchMap { email ->
        challengeDao.getAllForUser(email)
    }

    val purchasedItems: LiveData<List<PurchasedItem>> = _userEmail.switchMap { email ->
        purchaseDao.getAllForUser(email)
    }

    /** 완료한 챌린지 보상 포인트 합계 - 구매에 쓴 포인트 합계 */
    val availablePoints: LiveData<Int> = MediatorLiveData<Int>().apply {
        var earned = 0
        var spent = 0
        fun recompute() { value = (earned - spent).coerceAtLeast(0) }

        addSource(completedChallenges) { list ->
            earned = list.filter { it.completedAt != null }
                .sumOf { ChallengeCatalog.byKey(it.challengeKey).rewardPoints }
            recompute()
        }
        addSource(purchasedItems) { list ->
            spent = list.sumOf { StoreCatalog.byKey(it.itemKey).cost }
            recompute()
        }
    }

    fun setCurrentUser(email: String) {
        if (_userEmail.value == email) return
        _userEmail.value = email
    }

    fun purchase(item: StoreItem, onResult: (success: Boolean, message: String) -> Unit) {
        val email = _userEmail.value ?: return
        val owned = purchasedItems.value.orEmpty().any { it.itemKey == item.key }
        if (owned) {
            onResult(false, "이미 보유한 아이템이에요")
            return
        }
        val points = availablePoints.value ?: 0
        if (points < item.cost) {
            onResult(false, "포인트가 부족해요 (${points}P 보유)")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            purchaseDao.purchase(PurchasedItem(userEmail = email, itemKey = item.key))
        }
        onResult(true, "🎉 ${item.name} 구매 완료!")
    }

    /**
     * 보유한 아이템을 장착/해제한다. 스킨·테두리처럼 한 번에 하나만 장착 가능한 카테고리는
     * 새로 장착하기 전에 같은 카테고리의 다른 아이템을 먼저 전부 해제한다.
     */
    fun toggleEquip(item: StoreItem, onResult: (message: String) -> Unit) {
        val email = _userEmail.value ?: return
        val current = purchasedItems.value.orEmpty().find { it.itemKey == item.key }
        if (current == null) {
            onResult("먼저 구매해야 장착할 수 있어요")
            return
        }
        val willEquip = !current.equipped
        viewModelScope.launch(Dispatchers.IO) {
            if (willEquip && item.category != StoreItemCategory.BADGE) {
                purchaseDao.unequipKeys(email, StoreCatalog.keysInCategory(item.category))
            }
            purchaseDao.setEquipped(email, item.key, willEquip)
        }
        onResult(if (willEquip) "${item.emoji} ${item.name} 장착! 프로필에서 확인해보세요" else "${item.name} 장착 해제했어요")
    }
}
