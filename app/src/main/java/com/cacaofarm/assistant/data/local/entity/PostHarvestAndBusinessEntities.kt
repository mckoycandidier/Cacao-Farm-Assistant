package com.cacaofarm.assistant.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "fermentation_batches",
    indices = [Index("farmId"), Index("batchCode"), Index("status")]
)
data class FermentationBatchEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchCode: String,
    val sourceHarvestIds: String = "",
    val startWetWeightKg: Double = 0.0,
    val startDateMillis: Long,
    val method: String = "Wooden Box", // Wooden Box, Heap, Tray, Basket
    val containerName: String = "Box A",
    val turningSchedule: String = "Every 48 hours",
    val completionDateMillis: Long? = null,
    val finalWeightKg: Double = 0.0,
    val qualityNotes: String = "",
    val laborCostMinor: Long = 0L,
    val processingCostMinor: Long = 0L,
    val status: String = "Fermenting", // Pending, Fermenting, Ready for drying, Completed, Rejected
    val transferredToDrying: Boolean = false,
    val photoPath: String? = null,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "fermentation_observations",
    indices = [Index("batchId"), Index("observedAtMillis")]
)
data class FermentationObservationEntity(
    @PrimaryKey val id: String,
    val batchId: String,
    val observedAtMillis: Long,
    val temperatureC: Double = 0.0,
    val turned: Boolean = false,
    val notes: String = ""
)

@Entity(
    tableName = "drying_batches",
    indices = [Index("farmId"), Index("batchCode"), Index("status")]
)
data class DryingBatchEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchCode: String,
    val sourceFermentationId: String? = null,
    val method: String = "Solar Dryer", // Sun Drying, Solar Dryer, Raised Table, Mechanical
    val startDateMillis: Long,
    val completionDateMillis: Long? = null,
    val initialWeightKg: Double = 0.0,
    val finalDryWeightKg: Double = 0.0,
    val moisturePercent: Double = 0.0,
    val qualityGrade: String = "Grade A",
    val dryingCostMinor: Long = 0L,
    val status: String = "Drying", // Drying, Completed
    val transferredToInventory: Boolean = false,
    val notes: String = "",
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "drying_observations",
    indices = [Index("batchId"), Index("observedAtMillis")]
)
data class DryingObservationEntity(
    @PrimaryKey val id: String,
    val batchId: String,
    val observedAtMillis: Long,
    val weightKg: Double,
    val moisturePercent: Double = 0.0,
    val notes: String = ""
)

@Entity(
    tableName = "inventory_items",
    indices = [Index("category"), Index("name")]
)
data class InventoryItemEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val name: String,
    val category: String, // Wet cacao beans, Fermented cacao beans, Dried cacao beans, Cacao seedlings, Fertilizers, Farm supplies, Agricultural equipment, Tablea, Chocolate, Other farm products
    val batchCode: String = "",
    val quantity: Double = 0.0,
    val unit: String = "kg",
    val costPerUnitMinor: Long = 0L,
    val storageLocation: String = "Main Bodega",
    val qualityGrade: String = "Standard",
    val lowStockThreshold: Double = 10.0,
    val isDemo: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "inventory_movements",
    indices = [Index("itemId"), Index("movementDateMillis")]
)
data class InventoryMovementEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val itemName: String,
    val movementType: String, // STOCK_IN, STOCK_OUT, ADJUSTMENT, DAMAGED, SALE, TRANSFER
    val quantityDelta: Double, // Positive for in, negative for out
    val balanceAfter: Double,
    val referenceNote: String = "",
    val movementDateMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "buyers",
    indices = [Index("name")]
)
data class BuyerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val companyName: String = "",
    val contactNumber: String = "",
    val address: String = "",
    val notes: String = "",
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sales",
    indices = [Index("farmId"), Index("buyerId"), Index("saleDateMillis")]
)
data class SaleEntity(
    @PrimaryKey val id: String,
    val transactionNumber: String,
    val farmId: String,
    val buyerId: String,
    val buyerName: String,
    val inventoryItemId: String? = null,
    val productName: String,
    val batchCode: String = "",
    val quantity: Double,
    val unit: String = "kg",
    val unitPriceMinor: Long,
    val discountMinor: Long = 0L,
    val totalAmountMinor: Long,
    val amountPaidMinor: Long,
    val paymentMethod: String = "Cash", // Cash, Bank Transfer, GCash, Credit
    val paymentStatus: String = "Paid", // Paid, Partial, Unpaid
    val saleDateMillis: Long,
    val notes: String = "",
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "payments",
    indices = [Index("saleId"), Index("paymentDateMillis")]
)
data class PaymentEntity(
    @PrimaryKey val id: String,
    val saleId: String,
    val amountMinor: Long,
    val paymentMethod: String = "Cash",
    val paymentDateMillis: Long,
    val notes: String = ""
)

