package me.algosketch.timelog.data.local.entity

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
) {
    companion object {
        /** 기존 타입을 편입시키고 새 타입의 기본값으로 쓰는 "기본" 카테고리. 삭제 기능이 없으므로 항상 존재한다. */
        const val DEFAULT_ID = 1
    }
}
