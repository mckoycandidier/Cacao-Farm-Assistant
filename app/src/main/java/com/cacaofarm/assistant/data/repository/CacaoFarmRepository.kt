package com.cacaofarm.assistant.data.repository

import androidx.room.withTransaction
import com.cacaofarm.assistant.data.local.database.CacaoFarmDatabase
import com.cacaofarm.assistant.data.local.entity.*
import com.cacaofarm.assistant.data.local.seed.StaticSeedData
import com.cacaofarm.assistant.util.newUuid
import com.cacaofarm.assistant.util.nowMillis
import kotlinx.coroutines.flow.Flow

class CacaoFarmRepository(private val db: CacaoFarmDatabase) {

    // Reactive streams
    val farms: Flow<List<FarmEntity>> = db.farmDao().observeActiveFarms()
    val allFarms: Flow<List<FarmEntity>> = db.farmDao().observeAllFarms()
    val zones: Flow<List<FarmZoneEntity>> = db.farmZoneDao().observeAllActiveZones()
    val varieties: Flow<List<CacaoVarietyEntity>> = db.varietyDao().observeAll()
    val treeRecords: Flow<List<TreeRecordEntity>> = db.treeRecordDao().observeAll()
    val harvests: Flow<List<HarvestEntity>> = db.harvestDao().observeAll()
    val harvestAllocations: Flow<List<HarvestAllocationEntity>> = db.harvestDao().observeAllocations()
    val pestReferences: Flow<List<PestReferenceEntity>> = db.pestDao().observeReferences()
    val pestRecords: Flow<List<PestRecordEntity>> = db.pestDao().observeRecords()
    val fertilizerProducts: Flow<List<FertilizerProductEntity>> = db.fertilizerDao().observeProducts()
    val fertilizerLogs: Flow<List<FertilizerLogEntity>> = db.fertilizerDao().observeLogs()
    val soilAnalyses: Flow<List<SoilAnalysisEntity>> = db.fertilizerDao().observeSoilAnalyses()
    val compostRecords: Flow<List<CompostRecordEntity>> = db.fertilizerDao().observeCompost()
    val fermentations: Flow<List<FermentationBatchEntity>> = db.postHarvestDao().observeFermentations()
    val dryings: Flow<List<DryingBatchEntity>> = db.postHarvestDao().observeDryings()
    val inventoryItems: Flow<List<InventoryItemEntity>> = db.inventoryDao().observeItems()
    val inventoryMovements: Flow<List<InventoryMovementEntity>> = db.inventoryDao().observeMovements()
    val buyers: Flow<List<BuyerEntity>> = db.salesAndFinanceDao().observeBuyers()
    val sales: Flow<List<SaleEntity>> = db.salesAndFinanceDao().observeSales()
    val transactions: Flow<List<TransactionEntity>> = db.salesAndFinanceDao().observeTransactions()
    val workers: Flow<List<WorkerEntity>> = db.workerDao().observeWorkers()
    val attendance: Flow<List<AttendanceEntity>> = db.workerDao().observeAttendance()
    val payroll: Flow<List<PayrollEntity>> = db.workerDao().observePayroll()
    val advances: Flow<List<WorkerAdvanceEntity>> = db.workerDao().observeAdvances()
    val tasks: Flow<List<FarmTaskEntity>> = db.taskDao().observeTasks()
    val knowledgeArticles: Flow<List<KnowledgeArticleEntity>> = db.knowledgeAndUtilityDao().observeArticles()
    val bookmarks: Flow<List<BookmarkEntity>> = db.knowledgeAndUtilityDao().observeBookmarks()
    val calculatorHistory: Flow<List<CalculatorHistoryEntity>> = db.knowledgeAndUtilityDao().observeCalculatorHistory()
    val backupHistory: Flow<List<BackupHistoryEntity>> = db.knowledgeAndUtilityDao().observeBackupHistory()

    fun observeFermentationLogs(batchId: String) = db.postHarvestDao().observeFermentationLogs(batchId)
    fun observeDryingLogs(batchId: String) = db.postHarvestDao().observeDryingLogs(batchId)
    fun observePaymentsForSale(saleId: String) = db.salesAndFinanceDao().observePaymentsForSale(saleId)

