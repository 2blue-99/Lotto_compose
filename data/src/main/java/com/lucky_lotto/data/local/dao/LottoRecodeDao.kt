package com.lucky_lotto.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lucky_lotto.data.local.entity.LottoRecodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LottoRecodeDao {
    /** 최신순(저장 시각 글자가 시간 순서와 같다), 묶음 안은 A~E */
    @Query("SELECT * FROM lotto_recode ORDER BY saveDate DESC, sequence ASC")
    fun observeAll(): Flow<List<LottoRecodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(list: List<LottoRecodeEntity>)

    @Query("DELETE FROM lotto_recode WHERE saveDate = :date")
    suspend fun deleteGroup(date: String)
}
