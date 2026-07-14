package com.app.chatapp.core.database.dao

import androidx.room.*
import com.app.chatapp.core.database.entities.QueryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QueryDao {
    @Query("SELECT * FROM queries ORDER BY timestamp DESC")
    fun getQueries(): Flow<List<QueryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueries(queries: List<QueryEntity>)

    @Query("DELETE FROM queries WHERE id = :queryId")
    suspend fun deleteQuery(queryId: String)

    @Query("DELETE FROM queries")
    suspend fun deleteAllQueries()
}