    suspend fun ensureStaticReferenceSeeded() {
        if (db.varietyDao().count() == 0) {
            db.varietyDao().insertAll(StaticSeedData.defaultVarieties())
        }
        if (db.pestDao().referenceCount() == 0) {
            db.pestDao().insertReferences(StaticSeedData.defaultPestReferences())
        }
        if (db.knowledgeAndUtilityDao().articleCount() == 0) {
            db.knowledgeAndUtilityDao().insertArticles(StaticSeedData.defaultKnowledgeArticles())
        }
    }

    // Farms & Zones & Trees
    suspend fun saveFarm(farm: FarmEntity) = db.farmDao().upsert(farm.copy(updatedAt = nowMillis()))
    suspend fun archiveFarm(id: String) = db.farmDao().setArchived(id, true)
    suspend fun deleteFarm(id: String) = db.farmDao().deleteById(id)

    suspend fun saveZone(zone: FarmZoneEntity) = db.farmZoneDao().upsert(zone.copy(updatedAt = nowMillis()))
    suspend fun deleteZone(id: String) = db.farmZoneDao().deleteById(id)

    suspend fun saveVariety(variety: CacaoVarietyEntity) = db.varietyDao().upsert(variety)
    suspend fun saveTreeRecord(record: TreeRecordEntity) = db.treeRecordDao().upsert(record.copy(updatedAt = nowMillis()))
    suspend fun deleteTreeRecord(id: String) = db.treeRecordDao().deleteById(id)

    // Harvests with safe allocation preventing duplicate allocation
    suspend fun saveHarvest(harvest: HarvestEntity) = db.harvestDao().upsert(harvest.copy(updatedAt = nowMillis()))
    suspend fun deleteHarvest(id: String) = db.harvestDao().deleteById(id)

    suspend fun allocateHarvestToFermentation(
        harvestId: String,
        weightKg: Double,
        batchCode: String,
        method: String,
        containerName: String
    ): Result<String> = runCatching {
        db.withTransaction {
            val harvest = db.harvestDao().getById(harvestId) ?: error("Harvest record not found")
            val available = harvest.wetBeanWeightKg - harvest.allocatedWeightKg
            require(weightKg > 0.0) { "Allocation weight must be greater than zero" }
            require(weightKg <= available + 0.0001) { "Only %.1f kg unallocated wet beans remaining".format(available) }

            val batchId = newUuid()
            db.harvestDao().updateAllocated(harvestId, harvest.allocatedWeightKg + weightKg)
            db.harvestDao().insertAllocation(
                HarvestAllocationEntity(newUuid(), harvestId, "FERMENTATION", batchId, weightKg)
            )
            db.postHarvestDao().upsertFermentation(
                FermentationBatchEntity(
                    id = batchId,
                    farmId = harvest.farmId,
                    batchCode = batchCode,
                    sourceHarvestIds = harvest.harvestCode,
                    startWetWeightKg = weightKg,
                    startDateMillis = nowMillis(),
                    method = method,
                    containerName = containerName,
                    status = "Fermenting"
                )
            )
            batchId
        }
    }

    // Pests
    suspend fun savePestRecord(record: PestRecordEntity) = db.pestDao().upsertRecord(record)
    suspend fun deletePestRecord(id: String) = db.pestDao().deleteRecord(id)

    // Fertilizers with atomic remaining stock adjustment
    suspend fun saveFertilizerProduct(product: FertilizerProductEntity) = db.fertilizerDao().upsertProduct(product)
    suspend fun deleteFertilizerProduct(id: String) = db.fertilizerDao().deleteProduct(id)

