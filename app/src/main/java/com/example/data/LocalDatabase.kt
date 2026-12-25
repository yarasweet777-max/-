package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val bio: String,
    val notificationsEnabled: Boolean,
    val darkModeEnabled: Boolean,
    val languageCode: String,
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val taskType: String,
    val notes: String,
    val dueDateMillis: Long,
    val dueTimeText: String,
    val reminderEnabled: Boolean,
    val priority: String,
    val status: String,
    val createdAtMillis: Long,
)

@Entity(tableName = "schedule_entries")
data class ScheduleEntryEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val dayOfWeek: Int,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int,
    val roomOrNote: String,
    val colorIndex: Int,
)

@Dao
interface StudyPlannerDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM study_tasks ORDER BY CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END, dueDateMillis ASC, createdAtMillis DESC")
    fun observeTasks(): Flow<List<StudyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<StudyTaskEntity>)

    @Update
    suspend fun updateTask(task: StudyTaskEntity)

    @Query("UPDATE study_tasks SET status = :status WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: String, status: String)

    @Query("SELECT * FROM study_tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): StudyTaskEntity?

    @Query("DELETE FROM study_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)

    @Query("SELECT * FROM schedule_entries ORDER BY dayOfWeek ASC, startTimeMinutes ASC")
    fun observeSchedule(): Flow<List<ScheduleEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleEntry(entry: ScheduleEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleEntries(entries: List<ScheduleEntryEntity>)

    @Update
    suspend fun updateScheduleEntry(entry: ScheduleEntryEntity)

    @Query("DELETE FROM schedule_entries WHERE id = :entryId")
    suspend fun deleteScheduleEntryById(entryId: String)
}

@Database(
    entities = [UserProfileEntity::class, StudyTaskEntity::class, ScheduleEntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class StudyPlannerDatabase : RoomDatabase() {
    abstract fun dao(): StudyPlannerDao

    companion object {
        @Volatile
        private var INSTANCE: StudyPlannerDatabase? = null

        fun getInstance(context: Context): StudyPlannerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyPlannerDatabase::class.java,
                    "study_planner.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
