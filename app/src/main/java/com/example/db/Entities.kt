package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarked_elements")
data class BookmarkedElement(
    @PrimaryKey val atomicNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_worksheets")
data class SavedWorksheet(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val dateMillis: Long = System.currentTimeMillis(),
    val difficulty: String, // Easy, Medium, Hard
    val category: String,  // Synthesis, Decomposition, Single Replacement, Double Replacement, Combustion, Mixed
    val questionsJson: String, // delimiter or simple JSON string of questions
    val scoreObtained: Int,
    val totalQuestions: Int,
    val isCompleted: Boolean = false
)

@Entity(tableName = "game_scores")
data class GameScore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameType: String, // "ELEMENTS", "EQUATIONS", "REACTIONS"
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long = System.currentTimeMillis()
)

