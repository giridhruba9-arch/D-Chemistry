package com.example.db

import kotlinx.coroutines.flow.Flow

class ChemistryRepository(
    private val bookmarkDao: BookmarkedElementDao,
    private val worksheetDao: SavedWorksheetDao,
    private val gameScoreDao: GameScoreDao
) {
    val allBookmarks: Flow<List<BookmarkedElement>> = bookmarkDao.getAllBookmarks()
    val allWorksheets: Flow<List<SavedWorksheet>> = worksheetDao.getAllSavedWorksheets()
    val allGameScores: Flow<List<GameScore>> = gameScoreDao.getAllGameScores()

    suspend fun saveGameScore(score: GameScore) {
        gameScoreDao.insertScore(score)
    }

    suspend fun clearGameScores() {
        gameScoreDao.clearAllScores()
    }

    suspend fun toggleBookmark(atomicNumber: Int, shouldBookmark: Boolean) {
        if (shouldBookmark) {
            bookmarkDao.insertBookmark(BookmarkedElement(atomicNumber = atomicNumber))
        } else {
            bookmarkDao.deleteBookmarkByAtomicNumber(atomicNumber)
        }
    }

    fun isBookmarked(atomicNumber: Int): Flow<Boolean> {
        return bookmarkDao.isElementBookmarked(atomicNumber)
    }

    suspend fun saveWorksheet(worksheet: SavedWorksheet): Long {
        return worksheetDao.insertWorksheet(worksheet)
    }

    suspend fun updateWorksheet(worksheet: SavedWorksheet) {
        worksheetDao.updateWorksheet(worksheet)
    }

    suspend fun deleteWorksheet(worksheet: SavedWorksheet) {
        worksheetDao.deleteWorksheet(worksheet)
    }

    suspend fun getWorksheetById(id: Int): SavedWorksheet? {
        return worksheetDao.getWorksheetById(id)
    }

    suspend fun clearWorksheetHistory() {
        worksheetDao.clearHistory()
    }
}
