package com.example.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkedElementDao {
    @Query("SELECT * FROM bookmarked_elements ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkedElement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkedElement)

    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkedElement)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_elements WHERE atomicNumber = :atomicNumber)")
    fun isElementBookmarked(atomicNumber: Int): Flow<Boolean>

    @Query("DELETE FROM bookmarked_elements WHERE atomicNumber = :atomicNumber")
    suspend fun deleteBookmarkByAtomicNumber(atomicNumber: Int)
}

@Dao
interface SavedWorksheetDao {
    @Query("SELECT * FROM saved_worksheets ORDER BY dateMillis DESC")
    fun getAllSavedWorksheets(): Flow<List<SavedWorksheet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorksheet(worksheet: SavedWorksheet): Long

    @Update
    suspend fun updateWorksheet(worksheet: SavedWorksheet)

    @Delete
    suspend fun deleteWorksheet(worksheet: SavedWorksheet)

    @Query("SELECT * FROM saved_worksheets WHERE id = :id LIMIT 1")
    suspend fun getWorksheetById(id: Int): SavedWorksheet?

    @Query("DELETE FROM saved_worksheets")
    suspend fun clearHistory()
}

@Dao
interface GameScoreDao {
    @Query("SELECT * FROM game_scores ORDER BY timestamp DESC")
    fun getAllGameScores(): Flow<List<GameScore>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: GameScore)

    @Query("DELETE FROM game_scores")
    suspend fun clearAllScores()
}

