package com.cacaofarm.assistant.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.cacaofarm.assistant.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmDao {
    @Query("SELECT * FROM farms WHERE isArchived = 0 ORDER BY isDemo ASC, name ASC")
    fun observeActiveFarms(): Flow<List<FarmEntity>>

    @Query("SELECT * FROM farms ORDER BY isArchived ASC, name ASC")
    fun observeAllFarms(): Flow<List<FarmEntity>>

    @Query("SELECT * FROM farms WHERE id = :id")
    suspend fun getFarmById(id: String): FarmEntity?

    @Query("SELECT * FROM farms")
    suspend fun getAllSnapshot(): List<FarmEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(farm: FarmEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(farms: List<FarmEntity>)

    @Query("UPDATE farms SET isArchived = :archived, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setArchived(id: String, archived: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM farms WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM farms WHERE isDemo = 1")
    suspend fun deleteDemoFarms()

    @Query("DELETE FROM farms")
    suspend fun deleteAll()
}

@Dao
interface FarmZoneDao {
    @Query("SELECT * FROM farm_zones WHERE isArchived = 0 ORDER BY name ASC")
    fun observeAllActiveZones(): Flow<List<FarmZoneEntity>>

    @Query("SELECT * FROM farm_zones WHERE farmId = :farmId AND isArchived = 0 ORDER BY name ASC")
    fun observeZonesByFarm(farmId: String): Flow<List<FarmZoneEntity>>

    @Query("SELECT * FROM farm_zones")
    suspend fun getAllSnapshot(): List<FarmZoneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(zone: FarmZoneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(zones: List<FarmZoneEntity>)

    @Query("UPDATE farm_zones SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: String)

    @Query("DELETE FROM farm_zones WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM farm_zones WHERE isDemo = 1")
    suspend fun deleteDemo()

    @Query("DELETE FROM farm_zones")
    suspend fun deleteAll()
}

@Dao
interface VarietyDao {
    @Query("SELECT * FROM cacao_varieties ORDER BY isCustom ASC, code ASC")
    fun observeAll(): Flow<List<CacaoVarietyEntity>>

    @Query("SELECT COUNT(*) FROM cacao_varieties")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(varieties: List<CacaoVarietyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(variety: CacaoVarietyEntity)

    @Delete
    suspend fun delete(variety: CacaoVarietyEntity)
}

@Dao
interface TreeRecordDao {
    @Query("SELECT * FROM tree_records ORDER BY tagCode ASC")
    fun observeAll(): Flow<List<TreeRecordEntity>>

    @Query("SELECT * FROM tree_records WHERE farmId = :farmId ORDER BY tagCode ASC")
    fun observeByFarm(farmId: String): Flow<List<TreeRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: TreeRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<TreeRecordEntity>)

    @Query("DELETE FROM tree_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM tree_records WHERE isDemo = 1")
    suspend fun deleteDemo()

    @Query("DELETE FROM tree_records")
    suspend fun deleteAll()
}

@Dao
interface HarvestDao {
    @Query("SELECT * FROM harvests ORDER BY harvestDateMillis DESC")
    fun observeAll(): Flow<List<HarvestEntity>>

    @Query("SELECT * FROM harvests WHERE farmId = :farmId ORDER BY harvestDateMillis DESC")
    fun observeByFarm(farmId: String): Flow<List<HarvestEntity>>

    @Query("SELECT * FROM harvests WHERE id = :id")
    suspend fun getById(id: String): HarvestEntity?

    @Query("SELECT * FROM harvests")
    suspend fun getAllSnapshot(): List<HarvestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(harvest: HarvestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(harvests: List<HarvestEntity>)

    @Query("UPDATE harvests SET allocatedWeightKg = :newAllocated, updatedAt = :ts WHERE id = :id")
    suspend fun updateAllocated(id: String, newAllocated: Double, ts: Long = System.currentTimeMillis())

    @Query("DELETE FROM harvests WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM harvests WHERE isDemo = 1")
    suspend fun deleteDemo()

    @Query("DELETE FROM harvests")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllocation(allocation: HarvestAllocationEntity)

    @Query("SELECT * FROM harvest_allocations ORDER BY allocatedAt DESC")
    fun observeAllocations(): Flow<List<HarvestAllocationEntity>>
}

@Dao
interface PestDao {
    @Query("SELECT * FROM pest_types ORDER BY commonName ASC")
    fun observeReferences(): Flow<List<PestReferenceEntity>>

    @Query("SELECT COUNT(*) FROM pest_types")
    suspend fun referenceCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReferences(items: List<PestReferenceEntity>)

    @Query("SELECT * FROM pest_records ORDER BY observationDateMillis DESC")
    fun observeRecords(): Flow<List<PestRecordEntity>>

    @Query("SELECT * FROM pest_records")
    suspend fun getRecordsSnapshot(): List<PestRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: PestRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecords(records: List<PestRecordEntity>)

    @Query("DELETE FROM pest_records WHERE id = :id")
    suspend fun deleteRecord(id: String)

    @Query("DELETE FROM pest_records WHERE isDemo = 1")
    suspend fun deleteDemoRecords()

    @Query("DELETE FROM pest_records")
    suspend fun deleteAllRecords()
}

@Dao
interface FertilizerDao {
    @Query("SELECT * FROM fertilizer_products ORDER BY name ASC")
    fun observeProducts(): Flow<List<FertilizerProductEntity>>

    @Query("SELECT * FROM fertilizer_products WHERE id = :id")
    suspend fun getProductById(id: String): FertilizerProductEntity?

    @Query("SELECT * FROM fertilizer_products")
    suspend fun getProductsSnapshot(): List<FertilizerProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: FertilizerProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<FertilizerProductEntity>)

    @Query("UPDATE fertilizer_products SET remainingKg = :remaining WHERE id = :id")
    suspend fun updateRemaining(id: String, remaining: Double)

    @Query("DELETE FROM fertilizer_products WHERE id = :id")
    suspend fun deleteProduct(id: String)

    @Query("DELETE FROM fertilizer_products WHERE isDemo = 1")
    suspend fun deleteDemoProducts()

    @Query("DELETE FROM fertilizer_products")
    suspend fun deleteAllProducts()

    @Query("SELECT * FROM fertilizer_logs ORDER BY applicationDateMillis DESC")
    fun observeLogs(): Flow<List<FertilizerLogEntity>>

    @Query("SELECT * FROM fertilizer_logs WHERE id = :id")
    suspend fun getLogById(id: String): FertilizerLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: FertilizerLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLogs(logs: List<FertilizerLogEntity>)

    @Query("DELETE FROM fertilizer_logs WHERE id = :id")
    suspend fun deleteLog(id: String)

    @Query("DELETE FROM fertilizer_logs WHERE isDemo = 1")
    suspend fun deleteDemoLogs()

    @Query("DELETE FROM fertilizer_logs")
    suspend fun deleteAllLogs()

    @Query("SELECT * FROM soil_analysis ORDER BY samplingDateMillis DESC")
    fun observeSoilAnalyses(): Flow<List<SoilAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSoilAnalysis(item: SoilAnalysisEntity)

    @Query("DELETE FROM soil_analysis WHERE id = :id")
    suspend fun deleteSoilAnalysis(id: String)

    @Query("DELETE FROM soil_analysis WHERE isDemo = 1")
    suspend fun deleteDemoSoil()

    @Query("DELETE FROM soil_analysis")
    suspend fun deleteAllSoil()

    @Query("SELECT * FROM compost_records ORDER BY startDateMillis DESC")
    fun observeCompost(): Flow<List<CompostRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompost(item: CompostRecordEntity)

    @Query("DELETE FROM compost_records WHERE id = :id")
    suspend fun deleteCompost(id: String)

    @Query("DELETE FROM compost_records WHERE isDemo = 1")
    suspend fun deleteDemoCompost()

    @Query("DELETE FROM compost_records")
    suspend fun deleteAllCompost()
}

@Dao
interface PostHarvestDao {
    @Query("SELECT * FROM fermentation_batches ORDER BY startDateMillis DESC")
    fun observeFermentations(): Flow<List<FermentationBatchEntity>>

    @Query("SELECT * FROM fermentation_batches WHERE id = :id")
    suspend fun getFermentationById(id: String): FermentationBatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFermentation(batch: FermentationBatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFermentations(batches: List<FermentationBatchEntity>)

    @Query("DELETE FROM fermentation_batches WHERE id = :id")
    suspend fun deleteFermentation(id: String)

    @Query("DELETE FROM fermentation_batches WHERE isDemo = 1")
    suspend fun deleteDemoFermentations()

    @Query("DELETE FROM fermentation_batches")
    suspend fun deleteAllFermentations()

    @Query("SELECT * FROM fermentation_observations WHERE batchId = :batchId ORDER BY observedAtMillis DESC")
    fun observeFermentationLogs(batchId: String): Flow<List<FermentationObservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFermentationLog(log: FermentationObservationEntity)

    @Query("SELECT * FROM drying_batches ORDER BY startDateMillis DESC")
    fun observeDryings(): Flow<List<DryingBatchEntity>>

    @Query("SELECT * FROM drying_batches WHERE id = :id")
    suspend fun getDryingById(id: String): DryingBatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDrying(batch: DryingBatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDryings(batches: List<DryingBatchEntity>)

    @Query("DELETE FROM drying_batches WHERE id = :id")
    suspend fun deleteDrying(id: String)

    @Query("DELETE FROM drying_batches WHERE isDemo = 1")
    suspend fun deleteDemoDryings()

    @Query("DELETE FROM drying_batches")
    suspend fun deleteAllDryings()

    @Query("SELECT * FROM drying_observations WHERE batchId = :batchId ORDER BY observedAtMillis DESC")
    fun observeDryingLogs(batchId: String): Flow<List<DryingObservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDryingLog(log: DryingObservationEntity)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items ORDER BY category ASC, name ASC")
    fun observeItems(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun getItemById(id: String): InventoryItemEntity?

    @Query("SELECT * FROM inventory_items")
    suspend fun getItemsSnapshot(): List<InventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: InventoryItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<InventoryItemEntity>)

    @Query("UPDATE inventory_items SET quantity = :quantity, updatedAt = :ts WHERE id = :id")
    suspend fun updateQuantity(id: String, quantity: Double, ts: Long = System.currentTimeMillis())

    @Query("DELETE FROM inventory_items WHERE id = :id")
    suspend fun deleteItem(id: String)

    @Query("DELETE FROM inventory_items WHERE isDemo = 1")
    suspend fun deleteDemoItems()

    @Query("DELETE FROM inventory_items")
    suspend fun deleteAllItems()

    @Query("SELECT * FROM inventory_movements ORDER BY movementDateMillis DESC LIMIT 200")
    fun observeMovements(): Flow<List<InventoryMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: InventoryMovementEntity)

    @Query("DELETE FROM inventory_movements")
    suspend fun deleteAllMovements()
}

@Dao
interface SalesAndFinanceDao {
    @Query("SELECT * FROM buyers ORDER BY name ASC")
    fun observeBuyers(): Flow<List<BuyerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBuyer(buyer: BuyerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBuyers(buyers: List<BuyerEntity>)

    @Query("DELETE FROM buyers WHERE id = :id")
    suspend fun deleteBuyer(id: String)

    @Query("DELETE FROM buyers WHERE isDemo = 1")
    suspend fun deleteDemoBuyers()

    @Query("DELETE FROM buyers")
    suspend fun deleteAllBuyers()

    @Query("SELECT * FROM sales ORDER BY saleDateMillis DESC")
    fun observeSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE id = :id")
    suspend fun getSaleById(id: String): SaleEntity?

    @Query("SELECT * FROM sales")
    suspend fun getSalesSnapshot(): List<SaleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSale(sale: SaleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSales(sales: List<SaleEntity>)

    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun deleteSale(id: String)

    @Query("DELETE FROM sales WHERE isDemo = 1")
    suspend fun deleteDemoSales()

    @Query("DELETE FROM sales")
    suspend fun deleteAllSales()

    @Query("SELECT * FROM payments WHERE saleId = :saleId ORDER BY paymentDateMillis DESC")
    fun observePaymentsForSale(saleId: String): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)

    @Query("DELETE FROM payments")
    suspend fun deleteAllPayments()

    @Query("SELECT * FROM transactions ORDER BY transactionDateMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions")
    suspend fun getTransactionsSnapshot(): List<TransactionEntity>

    @Query("SELECT COUNT(*) FROM transactions WHERE referenceType = :refType AND referenceId = :refId")
    suspend fun countByReference(refType: String, refId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransactions(transactions: List<TransactionEntity>)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: String)

    @Query("DELETE FROM transactions WHERE isDemo = 1")
    suspend fun deleteDemoTransactions()

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()
}

@Dao
interface WorkerDao {
    @Query("SELECT * FROM workers ORDER BY isActive DESC, fullName ASC")
    fun observeWorkers(): Flow<List<WorkerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorker(worker: WorkerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkers(workers: List<WorkerEntity>)

    @Query("DELETE FROM workers WHERE id = :id")
    suspend fun deleteWorker(id: String)

    @Query("DELETE FROM workers WHERE isDemo = 1")
    suspend fun deleteDemoWorkers()

    @Query("DELETE FROM workers")
    suspend fun deleteAllWorkers()

    @Query("SELECT * FROM attendance ORDER BY workDateMillis DESC LIMIT 200")
    fun observeAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(item: AttendanceEntity)

    @Query("DELETE FROM attendance WHERE id = :id")
    suspend fun deleteAttendance(id: String)

    @Query("DELETE FROM attendance WHERE isDemo = 1")
    suspend fun deleteDemoAttendance()

    @Query("DELETE FROM attendance")
    suspend fun deleteAllAttendance()

    @Query("SELECT * FROM payroll ORDER BY paidDateMillis DESC")
    fun observePayroll(): Flow<List<PayrollEntity>>

    @Query("SELECT COUNT(*) FROM payroll WHERE periodKey = :periodKey")
    suspend fun countPayrollByKey(periodKey: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayroll(payroll: PayrollEntity)

    @Query("DELETE FROM payroll WHERE isDemo = 1")
    suspend fun deleteDemoPayroll()

    @Query("DELETE FROM payroll")
    suspend fun deleteAllPayroll()

    @Query("SELECT * FROM worker_advances ORDER BY advanceDateMillis DESC")
    fun observeAdvances(): Flow<List<WorkerAdvanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdvance(advance: WorkerAdvanceEntity)

    @Query("UPDATE worker_advances SET isDeducted = 1 WHERE workerId = :workerId AND isDeducted = 0")
    suspend fun markAdvancesDeducted(workerId: String)

    @Query("DELETE FROM worker_advances WHERE isDemo = 1")
    suspend fun deleteDemoAdvances()

    @Query("DELETE FROM worker_advances")
    suspend fun deleteAllAdvances()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM farm_tasks ORDER BY isCompleted ASC, dueDateMillis ASC")
    fun observeTasks(): Flow<List<FarmTaskEntity>>

    @Query("SELECT * FROM farm_tasks")
    suspend fun getTasksSnapshot(): List<FarmTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: FarmTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tasks: List<FarmTaskEntity>)

    @Query("UPDATE farm_tasks SET isCompleted = :completed, completedAtMillis = :ts WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean, ts: Long?)

    @Query("DELETE FROM farm_tasks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM farm_tasks WHERE isDemo = 1")
    suspend fun deleteDemo()

    @Query("DELETE FROM farm_tasks")
    suspend fun deleteAll()
}

@Dao
interface KnowledgeAndUtilityDao {
    @Query("SELECT * FROM knowledge_articles ORDER BY category ASC, title ASC")
    fun observeArticles(): Flow<List<KnowledgeArticleEntity>>

    @Query("SELECT COUNT(*) FROM knowledge_articles")
    suspend fun articleCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArticles(articles: List<KnowledgeArticleEntity>)

    @Query("UPDATE knowledge_articles SET lastViewedAtMillis = :ts WHERE id = :id")
    suspend fun markViewed(id: String, ts: Long = System.currentTimeMillis())

    @Query("SELECT * FROM bookmarks")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE articleId = :articleId")
    suspend fun removeBookmark(articleId: String)

    @Query("SELECT * FROM calculator_history ORDER BY savedAtMillis DESC LIMIT 100")
    fun observeCalculatorHistory(): Flow<List<CalculatorHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculatorHistory(item: CalculatorHistoryEntity)

    @Query("DELETE FROM calculator_history WHERE id = :id")
    suspend fun deleteCalculatorHistory(id: String)

    @Query("DELETE FROM calculator_history")
    suspend fun clearCalculatorHistory()

    @Query("SELECT * FROM backup_history ORDER BY createdAtMillis DESC")
    fun observeBackupHistory(): Flow<List<BackupHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackupHistory(item: BackupHistoryEntity)
}
