package com.wayne.database.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** 軌跡紀錄 */
@Entity(tableName = "locus_table")
data class LocusEntity(
    @PrimaryKey
    @ColumnInfo(name = "locus_id")
    val locusId: String, // 軌跡ID
    @ColumnInfo(name = "license_plate")
    val licensePlate: String, // 車牌
    @ColumnInfo(name = "start_time")
    val startTime: Long, // 起始時間
    @ColumnInfo(name = "end_time")
    val endTime: Long? = null, // 結束時間
    @ColumnInfo(name = "count")
    val count: Int = 0  // 座標總數
)