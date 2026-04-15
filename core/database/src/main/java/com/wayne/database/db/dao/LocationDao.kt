package com.wayne.database.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wayne.database.db.entity.LocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationList(entityList: List<LocationEntity>)

    @Query("SELECT * FROM location_table WHERE locus_id = :locusId ORDER BY timestamp ASC")
    suspend fun getByLocusId(locusId: String): List<LocationEntity>

    @Query("SELECT * FROM location_table WHERE locus_id = :locusId ORDER BY timestamp ASC")
    fun observeByLocusId(locusId: String): Flow<List<LocationEntity>>

    @Query("SELECT COUNT(*) FROM location_table WHERE locus_id = :locusId")
    suspend fun countByLocusId(locusId: String): Int
}