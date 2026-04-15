package com.wayne.database.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class LocusTransactionDao {
    @Query("DELETE FROM location_table WHERE locus_id = :locusId")
    protected abstract suspend fun deleteLocationsByLocusIdInternal(locusId: String)

    @Query("DELETE FROM locus_table WHERE locus_id = :locusId")
    protected abstract suspend fun deleteLocusByIdInternal(locusId: String)

    @Transaction
    open suspend fun deleteLocusCascade(locusId: String) {
        deleteLocationsByLocusIdInternal(locusId)
        deleteLocusByIdInternal(locusId)
    }
}