@Entity(
    tableName = "transactions",
    indices = [Index("farmId"), Index("type"), Index("transactionDateMillis"), Index("referenceId")]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val zoneId: String = "",
    val type: String, // "INCOME" or "EXPENSE"
    val category: String,
    val amountMinor: Long, // Always stored in integer minor units (centavos)
    val description: String,
    val paymentMethod: String = "Cash",
    val isCapitalExpenditure: Boolean = false,
    val isCashFlow: Boolean = true,
    val referenceType: String = "MANUAL", // MANUAL, SALE, PAYMENT, PAYROLL, FERTILIZER, HARVEST
    val referenceId: String = "",
    val receiptPath: String? = null,
    val notes: String = "",
    val transactionDateMillis: Long,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "workers",
    indices = [Index("fullName"), Index("isActive")]
)
data class WorkerEntity(
    @PrimaryKey val id: String,
    val workerCode: String,
    val farmId: String,
    val fullName: String,
    val contactNumber: String = "",
    val address: String = "",
    val employmentType: String = "Daily", // Daily, Hourly, Task-based
    val dailyWageMinor: Long = 50000L, // PHP 500.00
    val hourlyWageMinor: Long = 6500L,
    val startDateMillis: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "attendance",
    indices = [Index("workerId"), Index("workDateMillis")]
)
data class AttendanceEntity(
    @PrimaryKey val id: String,
    val workerId: String,
    val workerName: String,
    val farmId: String,
    val workDateMillis: Long,
    val hoursWorked: Double = 8.0,
    val overtimeHours: Double = 0.0,
    val taskNote: String = "",
    val status: String = "Present", // Present, Half-day, Absent
    val isDemo: Boolean = false
)

@Entity(
    tableName = "payroll",
    indices = [Index("workerId"), Index("periodKey", unique = true)]
)
data class PayrollEntity(
    @PrimaryKey val id: String,
    val periodKey: String, // workerId_startDate_endDate to prevent duplicate payroll
    val workerId: String,
    val workerName: String,
    val farmId: String,
    val periodLabel: String,
    val daysWorked: Double,
    val grossPayMinor: Long,
    val advanceDeductionMinor: Long,
    val netPayMinor: Long,
    val paidDateMillis: Long,
    val paymentMethod: String = "Cash",
    val notes: String = "",
    val isDemo: Boolean = false
)

@Entity(
    tableName = "worker_advances",
    indices = [Index("workerId"), Index("advanceDateMillis")]
)
data class WorkerAdvanceEntity(
    @PrimaryKey val id: String,
    val workerId: String,
    val workerName: String,
    val amountMinor: Long,
    val advanceDateMillis: Long,
    val isDeducted: Boolean = false,
    val notes: String = "",
    val isDemo: Boolean = false
)

@Entity(
    tableName = "farm_tasks",
    indices = [Index("farmId"), Index("dueDateMillis"), Index("isCompleted")]
)
data class FarmTaskEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val zoneId: String = "",
    val title: String,
    val category: String = "General", // Pruning, Harvesting, Fertilizer, Pest Inspection, Grass Cutting, Irrigation, Sanitation, Soil Sampling, Maintenance, Fermentation, Drying, Payroll, Custom
    val description: String = "",
    val assignedWorker: String = "",
    val startDateMillis: Long,
    val dueDateMillis: Long,
    val priority: String = "Medium", // Low, Medium, High
    val recurrence: String = "None", // None, Daily, Weekly, Monthly
    val reminderEnabled: Boolean = false,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "knowledge_articles",
    indices = [Index("category")]
)
data class KnowledgeArticleEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val content: String,
    val sourceReference: String,
    val reviewDate: String,
    val requiresEditorialReview: Boolean = false,
    val lastViewedAtMillis: Long = 0L
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val articleId: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "calculator_history",
    indices = [Index("calculatorName"), Index("savedAtMillis")]
)
data class CalculatorHistoryEntity(
    @PrimaryKey val id: String,
    val calculatorName: String,
    val inputSummary: String,
    val resultSummary: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "backup_history",
    indices = [Index("createdAtMillis")]
)
data class BackupHistoryEntity(
    @PrimaryKey val id: String,
    val fileName: String,
    val recordCount: Int,
    val sizeBytes: Long,
    val checksumSha256: String,
    val actionType: String, // EXPORT, RESTORE
    val createdAtMillis: Long = System.currentTimeMillis()
)
