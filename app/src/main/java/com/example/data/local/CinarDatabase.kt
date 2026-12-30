package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "library_items")
data class LibraryItemEntity(
    @PrimaryKey val mediaId: String,
    val title: String,
    val originalTitle: String,
    val mediaType: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Double,
    val year: Int,
    val country: String,
    val genresCsv: String,
    val listStatus: String,
    val customListId: String?,
    val personalRating: Double?,
    val journalNote: String,
    val moodTag: String,
    val addedAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "custom_lists")
data class CustomListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val createdAt: Long
)

@Entity(tableName = "watch_progress")
data class WatchProgressEntity(
    @PrimaryKey val mediaId: String,
    val title: String,
    val posterUrl: String?,
    val mediaType: String,
    val positionMs: Long,
    val durationMs: Long,
    val season: Int,
    val episode: Int,
    val sourceName: String,
    val sourceUrl: String,
    val playbackSpeed: Float,
    val audioDelayMs: Long,
    val updatedAt: Long
)

@Entity(tableName = "episode_progress", primaryKeys = ["mediaId", "season", "episode"])
data class EpisodeProgressEntity(
    val mediaId: String,
    val season: Int,
    val episode: Int,
    val watched: Boolean,
    val rating: Double?,
    val note: String,
    val updatedAt: Long
)

@Entity(tableName = "scene_bookmarks")
data class SceneBookmarkEntity(
    @PrimaryKey val id: String,
    val mediaId: String,
    val mediaTitle: String,
    val timestampMs: Long,
    val label: String,
    val note: String,
    val createdAt: Long
)

@Entity(tableName = "addons")
data class AddonEntity(
    @PrimaryKey val id: String,
    val manifestUrl: String,
    val name: String,
    val version: String,
    val description: String,
    val typesCsv: String,
    val resourcesCsv: String,
    val priority: Int,
    val enabled: Boolean,
    val lastStatus: String,
    val latencyMs: Int,
    val errorLog: String,
    val developerInfo: String,
    val permissionsCsv: String,
    val versionHistoryCsv: String,
    val installedAt: Long,
    val logoUrl: String? = null,
    val idPrefixesCsv: String = "",
    val catalogsJson: String = "[]"
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val mediaId: String,
    val title: String,
    val episodeLabel: String,
    val releaseDate: String,
    val enabled: Boolean,
    val createdAt: Long
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val timestamp: Long
)

@Entity(tableName = "subtitle_sync_profiles")
data class SubtitleSyncEntity(
    @PrimaryKey val fingerprint: String,
    val mediaId: String,
    val label: String,
    val language: String,
    val offsetMs: Long,
    val updatedAt: Long
)

@Entity(tableName = "source_history")
data class SourceHistoryEntity(
    @PrimaryKey val id: String,
    val mediaId: String,
    val mediaTitle: String,
    val sourceName: String,
    val addonName: String,
    val quality: String,
    val latencyMs: Int,
    val success: Boolean,
    val timestamp: Long
)

