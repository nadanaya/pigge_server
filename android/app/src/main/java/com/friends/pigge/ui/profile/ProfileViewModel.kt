package com.friends.pigge.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import com.friends.pigge.data.db.AppDatabase
import com.friends.pigge.data.entity.PurchasedItem
import com.friends.pigge.ui.menu.store.StoreCatalog
import com.friends.pigge.ui.menu.store.StoreItem
import com.friends.pigge.ui.menu.store.StoreItemCategory

/** 프로필 아바타에 실제로 적용할 장착 아이템들. */
data class EquippedLook(
    val skin: StoreItem?,
    val badge: StoreItem?,
    val frame: StoreItem?
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val purchaseDao = AppDatabase.getInstance(application).purchasedItemDao()

    private val _userEmail = MutableLiveData<String>()

    private val purchasedItems: LiveData<List<PurchasedItem>> = _userEmail.switchMap { email ->
        purchaseDao.getAllForUser(email)
    }

    val equippedLook: LiveData<EquippedLook> = purchasedItems.switchMap { list ->
        val equippedKeys = list.filter { it.equipped }.map { it.itemKey }
        val equippedItems = equippedKeys.map { StoreCatalog.byKey(it) }
        val result = EquippedLook(
            skin = equippedItems.find { it.category == StoreItemCategory.SKIN },
            badge = equippedItems.find { it.category == StoreItemCategory.BADGE },
            frame = equippedItems.find { it.category == StoreItemCategory.FRAME }
        )
        MutableLiveData(result)
    }

    fun setCurrentUser(email: String) {
        if (_userEmail.value == email) return
        _userEmail.value = email
    }
}
