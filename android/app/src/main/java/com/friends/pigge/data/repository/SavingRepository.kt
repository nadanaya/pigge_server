package com.friends.pigge.data.repository

import com.friends.pigge.data.db.SavingDao
import com.friends.pigge.data.entity.SavingEntity

class SavingRepository(private val dao: SavingDao) {

    suspend fun insert(entity: SavingEntity) = dao.insert(entity)

    suspend fun getTotalDeposit(): Int = dao.totalDeposit()

    suspend fun getTotalWithdraw(): Int = dao.totalWithdraw()

    suspend fun getAll(): List<SavingEntity> = dao.getAll()
}
