package me.algosketch.timelog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import me.algosketch.timelog.data.local.entity.LogCategoryEntity

@Dao
interface LogCategoryDao {
    /** 사용자가 정한 순서(sortOrder)대로, 같으면 만든 순서(id)대로 보여준다. */
    @Query("SELECT * FROM log_categories ORDER BY sortOrder ASC, id ASC")
    fun getAllFlow(): Flow<List<LogCategoryEntity>>

    @Query("SELECT * FROM log_categories WHERE id = :id")
    suspend fun getById(id: Int): LogCategoryEntity?

    /** 카테고리가 하나도 없으면 -1. 새 카테고리는 이 값 + 1을 순서로 쓴다. */
    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM log_categories")
    suspend fun getMaxSortOrder(): Int

    @Query("SELECT COUNT(*) FROM log_categories")
    suspend fun count(): Int

    @Insert
    suspend fun insert(category: LogCategoryEntity)

    @Update
    suspend fun update(category: LogCategoryEntity)

    /** 여러 행을 한 트랜잭션으로 갱신한다. 순서 변경 저장에 쓴다. */
    @Update
    suspend fun updateAll(categories: List<LogCategoryEntity>)

    @Query("DELETE FROM log_categories WHERE id = :id")
    suspend fun deleteById(id: Int)
}
