package me.algosketch.timelog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import me.algosketch.timelog.data.local.entity.LogCategoryEntity

@Dao
interface LogCategoryDao {
    /** 카테고리는 만든 순서(id)대로 보여준다. */
    @Query("SELECT * FROM log_categories ORDER BY id ASC")
    fun getAllFlow(): Flow<List<LogCategoryEntity>>

    @Query("SELECT * FROM log_categories WHERE id = :id")
    suspend fun getById(id: Int): LogCategoryEntity?

    @Insert
    suspend fun insert(category: LogCategoryEntity)

    @Update
    suspend fun update(category: LogCategoryEntity)
}