    suspend fun saveFertilizerApplication(log: FertilizerLogEntity): Result<Unit> = runCatching {
        db.withTransaction {
            val existing = db.fertilizerDao().getLogById(log.id)
            val product = db.fertilizerDao().getProductById(log.fertilizerId)
                ?: error("Selected fertilizer product not found")
            val restored = product.remainingKg + (existing?.totalKgApplied ?: 0.0)
            require(log.totalKgApplied <= restored + 0.0001) {
                "Insufficient stock: only %.1f kg remaining".format(restored)
            }
            db.fertilizerDao().updateRemaining(product.id, (restored - log.totalKgApplied).coerceAtLeast(0.0))
            db.fertilizerDao().upsertLog(log)
        }
    }

    suspend fun deleteFertilizerApplication(logId: String) = db.withTransaction {
        val existing = db.fertilizerDao().getLogById(logId) ?: return@withTransaction
        val product = db.fertilizerDao().getProductById(existing.fertilizerId)
        if (product != null) {
            db.fertilizerDao().updateRemaining(product.id, product.remainingKg + existing.totalKgApplied)
        }
        db.fertilizerDao().deleteLog(logId)
    }

    suspend fun saveSoilAnalysis(item: SoilAnalysisEntity) = db.fertilizerDao().upsertSoilAnalysis(item)
    suspend fun deleteSoilAnalysis(id: String) = db.fertilizerDao().deleteSoilAnalysis(id)
    suspend fun saveCompost(item: CompostRecordEntity) = db.fertilizerDao().upsertCompost(item)
    suspend fun deleteCompost(id: String) = db.fertilizerDao().deleteCompost(id)

    // Postharvest
    suspend fun saveFermentation(batch: FermentationBatchEntity) = db.postHarvestDao().upsertFermentation(batch)
    suspend fun deleteFermentation(id: String) = db.postHarvestDao().deleteFermentation(id)
    suspend fun addFermentationLog(log: FermentationObservationEntity) = db.postHarvestDao().insertFermentationLog(log)

    suspend fun transferFermentationToDrying(
        fermentationId: String,
        dryingBatchCode: String,
        method: String
    ): Result<String> = runCatching {
        db.withTransaction {
            val ferm = db.postHarvestDao().getFermentationById(fermentationId) ?: error("Batch not found")
            require(!ferm.transferredToDrying) { "Batch was already transferred to drying" }
            val startWeight = if (ferm.finalWeightKg > 0.0) ferm.finalWeightKg else ferm.startWetWeightKg
            val dryingId = newUuid()
            db.postHarvestDao().upsertFermentation(
                ferm.copy(status = "Completed", transferredToDrying = true, completionDateMillis = ferm.completionDateMillis ?: nowMillis())
            )
            db.postHarvestDao().upsertDrying(
                DryingBatchEntity(
                    id = dryingId,
                    farmId = ferm.farmId,
                    batchCode = dryingBatchCode,
                    sourceFermentationId = ferm.id,
                    method = method,
                    startDateMillis = nowMillis(),
                    initialWeightKg = startWeight,
                    status = "Drying"
                )
            )
            dryingId
        }
    }

    suspend fun saveDrying(batch: DryingBatchEntity) = db.postHarvestDao().upsertDrying(batch)
    suspend fun deleteDrying(id: String) = db.postHarvestDao().deleteDrying(id)
    suspend fun addDryingLog(log: DryingObservationEntity) = db.postHarvestDao().insertDryingLog(log)

    suspend fun transferDryingToInventory(dryingId: String, costPerKgMinor: Long): Result<Unit> = runCatching {
        db.withTransaction {
            val drying = db.postHarvestDao().getDryingById(dryingId) ?: error("Drying batch not found")
            require(!drying.transferredToInventory) { "Already transferred to inventory" }
            require(drying.finalDryWeightKg > 0.0) { "Enter final dry bean weight before transfer" }
            val itemId = newUuid()
            db.postHarvestDao().upsertDrying(
                drying.copy(status = "Completed", transferredToInventory = true, completionDateMillis = drying.completionDateMillis ?: nowMillis())
            )
            db.inventoryDao().upsertItem(
                InventoryItemEntity(
                    id = itemId,
                    farmId = drying.farmId,
                    name = "Dried Cacao Beans (${drying.batchCode})",
                    category = "Dried cacao beans",
                    batchCode = drying.batchCode,
                    quantity = drying.finalDryWeightKg,
                    unit = "kg",
                    costPerUnitMinor = costPerKgMinor,
                    storageLocation = "Main Bodega",
                    qualityGrade = drying.qualityGrade,
                    lowStockThreshold = 20.0
                )
            )
            db.inventoryDao().insertMovement(
                InventoryMovementEntity(
                    id = newUuid(),
                    itemId = itemId,
                    itemName = "Dried Cacao Beans (${drying.batchCode})",
                    movementType = "TRANSFER",
                    quantityDelta = drying.finalDryWeightKg,
                    balanceAfter = drying.finalDryWeightKg,
                    referenceNote = "From drying batch ${drying.batchCode}"
                )
            )
        }
    }

