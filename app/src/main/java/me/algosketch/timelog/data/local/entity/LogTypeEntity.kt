package me.algosketch.timelog.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "log_types"
)
data class LogTypeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String, // "일하는 중"
    val colorHex: String, // "#123456"
    val icon: String, // "coffee"
    val sortOrder: Int,
    val isDefault: Boolean = false,
    val isActive: Boolean = true,
    val includeEfficiency: Boolean = true,
    // 마이그레이션(v4 → v5)으로 추가한 컬럼의 DEFAULT와 스키마 검증을 맞추기 위해 defaultValue를 명시한다.
    @ColumnInfo(defaultValue = "1") // = LogCategoryEntity.DEFAULT_ID
    val categoryId: Int = LogCategoryEntity.DEFAULT_ID,
)
