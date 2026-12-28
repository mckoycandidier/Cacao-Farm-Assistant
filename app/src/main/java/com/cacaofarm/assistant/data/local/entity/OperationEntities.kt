package com.cacaofarm.assistant.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "harvests",
    foreignKeys = [
        ForeignKey(
            entity = FarmEntity::class,
            parentColumns = ["id"],
            childColumns = ["farmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("farmId"), Index("zoneId"), Index("harvestDateMillis"), Index("varietyCode")]
)
data class HarvestEntity(
    @PrimaryKey val id: String,
    val harvestCode: String,
    val farmId: String,
    val zoneId: String,
    val varietyCode: String,
    val harvestDateMillis: Long,
    val harvestedTrees: Int = 0,
    val totalPods: Int = 0,
    val healthyPods: Int = 0,
    val damagedPods: Int = 0,
    val rejectedPods: Int = 0,
    val wetBeanWeightKg: Double = 0.0,
    val allocatedWeightKg: Double = 0.0, // Tracks allocated wet beans to prevent double allocation
    val laborCostMinor: Long = 0L,
    val transportCostMinor: Long = 0L,
    val workersAssigned: String = "",
    val photoPath: String? = null,
    val notes: String = "",
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "harvest_allocations",
    foreignKeys = [
        ForeignKey(
            entity = HarvestEntity::class,
            parentColumns = ["id"],
            childColumns = ["harvestId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("harvestId"), Index("targetId")]
)
data class HarvestAllocationEntity(
    @PrimaryKey val id: String,
    val harvestId: String,
    val allocationType: String, // "FERMENTATION" or "DIRECT_SALE"
    val targetId: String,
    val weightKg: Double,
    val allocatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "pest_types",
    indices = [Index("commonName")]
)
data class PestReferenceEntity(
    @PrimaryKey val id: String,
    val commonName: String,
    val scientificName: String,
    val category: String, // Insect, Disease, Vertebrate, Other
    val description: String,
    val symptoms: String,
    val visibleDamage: String,
    val prevention: String,
    val culturalManagement: String,
    val ipmGuidance: String,
    val referenceSources: String,
    val reviewDate: String,
    val editorialNote: String = "Educational summary. Verify any chemical label against official local agricultural guidance before use."
)

@Entity(
    tableName = "pest_records",
    foreignKeys = [
        ForeignKey(
            entity = FarmEntity::class,
            parentColumns = ["id"],
            childColumns = ["farmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("farmId"), Index("zoneId"), Index("observationDateMillis")]
)
data class PestRecordEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val zoneId: String,
    val pestName: String,
    val observationDateMillis: Long,
    val inspectedTrees: Int = 0,
    val affectedTrees: Int = 0,
    val inspectedPods: Int = 0,
    val damagedPods: Int = 0,
    val severity: String = "Low", // Low, Moderate, High, Critical
    val actionTaken: String = "",
    val verifiedLabelNote: String = "",
    val followUpDateMillis: Long? = null,
    val treatmentCostMinor: Long = 0L,
    val status: String = "Open", // Open, Monitoring, Resolved
    val photoPath: String? = null,
    val notes: String = "",
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "fertilizer_products",
    indices = [Index("name")]
)
data class FertilizerProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String = "Granular", // Granular, Foliar, Organic, Soil Amendment
    val classification: String = "Inorganic", // Organic, Inorganic
    val npkComposition: String = "",
    val supplier: String = "",
    val purchaseDateMillis: Long = System.currentTimeMillis(),
    val purchasedKg: Double = 0.0,
    val remainingKg: Double = 0.0,
    val pricePerKgMinor: Long = 0L,
    val totalCostMinor: Long = 0L,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "fertilizer_logs",
    foreignKeys = [
        ForeignKey(
            entity = FarmEntity::class,
            parentColumns = ["id"],
            childColumns = ["farmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("farmId"), Index("fertilizerId"), Index("applicationDateMillis")]
)
data class FertilizerLogEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val zoneId: String,
    val fertilizerId: String,
    val fertilizerName: String,
    val applicationDateMillis: Long,
    val treeCount: Int = 0,
    val gramsPerTree: Double = 0.0,
    val totalKgApplied: Double = 0.0,
    val applicationCostMinor: Long = 0L,
    val workerAssigned: String = "",
    val nextApplicationDateMillis: Long? = null,
    val notes: String = "",
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "soil_analysis",
    foreignKeys = [
        ForeignKey(
            entity = FarmEntity::class,
            parentColumns = ["id"],
            childColumns = ["farmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("farmId"), Index("samplingDateMillis")]
)
data class SoilAnalysisEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val zoneId: String,
    val samplingDateMillis: Long,
    val ph: Double = 6.0,
    val nitrogen: String = "Medium",
    val phosphorus: String = "Medium",
    val potassium: String = "Medium",
    val organicMatterPercent: Double = 0.0,
    val labName: String = "",
    val recommendations: String = "",
    val attachmentPath: String? = null,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "compost_records",
    indices = [Index("startDateMillis")]
)
data class CompostRecordEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchName: String,
    val ingredients: String,
    val startDateMillis: Long,
    val completionDateMillis: Long? = null,
    val estimatedYieldKg: Double = 0.0,
    val status: String = "Decomposing", // Decomposing, Ready, Used
    val notes: String = "",
    val isDemo: Boolean = false
)