    // Inventory with atomic movement preventing negative balances
    suspend fun saveInventoryItem(item: InventoryItemEntity, initialNote: String = "Initial stock") = db.withTransaction {
        val existing = db.inventoryDao().getItemById(item.id)
        db.inventoryDao().upsertItem(item.copy(updatedAt = nowMillis()))
        val delta = item.quantity - (existing?.quantity ?: 0.0)
        if (kotlin.math.abs(delta) > 0.0001) {
            db.inventoryDao().insertMovement(
                InventoryMovementEntity(
                    id = newUuid(),
                    itemId = item.id,
                    itemName = item.name,
                    movementType = if (existing == null) "STOCK_IN" else "ADJUSTMENT",
                    quantityDelta = delta,
                    balanceAfter = item.quantity,
                    referenceNote = initialNote
                )
            )
        }
    }

    suspend fun adjustInventory(
        itemId: String,
        movementType: String,
        delta: Double,
        note: String
    ): Result<Unit> = runCatching {
        db.withTransaction {
            val item = db.inventoryDao().getItemById(itemId) ?: error("Item not found")
            val newQty = item.quantity + delta
            require(newQty >= -0.0001) { "Cannot reduce stock below zero (current: %.1f ${item.unit})".format(item.quantity) }
            val safeQty = newQty.coerceAtLeast(0.0)
            db.inventoryDao().updateQuantity(itemId, safeQty)
            db.inventoryDao().insertMovement(
                InventoryMovementEntity(
                    id = newUuid(),
                    itemId = itemId,
                    itemName = item.name,
                    movementType = movementType,
                    quantityDelta = delta,
                    balanceAfter = safeQty,
                    referenceNote = note
                )
            )
        }
    }

    suspend fun deleteInventoryItem(id: String) = db.inventoryDao().deleteItem(id)

    // Buyers & Sales (atomic inventory deduction + single financial transaction)
    suspend fun saveBuyer(buyer: BuyerEntity) = db.salesAndFinanceDao().upsertBuyer(buyer)
    suspend fun deleteBuyer(id: String) = db.salesAndFinanceDao().deleteBuyer(id)

