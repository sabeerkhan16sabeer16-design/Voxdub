package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TranslationProjectDao {
    @Query("SELECT * FROM translation_projects ORDER BY timestamp DESC")
    fun getAllProjects(): Flow<List<TranslationProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: TranslationProject): Long

    @Query("DELETE FROM translation_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Int)

    @Query("DELETE FROM translation_projects")
    suspend fun deleteAll()
}
