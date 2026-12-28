package com.cacaofarm.assistant.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "farms",
    indices = [Index("name"), Index("isArchived"), Index("isDemo")]
)
data class FarmEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ownerName: String,
    val address: String = "",
    val municipality: String = "",
    val province: String = "",
    val country: String = "Philippines",
    val totalAreaHa: Double = 0.0,
    val cultivatedAreaHa: Double = 0.0,
    val establishedDateMillis: Long = System.currentTimeMillis(),
    val description: String = "",
    val photoPath: String? = null,
    val irrigationAvailable: Boolean = false,
    val soilType: String = "Clay Loam",
    val elevationMeters: Double = 0.0,
    val intercroppingInfo: String = "",
    val isArchived: Boolean = false,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "farm_zones",
    foreignKeys = [
        ForeignKey(
            entity = FarmEntity::class,
            parentColumns = ["id"],
            childColumns = ["farmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("farmId"), Index("isArchived")]
)
data class FarmZoneEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val name: String,
    val areaHa: Double = 0.0,
    val plantingDistance: String = "3m x 3m",
    val plantingDateMillis: Long = System.currentTimeMillis(),
    val varieties: String = "UF18",
    val totalTrees: Int = 0,
    val bearingTrees: Int = 0,
    val nonBearingTrees: Int = 0,
    val deadTrees: Int = 0,
    val rehabilitatedTrees: Int = 0,
    val shadeTrees: Int = 0,
    val coconutTrees: Int = 0,
    val notes: String = "",
    val isArchived: Boolean = false,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cacao_varieties",
    indices = [Index("code", unique = true)]
)
data class CacaoVarietyEntity(
    @PrimaryKey val id: String,
    val code: String,
    val name: String,
    val origin: String = "",
    val avgPodWeightG: Double = 450.0,
    val avgDryYieldKgPerTreeYear: Double = 1.2,
    val notes: String = "",
    val isCustom: Boolean = false
)

@Entity(
    tableName = "tree_records",
    foreignKeys = [
        ForeignKey(
            entity = FarmEntity::class,
            parentColumns = ["id"],
            childColumns = ["farmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("farmId"), Index("zoneId"), Index("varietyCode")]
)
data class TreeRecordEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val zoneId: String,
    val tagCode: String,
    val isGroupRecord: Boolean = true,
    val treeCount: Int = 1,
    val varietyCode: String,
    val plantingDateMillis: Long = System.currentTimeMillis(),
    val propagationMethod: String = "Grafted",
    val condition: String = "Healthy", // Healthy, Stressed, Diseased, Rehabilitating, Dead
    val bearingStatus: String = "Bearing", // Bearing, Non-bearing, Dead
    val rehabilitationDateMillis: Long? = null,
    val mortalityCount: Int = 0,
    val estimatedYieldKgPerTree: Double = 1.2,
    val photoPath: String? = null,
    val notes: String = "",
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
