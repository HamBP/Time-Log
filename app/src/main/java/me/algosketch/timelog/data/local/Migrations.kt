package me.algosketch.timelog.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import me.algosketch.timelog.data.local.entity.LogCategoryEntity

/** 기본 카테고리 이름. 기본 로그 타입과 마찬가지로 로케일과 무관하게 한국어로 저장한다. */
internal const val DEFAULT_CATEGORY_NAME = "기본"

/**
 * v4 → v5: 카테고리 테이블을 추가하고 기존 로그 타입을 모두 "기본" 카테고리로 편입시킨다.
 * 기존 기록을 보존하기 위해 파괴적 마이그레이션 대신 이 마이그레이션을 쓴다.
 */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `log_categories` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)"
        )
        insertDefaultCategory(db)
        db.execSQL(
            "ALTER TABLE `log_types` ADD COLUMN `categoryId` INTEGER NOT NULL " +
                "DEFAULT ${LogCategoryEntity.DEFAULT_ID}"
        )
    }
}

/** v5 → v6: 카테고리 순서 컬럼을 추가한다. 기존 카테고리는 만든 순서(id)를 그대로 순서로 쓴다. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `log_categories` ADD COLUMN `sortOrder` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE `log_categories` SET `sortOrder` = `id`")
    }
}

internal fun insertDefaultCategory(db: SupportSQLiteDatabase) {
    db.execSQL(
        "INSERT INTO log_categories (id, name) VALUES (?, ?)",
        arrayOf<Any>(LogCategoryEntity.DEFAULT_ID, DEFAULT_CATEGORY_NAME)
    )
}
