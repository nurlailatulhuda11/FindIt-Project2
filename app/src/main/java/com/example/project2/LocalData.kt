package com.example.project2

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val name: String,
    val detail: String,
    val contactName: String,
    val contactPhone: String,
    val description: String,
    val imagePath: String?,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: Long
)

@Entity(tableName = "claims")
data class ClaimEntity(@PrimaryKey val listingId: String, val claimed: Boolean)

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun reports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: ReportEntity)

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM claims")
    suspend fun claims(): List<ClaimEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveClaims(claims: List<ClaimEntity>)
}

@Database(entities = [ReportEntity::class, ClaimEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "findit.db")
                .build().also { instance = it }
        }
    }
}
