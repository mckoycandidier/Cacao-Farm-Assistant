package com.cacaofarm.assistant.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.cacaofarm.assistant.data.local.database.CacaoFarmDatabase
import com.cacaofarm.assistant.data.local.entity.*
import com.cacaofarm.assistant.security.PinSecurityHelper
import com.cacaofarm.assistant.util.newUuid
import com.cacaofarm.assistant.util.nowMillis
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class BackupSummary(
    val formatVersion: Int,
    val createdAtMillis: Long,
    val recordCount: Int,
    val checksumSha256: String,
    val farmCount: Int
)

class BackupManager(
    private val context: Context,
    private val db: CacaoFarmDatabase
) {
    companion object {
        const val FORMAT_VERSION = 1
        private const val DATA_ENTRY = "cacao_backup_data.json"
        private const val MANIFEST_ENTRY = "manifest.json"
    }

    suspend fun exportToUri(uri: Uri): Result<BackupHistoryEntity> = runCatching {
        val farms = db.farmDao().getAllSnapshot()
        val zones = db.farmZoneDao().getAllSnapshot()
        val harvests = db.harvestDao().getAllSnapshot()
        val pests = db.pestDao().getRecordsSnapshot()
        val ferts = db.fertilizerDao().getProductsSnapshot()
        val inv = db.inventoryDao().getItemsSnapshot()
        val sales = db.salesAndFinanceDao().getSalesSnapshot()
        val txs = db.salesAndFinanceDao().getTransactionsSnapshot()
        val tasks = db.taskDao().getTasksSnapshot()

        val root = JSONObject().apply {
            put("farms", farms.toJsonArray { f ->
                JSONObject().put("id", f.id).put("name", f.name).put("ownerName", f.ownerName)
                    .put("address", f.address).put("municipality", f.municipality).put("province", f.province)
                    .put("country", f.country).put("totalAreaHa", f.totalAreaHa).put("cultivatedAreaHa", f.cultivatedAreaHa)
                    .put("soilType", f.soilType).put("elevationMeters", f.elevationMeters)
                    .put("irrigationAvailable", f.irrigationAvailable).put("intercroppingInfo", f.intercroppingInfo)
                    .put("description", f.description).put("isDemo", f.isDemo).put("isArchived", f.isArchived)
            })
            put("zones", zones.toJsonArray { z ->
                JSONObject().put("id", z.id).put("farmId", z.farmId).put("name", z.name)
                    .put("areaHa", z.areaHa).put("plantingDistance", z.plantingDistance).put("varieties", z.varieties)
                    .put("totalTrees", z.totalTrees).put("bearingTrees", z.bearingTrees)
                    .put("nonBearingTrees", z.nonBearingTrees).put("deadTrees", z.deadTrees)
                    .put("shadeTrees", z.shadeTrees).put("coconutTrees", z.coconutTrees).put("notes", z.notes)
                    .put("isDemo", z.isDemo)
            })
            put("harvests", harvests.toJsonArray { h ->
                JSONObject().put("id", h.id).put("harvestCode", h.harvestCode).put("farmId", h.farmId)
                    .put("zoneId", h.zoneId).put("varietyCode", h.varietyCode)
                    .put("harvestDateMillis", h.harvestDateMillis).put("harvestedTrees", h.harvestedTrees)
                    .put("totalPods", h.totalPods).put("healthyPods", h.healthyPods)
                    .put("damagedPods", h.damagedPods).put("rejectedPods", h.rejectedPods)
                    .put("wetBeanWeightKg", h.wetBeanWeightKg).put("allocatedWeightKg", h.allocatedWeightKg)
                    .put("laborCostMinor", h.laborCostMinor).put("transportCostMinor", h.transportCostMinor)
                    .put("notes", h.notes).put("isDemo", h.isDemo)
            })
            put("pests", pests.toJsonArray { p ->
                JSONObject().put("id", p.id).put("farmId", p.farmId).put("zoneId", p.zoneId)
                    .put("pestName", p.pestName).put("observationDateMillis", p.observationDateMillis)
                    .put("inspectedTrees", p.inspectedTrees).put("affectedTrees", p.affectedTrees)
                    .put("inspectedPods", p.inspectedPods).put("damagedPods", p.damagedPods)
                    .put("severity", p.severity).put("actionTaken", p.actionTaken)
                    .put("treatmentCostMinor", p.treatmentCostMinor).put("status", p.status).put("notes", p.notes)
            })
            put("fertilizers", ferts.toJsonArray { f ->
                JSONObject().put("id", f.id).put("name", f.name).put("category", f.category)
                    .put("classification", f.classification).put("npkComposition", f.npkComposition)
                    .put("purchasedKg", f.purchasedKg).put("remainingKg", f.remainingKg)
                    .put("pricePerKgMinor", f.pricePerKgMinor).put("totalCostMinor", f.totalCostMinor)
            })
            put("inventory", inv.toJsonArray { i ->
                JSONObject().put("id", i.id).put("farmId", i.farmId).put("name", i.name)
                    .put("category", i.category).put("batchCode", i.batchCode).put("quantity", i.quantity)
                    .put("unit", i.unit).put("costPerUnitMinor", i.costPerUnitMinor)
                    .put("storageLocation", i.storageLocation).put("qualityGrade", i.qualityGrade)
                    .put("lowStockThreshold", i.lowStockThreshold)
            })
            put("sales", sales.toJsonArray { s ->
                JSONObject().put("id", s.id).put("transactionNumber", s.transactionNumber).put("farmId", s.farmId)
                    .put("buyerId", s.buyerId).put("buyerName", s.buyerName).put("productName", s.productName)
                    .put("quantity", s.quantity).put("unit", s.unit).put("unitPriceMinor", s.unitPriceMinor)
                    .put("discountMinor", s.discountMinor).put("totalAmountMinor", s.totalAmountMinor)
                    .put("amountPaidMinor", s.amountPaidMinor).put("paymentMethod", s.paymentMethod)
                    .put("paymentStatus", s.paymentStatus).put("saleDateMillis", s.saleDateMillis)
            })
            put("transactions", txs.toJsonArray { t ->
                JSONObject().put("id", t.id).put("farmId", t.farmId).put("zoneId", t.zoneId)
                    .put("type", t.type).put("category", t.category).put("amountMinor", t.amountMinor)
                    .put("description", t.description).put("paymentMethod", t.paymentMethod)
                    .put("isCapitalExpenditure", t.isCapitalExpenditure).put("referenceType", t.referenceType)
                    .put("referenceId", t.referenceId).put("transactionDateMillis", t.transactionDateMillis)
            })
            put("tasks", tasks.toJsonArray { tk ->
                JSONObject().put("id", tk.id).put("farmId", tk.farmId).put("zoneId", tk.zoneId)
                    .put("title", tk.title).put("category", tk.category).put("description", tk.description)
                    .put("assignedWorker", tk.assignedWorker).put("startDateMillis", tk.startDateMillis)
                    .put("dueDateMillis", tk.dueDateMillis).put("priority", tk.priority)
                    .put("recurrence", tk.recurrence).put("isCompleted", tk.isCompleted)
            })
        }

        val dataBytes = root.toString().toByteArray(Charsets.UTF_8)
        val checksum = PinSecurityHelper.sha256Hex(dataBytes)
        val recordCount = farms.size + zones.size + harvests.size + pests.size + ferts.size + inv.size + sales.size + txs.size + tasks.size
        val createdAt = nowMillis()

        val manifest = JSONObject()
            .put("app", "Cacao Farm Assistant")
            .put("formatVersion", FORMAT_VERSION)
            .put("createdAtMillis", createdAt)
            .put("recordCount", recordCount)
            .put("farmCount", farms.size)
            .put("checksumSha256", checksum)
            .toString().toByteArray(Charsets.UTF_8)

        val zipBytes = ByteArrayOutputStream().use { baos ->
            ZipOutputStream(baos).use { zos ->
                zos.putNextEntry(ZipEntry(MANIFEST_ENTRY))
                zos.write(manifest)
                zos.closeEntry()
                zos.putNextEntry(ZipEntry(DATA_ENTRY))
                zos.write(dataBytes)
                zos.closeEntry()
            }
            baos.toByteArray()
        }

        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(zipBytes)
        } ?: error("Cannot open destination backup file")

        val entry = BackupHistoryEntity(
            id = newUuid(),
            fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "cacao_backup.zip",
            recordCount = recordCount,
            sizeBytes = zipBytes.size.toLong(),
            checksumSha256 = checksum.take(16),
            actionType = "EXPORT",
            createdAtMillis = createdAt
        )
        db.knowledgeAndUtilityDao().insertBackupHistory(entry)
        entry
    }

    fun inspectBackup(uri: Uri): Result<BackupSummary> = runCatching {
        val entries = readSafeZipEntries(uri)
        val manifestBytes = entries[MANIFEST_ENTRY] ?: error("Missing backup manifest")
        val dataBytes = entries[DATA_ENTRY] ?: error("Missing backup data")
        val manifest = JSONObject(String(manifestBytes, Charsets.UTF_8))
        val version = manifest.getInt("formatVersion")
        require(version <= FORMAT_VERSION) { "Backup version $version is newer than this app supports" }
        val expectedHash = manifest.getString("checksumSha256")
        val actualHash = PinSecurityHelper.sha256Hex(dataBytes)
        require(expectedHash == actualHash) { "Backup integrity check failed (file may be corrupted)" }
        BackupSummary(
            formatVersion = version,
            createdAtMillis = manifest.getLong("createdAtMillis"),
            recordCount = manifest.getInt("recordCount"),
            checksumSha256 = actualHash,
            farmCount = manifest.optInt("farmCount", 0)
        )
    }

    suspend fun restoreFromUri(uri: Uri): Result<BackupHistoryEntity> = runCatching {
        val summary = inspectBackup(uri).getOrThrow()
        val entries = readSafeZipEntries(uri)
        val root = JSONObject(String(entries[DATA_ENTRY]!!, Charsets.UTF_8))

        db.withTransaction {
            root.optJSONArray("farms")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    FarmEntity(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        ownerName = o.optString("ownerName", ""),
                        address = o.optString("address", ""),
                        municipality = o.optString("municipality", ""),
                        province = o.optString("province", ""),
                        country = o.optString("country", "Philippines"),
                        totalAreaHa = o.optDouble("totalAreaHa", 0.0),
                        cultivatedAreaHa = o.optDouble("cultivatedAreaHa", 0.0),
                        soilType = o.optString("soilType", "Clay Loam"),
                        elevationMeters = o.optDouble("elevationMeters", 0.0),
                        irrigationAvailable = o.optBoolean("irrigationAvailable", false),
                        intercroppingInfo = o.optString("intercroppingInfo", ""),
                        description = o.optString("description", ""),
                        isDemo = o.optBoolean("isDemo", false),
                        isArchived = o.optBoolean("isArchived", false)
                    )
                }
                db.farmDao().upsertAll(list)
            }
            root.optJSONArray("zones")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    FarmZoneEntity(
                        id = o.getString("id"), farmId = o.getString("farmId"), name = o.getString("name"),
                        areaHa = o.optDouble("areaHa", 0.0), plantingDistance = o.optString("plantingDistance", "3m x 3m"),
                        varieties = o.optString("varieties", "UF18"), totalTrees = o.optInt("totalTrees", 0),
                        bearingTrees = o.optInt("bearingTrees", 0), nonBearingTrees = o.optInt("nonBearingTrees", 0),
                        deadTrees = o.optInt("deadTrees", 0), shadeTrees = o.optInt("shadeTrees", 0),
                        coconutTrees = o.optInt("coconutTrees", 0), notes = o.optString("notes", ""),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                }
                db.farmZoneDao().upsertAll(list)
            }
            root.optJSONArray("harvests")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    HarvestEntity(
                        id = o.getString("id"), harvestCode = o.getString("harvestCode"),
                        farmId = o.getString("farmId"), zoneId = o.optString("zoneId", ""),
                        varietyCode = o.optString("varietyCode", "UF18"),
                        harvestDateMillis = o.optLong("harvestDateMillis", nowMillis()),
                        harvestedTrees = o.optInt("harvestedTrees", 0), totalPods = o.optInt("totalPods", 0),
                        healthyPods = o.optInt("healthyPods", 0), damagedPods = o.optInt("damagedPods", 0),
                        rejectedPods = o.optInt("rejectedPods", 0),
                        wetBeanWeightKg = o.optDouble("wetBeanWeightKg", 0.0),
                        allocatedWeightKg = o.optDouble("allocatedWeightKg", 0.0),
                        laborCostMinor = o.optLong("laborCostMinor", 0L),
                        transportCostMinor = o.optLong("transportCostMinor", 0L),
                        notes = o.optString("notes", ""), isDemo = o.optBoolean("isDemo", false)
                    )
                }
                db.harvestDao().upsertAll(list)
            }
            root.optJSONArray("pests")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    PestRecordEntity(
                        id = o.getString("id"), farmId = o.getString("farmId"), zoneId = o.optString("zoneId", ""),
                        pestName = o.getString("pestName"), observationDateMillis = o.optLong("observationDateMillis", nowMillis()),
                        inspectedTrees = o.optInt("inspectedTrees", 0), affectedTrees = o.optInt("affectedTrees", 0),
                        inspectedPods = o.optInt("inspectedPods", 0), damagedPods = o.optInt("damagedPods", 0),
                        severity = o.optString("severity", "Low"), actionTaken = o.optString("actionTaken", ""),
                        treatmentCostMinor = o.optLong("treatmentCostMinor", 0L), status = o.optString("status", "Open"),
                        notes = o.optString("notes", "")
                    )
                }
                db.pestDao().upsertRecords(list)
            }
            root.optJSONArray("fertilizers")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    FertilizerProductEntity(
                        id = o.getString("id"), name = o.getString("name"),
                        category = o.optString("category", "Granular"),
                        classification = o.optString("classification", "Inorganic"),
                        npkComposition = o.optString("npkComposition", ""),
                        purchasedKg = o.optDouble("purchasedKg", 0.0), remainingKg = o.optDouble("remainingKg", 0.0),
                        pricePerKgMinor = o.optLong("pricePerKgMinor", 0L), totalCostMinor = o.optLong("totalCostMinor", 0L)
                    )
                }
                db.fertilizerDao().upsertProducts(list)
            }
            root.optJSONArray("inventory")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    InventoryItemEntity(
                        id = o.getString("id"), farmId = o.getString("farmId"), name = o.getString("name"),
                        category = o.optString("category", "Dried cacao beans"), batchCode = o.optString("batchCode", ""),
                        quantity = o.optDouble("quantity", 0.0), unit = o.optString("unit", "kg"),
                        costPerUnitMinor = o.optLong("costPerUnitMinor", 0L),
                        storageLocation = o.optString("storageLocation", "Main Bodega"),
                        qualityGrade = o.optString("qualityGrade", "Standard"),
                        lowStockThreshold = o.optDouble("lowStockThreshold", 10.0)
                    )
                }
                db.inventoryDao().upsertItems(list)
            }
            root.optJSONArray("sales")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    SaleEntity(
                        id = o.getString("id"), transactionNumber = o.getString("transactionNumber"),
                        farmId = o.getString("farmId"), buyerId = o.optString("buyerId", ""),
                        buyerName = o.optString("buyerName", ""), productName = o.optString("productName", ""),
                        quantity = o.optDouble("quantity", 0.0), unit = o.optString("unit", "kg"),
                        unitPriceMinor = o.optLong("unitPriceMinor", 0L), discountMinor = o.optLong("discountMinor", 0L),
                        totalAmountMinor = o.optLong("totalAmountMinor", 0L), amountPaidMinor = o.optLong("amountPaidMinor", 0L),
                        paymentMethod = o.optString("paymentMethod", "Cash"), paymentStatus = o.optString("paymentStatus", "Paid"),
                        saleDateMillis = o.optLong("saleDateMillis", nowMillis())
                    )
                }
                db.salesAndFinanceDao().upsertSales(list)
            }
            root.optJSONArray("transactions")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    TransactionEntity(
                        id = o.getString("id"), farmId = o.getString("farmId"), zoneId = o.optString("zoneId", ""),
                        type = o.getString("type"), category = o.getString("category"),
                        amountMinor = o.getLong("amountMinor"), description = o.optString("description", ""),
                        paymentMethod = o.optString("paymentMethod", "Cash"),
                        isCapitalExpenditure = o.optBoolean("isCapitalExpenditure", false),
                        referenceType = o.optString("referenceType", "MANUAL"),
                        referenceId = o.optString("referenceId", ""),
                        transactionDateMillis = o.optLong("transactionDateMillis", nowMillis())
                    )
                }
                db.salesAndFinanceDao().upsertTransactions(list)
            }
            root.optJSONArray("tasks")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    FarmTaskEntity(
                        id = o.getString("id"), farmId = o.getString("farmId"), zoneId = o.optString("zoneId", ""),
                        title = o.getString("title"), category = o.optString("category", "General"),
                        description = o.optString("description", ""), assignedWorker = o.optString("assignedWorker", ""),
                        startDateMillis = o.optLong("startDateMillis", nowMillis()),
                        dueDateMillis = o.optLong("dueDateMillis", nowMillis()),
                        priority = o.optString("priority", "Medium"), recurrence = o.optString("recurrence", "None"),
                        isCompleted = o.optBoolean("isCompleted", false)
                    )
                }
                db.taskDao().upsertAll(list)
            }
        }

        val entry = BackupHistoryEntity(
            id = newUuid(),
            fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "restored_backup.zip",
            recordCount = summary.recordCount,
            sizeBytes = 0L,
            checksumSha256 = summary.checksumSha256.take(16),
            actionType = "RESTORE",
            createdAtMillis = nowMillis()
        )
        db.knowledgeAndUtilityDao().insertBackupHistory(entry)
        entry
    }

    /**
     * Reads ZIP entries strictly in memory while preventing Zip Slip / path traversal attacks.
     */
    private fun readSafeZipEntries(uri: Uri): Map<String, ByteArray> {
        val result = mutableMapOf<String, ByteArray>()
        val tempRoot = File(context.cacheDir, "safe_zip_check").canonicalPath
        context.contentResolver.openInputStream(uri)?.use { stream ->
            ZipInputStream(stream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    val canonical = File(tempRoot, name).canonicalPath
                    require(canonical.startsWith(tempRoot + File.separator)) {
                        "Blocked unsafe ZIP entry path: $name"
                    }
                    if (!entry.isDirectory && (name == MANIFEST_ENTRY || name == DATA_ENTRY)) {
                        val buffer = ByteArrayOutputStream()
                        val chunk = ByteArray(4096)
                        var total = 0
                        while (true) {
                            val read = zis.read(chunk)
                            if (read <= 0) break
                            total += read
                            require(total <= 25 * 1024 * 1024) { "Backup entry exceeds safe size limit" }
                            buffer.write(chunk, 0, read)
                        }
                        result[name] = buffer.toByteArray()
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } ?: error("Cannot read selected backup file")
        return result
    }

    private fun <T> List<T>.toJsonArray(transform: (T) -> JSONObject): JSONArray {
        val arr = JSONArray()
        forEach { arr.put(transform(it)) }
        return arr
    }
}
