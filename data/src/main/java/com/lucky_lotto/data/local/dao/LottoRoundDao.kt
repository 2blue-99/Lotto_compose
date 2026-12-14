package com.lucky_lotto.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lucky_lotto.data.local.entity.LottoRoundEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LottoRoundDao {
    @Query("SELECT * FROM lotto_round ORDER BY drawNumber ASC")
    fun observeAll(): Flow<List<LottoRoundEntity>>

    @Query("SELECT * FROM lotto_round ORDER BY drawNumber ASC")
    suspend fun all(): List<LottoRoundEntity>

    @Query("SELECT * FROM lotto_round WHERE drawDate >= :date")
    suspend fun since(date: String): List<LottoRoundEntity>

    @Query("SELECT drawNumber FROM lotto_round")
    suspend fun numbers(): List<Int>

    @Query("SELECT * FROM lotto_round WHERE drawNumber = :no LIMIT 1")
    suspend fun byNumber(no: Int): LottoRoundEntity?

    /** 회차 번호가 같으면 새 값으로 바꾼다(고유 키) */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(list: List<LottoRoundEntity>)
}
