package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface LauncherDao {
    @Query("SELECT * FROM tiles ORDER BY sortOrder ASC, createdAt ASC, id ASC")
    fun observeAllTiles(): Flow<List<TileEntity>>

    @Query("SELECT * FROM tiles ORDER BY sortOrder ASC, createdAt ASC, id ASC")
    suspend fun getAllTilesOnce(): List<TileEntity>

    @Query("SELECT * FROM tiles WHERE id = :id LIMIT 1")
    suspend fun getTileById(id: Long): TileEntity?

    @Query("SELECT COUNT(*) FROM tiles WHERE mediaPath = :path")
    suspend fun countReferencesToMedia(path: String): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM tiles")
    suspend fun getMaxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTile(tile: TileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTiles(tiles: List<TileEntity>)

    @Update
    suspend fun updateTile(tile: TileEntity)

    @Query("UPDATE tiles SET freeX = :x, freeY = :y WHERE id = :id")
    suspend fun updateTilePosition(id: Long, x: Float, y: Float)

    @Query("UPDATE tiles SET freeX = NULL, freeY = NULL")
    suspend fun resetAllFreePositions()

    @Query("UPDATE tiles SET videoWaitEnabled = :enabled, videoWaitSeconds = :seconds WHERE id = :id")
    suspend fun updateTileVideoWait(id: Long, enabled: Boolean, seconds: Int)

    @Query("UPDATE tiles SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateTileSortOrder(id: Long, sortOrder: Int)

    @Query("UPDATE tiles SET showInSearch = :showInSearch WHERE id = :id")
    suspend fun updateTileShowInSearch(id: Long, showInSearch: Boolean)

    @Query("SELECT COUNT(*) FROM tiles WHERE iconPath = :path")
    suspend fun countReferencesToIcon(path: String): Int

    @Query("SELECT COUNT(*) FROM tiles WHERE focusBgMediaPath = :path")
    suspend fun countReferencesToFocusBg(path: String): Int

    @Query("SELECT COUNT(*) FROM tiles WHERE focusAudioPath = :path")
    suspend fun countReferencesToFocusAudio(path: String): Int

    @Query("DELETE FROM tiles WHERE id = :id")
    suspend fun deleteTileById(id: Long)

    @Query("DELETE FROM tiles")
    suspend fun deleteAllTiles()

    // Home widgets
    @Query("SELECT * FROM home_widgets ORDER BY createdAt ASC, id ASC")
    fun observeWidgets(): Flow<List<HomeWidgetEntity>>

    @Query("SELECT * FROM home_widgets ORDER BY createdAt ASC, id ASC")
    suspend fun getWidgetsOnce(): List<HomeWidgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidget(widget: HomeWidgetEntity): Long

    @Query("UPDATE home_widgets SET freeX = :x, freeY = :y WHERE id = :id")
    suspend fun updateWidgetPosition(id: Long, x: Float, y: Float)

    @Query("UPDATE home_widgets SET widthDp = :widthDp, heightDp = :heightDp WHERE id = :id")
    suspend fun updateWidgetSize(id: Long, widthDp: Int, heightDp: Int)

    @Query("DELETE FROM home_widgets WHERE id = :id")
    suspend fun deleteWidgetById(id: Long)

    // Dock items
    @Query("SELECT * FROM dock_items ORDER BY sortOrder ASC, createdAt ASC, id ASC")
    fun observeDockItems(): Flow<List<DockItemEntity>>

    @Query("SELECT * FROM dock_items ORDER BY sortOrder ASC, createdAt ASC, id ASC")
    suspend fun getDockItemsOnce(): List<DockItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDockItem(item: DockItemEntity): Long

    @Query("DELETE FROM dock_items WHERE id = :id")
    suspend fun deleteDockItemById(id: Long)

    // Folder items
    @Query("SELECT * FROM folder_items ORDER BY folderTileId ASC, sortOrder ASC, createdAt ASC, id ASC")
    fun observeAllFolderItems(): Flow<List<FolderItemEntity>>

    @Query("SELECT * FROM folder_items WHERE folderTileId = :folderId ORDER BY sortOrder ASC, createdAt ASC, id ASC")
    suspend fun getFolderItemsOnce(folderId: Long): List<FolderItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolderItem(item: FolderItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolderItems(items: List<FolderItemEntity>)

    @Query("DELETE FROM folder_items WHERE folderTileId = :folderId AND target = :target")
    suspend fun deleteFolderItemByTarget(folderId: Long, target: String)

    @Query("DELETE FROM folder_items WHERE id = :id")
    suspend fun deleteFolderItemById(id: Long)

    @Query("DELETE FROM folder_items WHERE folderTileId = :folderId")
    suspend fun deleteFolderItemsByFolderId(folderId: Long)

    @Query("DELETE FROM folder_items")
    suspend fun deleteAllFolderItems()
}

@Database(
    entities = [TileEntity::class, HomeWidgetEntity::class, DockItemEntity::class, FolderItemEntity::class],
    version = 10,
    exportSchema = false,
)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun launcherDao(): LauncherDao

    companion object {
        @Volatile
        private var INSTANCE: LauncherDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tiles ADD COLUMN freeX REAL")
                db.execSQL("ALTER TABLE tiles ADD COLUMN freeY REAL")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tiles ADD COLUMN videoWaitEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE tiles ADD COLUMN videoWaitSeconds INTEGER NOT NULL DEFAULT 3")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tiles ADD COLUMN tileType TEXT NOT NULL DEFAULT 'APP'")
                db.execSQL("ALTER TABLE tiles ADD COLUMN launchIntentUri TEXT")
                db.execSQL("ALTER TABLE tiles ADD COLUMN shortcutId TEXT")
                db.execSQL("ALTER TABLE tiles ADD COLUMN romUri TEXT")
                db.execSQL("ALTER TABLE tiles ADD COLUMN emulatorPackage TEXT")
                db.execSQL("ALTER TABLE tiles ADD COLUMN iconPath TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS home_widgets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        appWidgetId INTEGER NOT NULL,
                        providerPackage TEXT NOT NULL,
                        providerClass TEXT NOT NULL,
                        label TEXT NOT NULL,
                        widthDp INTEGER NOT NULL DEFAULT 260,
                        heightDp INTEGER NOT NULL DEFAULT 130,
                        freeX REAL NOT NULL DEFAULT 0.04,
                        freeY REAL NOT NULL DEFAULT 0.05,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tiles ADD COLUMN iconPackPackage TEXT")
                db.execSQL("ALTER TABLE tiles ADD COLUMN iconPackDrawable TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS dock_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        itemType TEXT NOT NULL DEFAULT 'APP',
                        label TEXT NOT NULL,
                        target TEXT NOT NULL,
                        sortOrder INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tiles ADD COLUMN folderIcon TEXT")
                db.execSQL("ALTER TABLE tiles ADD COLUMN folderColorArgb INTEGER")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS folder_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        folderTileId INTEGER NOT NULL,
                        itemType TEXT NOT NULL DEFAULT 'APP',
                        label TEXT NOT NULL,
                        target TEXT NOT NULL,
                        sortOrder INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tiles ADD COLUMN focusBgMode TEXT")
                db.execSQL("ALTER TABLE tiles ADD COLUMN focusBgColorArgb INTEGER")
                db.execSQL("ALTER TABLE tiles ADD COLUMN focusBgMediaPath TEXT")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE folder_items ADD COLUMN launchIntentUri TEXT")
                db.execSQL("ALTER TABLE folder_items ADD COLUMN shortcutId TEXT")
                db.execSQL("ALTER TABLE folder_items ADD COLUMN romUri TEXT")
                db.execSQL("ALTER TABLE folder_items ADD COLUMN emulatorPackage TEXT")
                db.execSQL("ALTER TABLE folder_items ADD COLUMN iconPath TEXT")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tiles ADD COLUMN focusBgAudioEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE tiles ADD COLUMN focusBgAudioVolume REAL NOT NULL DEFAULT 0.8")
                db.execSQL("ALTER TABLE tiles ADD COLUMN focusAudioPath TEXT")
                db.execSQL("ALTER TABLE tiles ADD COLUMN focusAudioVolume REAL NOT NULL DEFAULT 0.8")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tiles ADD COLUMN showInSearch INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): LauncherDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LauncherDatabase::class.java,
                    "arcade_desk.db",
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
