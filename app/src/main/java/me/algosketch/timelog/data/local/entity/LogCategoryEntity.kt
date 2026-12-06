package me.algosketch.timelog.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** 여러 로그 타입을 묶는 상위 분류. 모든 로그 타입은 카테고리 하나에 속한다. */
@Entity(
    tableName = "log_categories"
)
data class LogCategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String,
    // 관리 화면에서 드래그로 바꾸는 표시 순서. v5 → v6 마이그레이션의 DEFAULT와 스키마 검증을 맞춘다.
    @ColumnInfo(defaultValue = "0")
    val sortOrder: Int = 0,
) {
    companion object {
        /** v4 → v5 마이그레이션에서 기존 타입을 편입시킨 "기본" 카테고리. 비어 있으면 삭제될 수 있다. */
        const val DEFAULT_ID = 1
    }
}
