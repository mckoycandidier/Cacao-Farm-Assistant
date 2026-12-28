package com.cacaofarm.assistant.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.cacaofarm.assistant.data.local.dao.*
import com.cacaofarm.assistant.data.local.entity.*

@Database(
    entities = [
        FarmEntity::class,
        FarmZoneEntity::class,
        CacaoVarietyEntity::class,
        TreeRecordEntity::class,
        HarvestEntity::class,
        HarvestAllocationEntity::class,
        PestReferenceEntity::class,
        PestRecordEntity::class,
        FertilizerProductEntity::class,
        FertilizerLogEntity::class,
        SoilAnalysisEntity::class,
        CompostRecordEntity::class,
        FermentationBatchEntity::class,
        FermentationObservationEntity::class,
        DryingBatchEntity::class,
        DryingObservationEntity::class,
        InventoryItemEntity::class,
        InventoryMovementEntity::class,
        BuyerEntity::class,
        SaleEntity::class,
        PaymentEntity::class,
        TransactionEntity::class,
        WorkerEntity::class,
        AttendanceEntity::class,
        PayrollEntity::class,
        WorkerAdvanceEntity::class,
        FarmTaskEntity::class,
        KnowledgeArticleEntity::class,
        BookmarkEntity::class,
        CalculatorHistoryEntity::class,
        BackupHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CacaoFarmDatabase : RoomDatabase() {
    abstract fun farmDao(): FarmDao
    abstract fun farmZoneDao(): FarmZoneDao
    abstract fun varietyDao(): VarietyDao
    abstract fun treeRecordDao(): TreeRecordDao
    abstract fun harvestDao(): HarvestDao
    abstract fun pestDao(): PestDao
    abstract fun fertilizerDao(): FertilizerDao
    abstract fun postHarvestDao(): PostHarvestDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun salesAndFinanceDao(): SalesAndFinanceDao
    abstract fun workerDao(): WorkerDao
    abstract fun taskDao(): TaskDao
    abstract fun knowledgeAndUtilityDao(): KnowledgeAndUtilityDao

    companion object {
        const val DB_NAME = "cacao_farm_assistant.db"

        fun create(context: Context): CacaoFarmDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                CacaoFarmDatabase::class.java,
                DB_NAME
            ).build()
        }
    }
}
