package com.example.ampix.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "spike_events")
data class SpikeEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val peakMagnitude: Float,
    val level: String,
    val durationMs: Long
)

@Dao
interface SpikeEventDao {
    @Query("SELECT * FROM spike_events ORDER BY timestamp DESC")
    fun getAllSpikes(): Flow<List<SpikeEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpike(spike: SpikeEvent)

    @Query("DELETE FROM spike_events")
    suspend fun deleteAll()
    
    @Delete
    suspend fun deleteSpike(spike: SpikeEvent)
}

@Database(entities = [SpikeEvent::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun spikeEventDao(): SpikeEventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ampix_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
