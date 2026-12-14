package com.lucky_lotto.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lucky_lotto.data.local.entity.KeywordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KeywordDao {
    /** 최신순 */
    @Query("SELECT * FROM keyword ORDER BY id DESC")
    fun observeAll(): Flow<List<KeywordEntity>>

    @Query("SELECT COUNT(*) FROM keyword WHERE title = :title")
    suspend fun count(title: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(keyword: KeywordEntity)

    @Query("DELETE FROM keyword WHERE id = :id")
    suspend fun delete(id: Int)
}
