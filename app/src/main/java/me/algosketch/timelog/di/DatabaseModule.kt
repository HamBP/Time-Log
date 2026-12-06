package me.algosketch.timelog.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import me.algosketch.timelog.data.local.AppDatabase
import me.algosketch.timelog.data.local.MIGRATION_4_5
import me.algosketch.timelog.data.local.dao.LogCategoryDao
import me.algosketch.timelog.data.local.dao.LogSessionDao
import me.algosketch.timelog.data.local.dao.LogTypeDao
import me.algosketch.timelog.data.local.insertDefaultCategory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "timelog.db")
            // v4 → v5(카테고리 추가)는 기존 기록을 보존하는 마이그레이션을 쓴다.
            .addMigrations(MIGRATION_4_5)
            // TODO: 앱 기획 안정화 작업이 끝나면 아래와 같은 파괴적인 코드를 수정할 것 (v4 미만에서 올라올 때만 적용)
            .fallbackToDestructiveMigration()
            .addCallback(object : androidx.room.RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    // 타입이 기본 카테고리를 가리키므로 카테고리를 먼저 만든다.
                    if (isTableEmpty(db, "log_categories")) insertDefaultCategory(db)
                    if (isTableEmpty(db, "log_types")) seedDefaultTypes(db)
                }
            })
            .build()

    private fun isTableEmpty(db: SupportSQLiteDatabase, table: String): Boolean =
        db.query("SELECT COUNT(*) FROM $table").use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0) == 0
        }

    private fun seedDefaultTypes(db: SupportSQLiteDatabase) {
        db.execSQL("INSERT INTO log_types (name, colorHex, icon, sortOrder, isDefault, isActive, includeEfficiency) VALUES ('일하는 중', '#4ADE80', 'play_arrow', 0, 1, 1, 1)")
        db.execSQL("INSERT INTO log_types (name, colorHex, icon, sortOrder, isDefault, isActive, includeEfficiency) VALUES ('쉬는 중', '#FB923C', 'free_breakfast', 1, 1, 1, 0)")
    }

    @Provides
    fun provideLogTypeDao(db: AppDatabase): LogTypeDao = db.logTypeDao()

    @Provides
    fun provideLogSessionDao(db: AppDatabase): LogSessionDao = db.logSessionDao()

    @Provides
    fun provideLogCategoryDao(db: AppDatabase): LogCategoryDao = db.logCategoryDao()
}