    suspend fun recordSale(sale: SaleEntity): Result<Unit> = runCatching {
        db.withTransaction {
            require(sale.quantity > 0.0) { "Sale quantity must be positive" }
            if (!sale.inventoryItemId.isNullOrBlank()) {
                val item = db.inventoryDao().getItemById(sale.inventoryItemId)
                    ?: error("Linked inventory item not found")
                require(item.quantity >= sale.quantity - 0.0001) {
                    "Insufficient stock: %.1f ${item.unit} available".format(item.quantity)
                }
                val newBalance = (item.quantity - sale.quantity).coerceAtLeast(0.0)
                db.inventoryDao().updateQuantity(item.id, newBalance)
                db.inventoryDao().insertMovement(
                    InventoryMovementEntity(
                        id = newUuid(),
                        itemId = item.id,
                        itemName = item.name,
                        movementType = "SALE",
                        quantityDelta = -sale.quantity,
                        balanceAfter = newBalance,
                        referenceNote = "Sale ${sale.transactionNumber}"
                    )
                )
            }
            db.salesAndFinanceDao().upsertSale(sale)
            if (sale.amountPaidMinor > 0L) {
                db.salesAndFinanceDao().insertPayment(
                    PaymentEntity(newUuid(), sale.id, sale.amountPaidMinor, sale.paymentMethod, sale.saleDateMillis, "Initial payment")
                )
            }
            // Prevent duplicate revenue entry
            if (db.salesAndFinanceDao().countByReference("SALE", sale.id) == 0) {
                val cat = when {
                    sale.productName.contains("tablea", true) -> "Tablea sales"
                    sale.productName.contains("chocolate", true) -> "Chocolate sales"
                    sale.productName.contains("seedling", true) -> "Cacao seedling sales"
                    sale.productName.contains("wet", true) -> "Wet cacao bean sales"
                    else -> "Dry cacao bean sales"
                }
                db.salesAndFinanceDao().upsertTransaction(
                    TransactionEntity(
                        id = newUuid(),
                        farmId = sale.farmId,
                        type = "INCOME",
                        category = cat,
                        amountMinor = sale.totalAmountMinor,
                        description = "${sale.transactionNumber} • ${sale.buyerName}",
                        paymentMethod = sale.paymentMethod,
                        isCashFlow = sale.amountPaidMinor >= sale.totalAmountMinor,
                        referenceType = "SALE",
                        referenceId = sale.id,
                        transactionDateMillis = sale.saleDateMillis
                    )
                )
            }
        }
    }

    suspend fun recordSalePayment(saleId: String, amountMinor: Long, method: String, note: String): Result<Unit> = runCatching {
        db.withTransaction {
            val sale = db.salesAndFinanceDao().getSaleById(saleId) ?: error("Sale not found")
            val balance = sale.totalAmountMinor - sale.amountPaidMinor
            require(amountMinor > 0L) { "Payment must be greater than zero" }
            require(amountMinor <= balance) { "Payment exceeds remaining balance" }
            val newPaid = sale.amountPaidMinor + amountMinor
            val newStatus = if (newPaid >= sale.totalAmountMinor) "Paid" else "Partial"
            db.salesAndFinanceDao().upsertSale(sale.copy(amountPaidMinor = newPaid, paymentStatus = newStatus))
            db.salesAndFinanceDao().insertPayment(
                PaymentEntity(newUuid(), saleId, amountMinor, method, nowMillis(), note)
            )
        }
    }

    // Finance
    suspend fun saveTransaction(tx: TransactionEntity) = db.salesAndFinanceDao().upsertTransaction(tx)
    suspend fun deleteTransaction(id: String) = db.salesAndFinanceDao().deleteTransaction(id)

    // Workers & Payroll (prevents duplicate payroll expense!)
    suspend fun saveWorker(worker: WorkerEntity) = db.workerDao().upsertWorker(worker)
    suspend fun deleteWorker(id: String) = db.workerDao().deleteWorker(id)
    suspend fun saveAttendance(att: AttendanceEntity) = db.workerDao().upsertAttendance(att)
    suspend fun deleteAttendance(id: String) = db.workerDao().deleteAttendance(id)
    suspend fun saveAdvance(adv: WorkerAdvanceEntity) = db.workerDao().upsertAdvance(adv)

    suspend fun processPayroll(payroll: PayrollEntity, markAdvancesPaid: Boolean): Result<Unit> = runCatching {
        db.withTransaction {
            if (db.workerDao().countPayrollByKey(payroll.periodKey) > 0) {
                error("Payroll for this worker and period was already recorded")
            }
            db.workerDao().insertPayroll(payroll)
            if (markAdvancesPaid) {
                db.workerDao().markAdvancesDeducted(payroll.workerId)
            }
            if (db.salesAndFinanceDao().countByReference("PAYROLL", payroll.id) == 0) {
                db.salesAndFinanceDao().upsertTransaction(
                    TransactionEntity(
                        id = newUuid(),
                        farmId = payroll.farmId,
                        type = "EXPENSE",
                        category = "Labor",
                        amountMinor = payroll.netPayMinor.coerceAtLeast(0L),
                        description = "Payroll ${payroll.workerName} (${payroll.periodLabel})",
                        paymentMethod = payroll.paymentMethod,
                        referenceType = "PAYROLL",
                        referenceId = payroll.id,
                        transactionDateMillis = payroll.paidDateMillis
                    )
                )
            }
        }
    }

