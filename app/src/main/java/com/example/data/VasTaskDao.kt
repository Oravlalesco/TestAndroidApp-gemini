package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VasTaskDao {
    @Query("SELECT * FROM vas_tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<VasTask>>

    @Query("SELECT * FROM vas_tasks WHERE operatorEmail = :email ORDER BY createdAt DESC")
    fun getTasksByOperator(email: String): Flow<List<VasTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: VasTask)

    @Update
    suspend fun updateTask(task: VasTask)

    @Query("UPDATE vas_tasks SET status = :newStatus WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Int, newStatus: String)

    @Delete
    suspend fun deleteTask(task: VasTask)

    @Query("DELETE FROM vas_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Int)
}
