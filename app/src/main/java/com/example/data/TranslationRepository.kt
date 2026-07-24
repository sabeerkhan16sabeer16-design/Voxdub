package com.example.data

import kotlinx.coroutines.flow.Flow

class TranslationRepository(private val dao: TranslationProjectDao) {
    val allProjects: Flow<List<TranslationProject>> = dao.getAllProjects()

    suspend fun saveProject(project: TranslationProject): Long {
        return dao.insertProject(project)
    }

    suspend fun deleteProject(id: Int) {
        dao.deleteProjectById(id)
    }

    suspend fun clearHistory() {
        dao.deleteAll()
    }
}