    // Tasks
    suspend fun saveTask(task: FarmTaskEntity) = db.taskDao().upsert(task)
    suspend fun toggleTask(id: String, completed: Boolean) =
        db.taskDao().setCompleted(id, completed, if (completed) nowMillis() else null)
    suspend fun deleteTask(id: String) = db.taskDao().deleteById(id)

    // Knowledge & Calculators & Backups
    suspend fun markArticleViewed(id: String) = db.knowledgeAndUtilityDao().markViewed(id)
    suspend fun toggleBookmark(articleId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) db.knowledgeAndUtilityDao().removeBookmark(articleId)
        else db.knowledgeAndUtilityDao().addBookmark(BookmarkEntity(articleId))
    }

    suspend fun saveCalculatorHistory(name: String, input: String, result: String) {
        db.knowledgeAndUtilityDao().insertCalculatorHistory(
            CalculatorHistoryEntity(newUuid(), name, input, result)
        )
    }

    suspend fun deleteCalculatorHistory(id: String) = db.knowledgeAndUtilityDao().deleteCalculatorHistory(id)
    suspend fun insertBackupHistory(item: BackupHistoryEntity) = db.knowledgeAndUtilityDao().insertBackupHistory(item)

    // Demo Data management
    suspend fun seedDemoFarm(): String {
        val bundle = StaticSeedData.buildDemoBundle()
        db.withTransaction {
            db.farmDao().upsert(bundle.farm)
            db.farmZoneDao().upsertAll(bundle.zones)
            db.treeRecordDao().upsertAll(bundle.trees)
            db.harvestDao().upsertAll(bundle.harvests)
            db.pestDao().upsertRecords(bundle.pests)
            db.fertilizerDao().upsertProducts(bundle.fertilizers)
            db.fertilizerDao().upsertLogs(bundle.fertilizerLogs)
            db.postHarvestDao().upsertFermentations(bundle.fermentations)
            db.postHarvestDao().upsertDryings(bundle.dryings)
            db.inventoryDao().upsertItems(bundle.inventory)
            db.salesAndFinanceDao().upsertBuyers(bundle.buyers)
            db.salesAndFinanceDao().upsertSales(bundle.sales)
            db.salesAndFinanceDao().upsertTransactions(bundle.transactions)
            db.workerDao().upsertWorkers(bundle.workers)
            bundle.attendance.forEach { db.workerDao().upsertAttendance(it) }
            db.taskDao().upsertAll(bundle.tasks)
        }
        return bundle.farm.id
    }

    suspend fun removeDemoData() = db.withTransaction {
        db.taskDao().deleteDemo()
        db.workerDao().deleteDemoAttendance()
        db.workerDao().deleteDemoAdvances()
        db.workerDao().deleteDemoPayroll()
        db.workerDao().deleteDemoWorkers()
        db.salesAndFinanceDao().deleteDemoTransactions()
        db.salesAndFinanceDao().deleteDemoSales()
        db.salesAndFinanceDao().deleteDemoBuyers()
        db.inventoryDao().deleteDemoItems()
        db.postHarvestDao().deleteDemoDryings()
        db.postHarvestDao().deleteDemoFermentations()
        db.fertilizerDao().deleteDemoLogs()
        db.fertilizerDao().deleteDemoProducts()
        db.fertilizerDao().deleteDemoSoil()
        db.fertilizerDao().deleteDemoCompost()
        db.pestDao().deleteDemoRecords()
        db.harvestDao().deleteDemo()
        db.treeRecordDao().deleteDemo()
        db.farmZoneDao().deleteDemo()
        db.farmDao().deleteDemoFarms()
    }

    suspend fun resetAllUserData() = db.withTransaction {
        db.clearAllTables()
        ensureStaticReferenceSeeded()
    }

    // Raw DB access for BackupManager
    internal fun database(): CacaoFarmDatabase = db
}