@Entity(tableName = "mood_history")
data class MoodHistoryEntity(
    @PrimaryKey val id: String,
    val moodId: String,
    val label: String,
    val timestamp: Long
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val username: String,
    val bio: String = "",
    val avatarResName: String = "avatar_nuvio_royal",
    val avatarFilePath: String? = null,
    val avatarRemoteUrl: String? = null,
    val pinCode: String = "",
    val isKidsMode: Boolean = false,
    val favoriteGenresCsv: String = "",
    val monthlyGoal: Int = 12,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface CinarDao {
    // Profiles (Nuvio-style local accounts)
    @Query("SELECT * FROM user_profiles ORDER BY createdAt ASC")
    fun observeProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles ORDER BY createdAt ASC")
    suspend fun getAllProfilesSync(): List<UserProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles WHERE id = :id")
    suspend fun deleteProfile(id: String)
    // Library
    @Query("SELECT * FROM library_items ORDER BY updatedAt DESC")
    fun observeLibrary(): Flow<List<LibraryItemEntity>>

    @Query("SELECT * FROM library_items WHERE mediaId = :mediaId LIMIT 1")
    fun observeLibraryItem(mediaId: String): Flow<LibraryItemEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLibraryItem(item: LibraryItemEntity)

    @Query("DELETE FROM library_items WHERE mediaId = :mediaId")
    suspend fun deleteLibraryItem(mediaId: String)

    @Query("SELECT * FROM library_items")
    suspend fun getAllLibrarySync(): List<LibraryItemEntity>

    // Custom Lists
    @Query("SELECT * FROM custom_lists ORDER BY createdAt DESC")
    fun observeCustomLists(): Flow<List<CustomListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomList(list: CustomListEntity)

    @Query("DELETE FROM custom_lists WHERE id = :id")
    suspend fun deleteCustomList(id: String)

    // Watch Progress
    @Query("SELECT * FROM watch_progress ORDER BY updatedAt DESC")
    fun observeWatchProgress(): Flow<List<WatchProgressEntity>>

    @Query("SELECT * FROM watch_progress WHERE mediaId = :mediaId LIMIT 1")
    suspend fun getProgress(mediaId: String): WatchProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: WatchProgressEntity)

    @Query("DELETE FROM watch_progress WHERE mediaId = :mediaId")
    suspend fun deleteProgress(mediaId: String)

    // Episodes
    @Query("SELECT * FROM episode_progress WHERE mediaId = :mediaId")
    fun observeEpisodes(mediaId: String): Flow<List<EpisodeProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEpisodeProgress(ep: EpisodeProgressEntity)

    // Bookmarks / Moments
    @Query("SELECT * FROM scene_bookmarks WHERE mediaId = :mediaId ORDER BY timestampMs ASC")
    fun observeBookmarksForMedia(mediaId: String): Flow<List<SceneBookmarkEntity>>

    @Query("SELECT * FROM scene_bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<SceneBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: SceneBookmarkEntity)

    @Query("DELETE FROM scene_bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    // Addons
    @Query("SELECT * FROM addons ORDER BY priority ASC, installedAt ASC")
    fun observeAddons(): Flow<List<AddonEntity>>

    @Query("SELECT * FROM addons WHERE enabled = 1 ORDER BY priority ASC")
    suspend fun getEnabledAddons(): List<AddonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAddon(addon: AddonEntity)

    @Delete
    suspend fun deleteAddon(addon: AddonEntity)

    @Query("DELETE FROM addons WHERE id = :id")
    suspend fun deleteAddonById(id: String)

    // Reminders
    @Query("SELECT * FROM reminders ORDER BY releaseDate ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: String)

    // Search history
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 20")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearchQuery(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearchQuery(query: String)

    // Subtitle sync profiles
    @Query("SELECT * FROM subtitle_sync_profiles WHERE fingerprint = :fingerprint LIMIT 1")
    suspend fun getSubtitleSyncProfile(fingerprint: String): SubtitleSyncEntity?

    @Query("SELECT * FROM subtitle_sync_profiles ORDER BY updatedAt DESC")
    fun observeSubtitleSyncProfiles(): Flow<List<SubtitleSyncEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubtitleSyncProfile(entity: SubtitleSyncEntity)

    // Source history
    @Query("SELECT * FROM source_history ORDER BY timestamp DESC LIMIT 40")
    fun observeSourceHistory(): Flow<List<SourceHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSourceHistory(entity: SourceHistoryEntity)

    // Mood history
    @Query("SELECT * FROM mood_history ORDER BY timestamp DESC LIMIT 30")
    fun observeMoodHistory(): Flow<List<MoodHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMoodHistory(entity: MoodHistoryEntity)

    @Query("DELETE FROM watch_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM source_history")
    suspend fun clearSourceHistory()
}

@Database(
    entities = [
        LibraryItemEntity::class,
        CustomListEntity::class,
        WatchProgressEntity::class,
        EpisodeProgressEntity::class,
        SceneBookmarkEntity::class,
        AddonEntity::class,
        ReminderEntity::class,
        SearchHistoryEntity::class,
        SubtitleSyncEntity::class,
        SourceHistoryEntity::class,
        MoodHistoryEntity::class,
        UserProfileEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class CinarDatabase : RoomDatabase() {
    abstract fun dao(): CinarDao

    companion object {
        @Volatile
        private var INSTANCE: CinarDatabase? = null

        fun getInstance(context: Context): CinarDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CinarDatabase::class.java,
                    "cinar_local.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
