package dungeonpulse.ca.repository

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import dungeonpulse.ca.repository.entity.AchievementEntity
import dungeonpulse.ca.repository.entity.DailyAttemptEntity
import dungeonpulse.ca.repository.entity.LevelProgressEntity
import dungeonpulse.ca.repository.entity.ProfileEntity
import dungeonpulse.ca.repository.entity.RunRecordEntity
import dungeonpulse.ca.repository.entity.UnlockedSkinEntity
import dungeonpulse.ca.repository.entity.UpgradeEntity

@Database(
    entities = [
        ProfileEntity::class,
        LevelProgressEntity::class,
        UpgradeEntity::class,
        UnlockedSkinEntity::class,
        RunRecordEntity::class,
        AchievementEntity::class,
        DailyAttemptEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class DungeonDatabase : RoomDatabase() {
    abstract fun dungeonDao(): DungeonDao

    companion object {
        @Volatile
        private var instance: DungeonDatabase? = null

        fun getInstance(context: Context): DungeonDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DungeonDatabase::class.java,
                    "dungeon_pulse.db",
                ).build().also { instance = it }
            }

        /** Creates an isolated in-memory database for unit and instrumented tests. */
        fun createInMemory(context: Context): DungeonDatabase =
            Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                DungeonDatabase::class.java,
            ).allowMainThreadQueries().build()
    }
}
