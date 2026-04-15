package com.wayne.database.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wayne.database.db.entity.LocusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocusDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocus(entity: LocusEntity)

    @Query("SELECT * FROM locus_table ORDER BY start_time DESC")
    fun observeAllLocus(): Flow<List<LocusEntity>>

    @Query("""
        UPDATE locus_table
        SET end_time = :endTime,
            count = :count
        WHERE locus_id = :locusId
    """)
    suspend fun updateFinish(
        locusId: String,
        endTime: Long,
        count: Int
    ): Int
}