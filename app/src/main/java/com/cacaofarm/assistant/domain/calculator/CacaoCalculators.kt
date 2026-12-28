package com.cacaofarm.assistant.domain.calculator

import com.cacaofarm.assistant.util.formatDecimal
import com.cacaofarm.assistant.util.safeDiv
import com.cacaofarm.assistant.util.safePercent

data class CalcField(
    val key: String,
    val label: String,
    val defaultValue: String,
    val hint: String = "",
    val isSelect: Boolean = false,
    val options: List<String> = emptyList()
)

data class CalcResult(
    val primaryLabel: String,
    val primaryValue: String,
    val details: List<Pair<String, String>> = emptyList(),
    val error: String? = null,
    val assumptionNote: String = "Estimated figure based on your entered values."
)

data class CalculatorDef(
    val id: Int,
    val name: String,
    val shortDesc: String,
    val category: String,
    val formula: String,
    val fields: List<CalcField>,
    val compute: (Map<String, String>) -> CalcResult
)

object CacaoCalculators {

    private fun num(map: Map<String, String>, key: String): Double =
        map[key]?.replace(",", "")?.trim()?.toDoubleOrNull() ?: Double.NaN

    fun all(): List<CalculatorDef> = listOf(
        // 1. Planting density
        CalculatorDef(
            1, "Planting Density", "Trees per hectare from spacing", "Field",
            "Trees/ha = 10,000 ÷ (row spacing × tree spacing)",
            listOf(
                CalcField("row", "Row Spacing (m)", "3.0"),
                CalcField("tree", "Tree Spacing (m)", "3.0")
            )
        ) { m ->
            val r = num(m, "row"); val t = num(m, "tree")
            if (r.isNaN() || t.isNaN() || r <= 0 || t <= 0) {
                CalcResult("Error", "—", error = "Enter spacing values greater than 0 meters.")
            } else {
                val areaPerTree = r * t
                val density = 10000.0 / areaPerTree
                CalcResult(
                    "Trees per Hectare",
                    "${formatDecimal(density, 0)} trees/ha",
                    listOf(
                        "Area per tree" to "${formatDecimal(areaPerTree, 2)} m²",
                        "Arrangement" to if (r == t) "Square" else "Rectangular"
                    ),
                    assumptionNote = "Gross monocrop estimate; reduce for roads, drainage, and intercrops."
                )
            }
        },
        // 2. Total planting capacity
        CalculatorDef(
            2, "Total Planting Capacity", "Estimated trees for your usable area", "Field",
            "Estimated trees = usable area (m²) ÷ area occupied per tree (m²)",
            listOf(
                CalcField("area", "Usable Area (m²)", "10000"),
                CalcField("perTree", "Area per Tree (m²)", "9.0")
            )
        ) { m ->
            val area = num(m, "area"); val per = num(m, "perTree")
            if (area.isNaN() || per.isNaN() || area <= 0 || per <= 0) {
                CalcResult("Error", "—", error = "Area and spacing must be greater than 0.")
            } else {
                val count = area / per
                CalcResult("Estimated Trees", "${formatDecimal(count, 0)} trees", listOf("Area in Hectares" to "${formatDecimal(area / 10000.0, 3)} ha"))
            }
        },
        // 3. Fertilizer quantity
        CalculatorDef(
            3, "Fertilizer Quantity", "Required kg and estimated purchase cost", "Agronomy",
            "Total kg = trees × user-entered approved g/tree ÷ 1,000",
            listOf(
                CalcField("trees", "Number of Trees", "500"),
                CalcField("grams", "Approved Grams / Tree", "250"),
                CalcField("bagKg", "Bag Size (kg)", "50"),
                CalcField("price", "Price per Bag", "1900")
            )
        ) { m ->
            val trees = num(m, "trees"); val g = num(m, "grams"); val bag = num(m, "bagKg"); val price = num(m, "price")
            if (trees <= 0 || g <= 0 || bag <= 0 || trees.isNaN() || g.isNaN()) {
                CalcResult("Error", "—", error = "Enter valid positive quantities.")
            } else {
                val totalKg = trees * g / 1000.0
                val bags = kotlin.math.ceil(totalKg / bag)
                val cost = if (!price.isNaN() && price >= 0) bags * price else 0.0
                CalcResult(
                    "Total Fertilizer Needed",
                    "${formatDecimal(totalKg, 1)} kg",
                    listOf(
                        "Bags to buy (rounded up)" to "${formatDecimal(bags, 0)} bags",
                        "Estimated Cost" to formatDecimal(cost, 2)
                    ),
                    assumptionNote = "Always verify application rates from soil test results and official labels."
                )
            }
        },
        // 4. Harvest projection
        CalculatorDef(
            4, "Harvest Projection", "Annual dry bean production estimate", "Harvest",
            "Annual dry kg = bearing trees × estimated dry yield/tree/year",
            listOf(
                CalcField("trees", "Bearing Trees", "980"),
                CalcField("yield", "Est. Dry Yield / Tree / Yr (kg)", "1.3"),
                CalcField("price", "Est. Selling Price / kg", "285")
            )
        ) { m ->
            val trees = num(m, "trees"); val y = num(m, "yield"); val p = num(m, "price")
            if (trees <= 0 || y <= 0 || trees.isNaN() || y.isNaN()) {
                CalcResult("Error", "—", error = "Enter positive tree count and yield.")
            } else {
                val annual = trees * y
                val rev = if (!p.isNaN() && p >= 0) annual * p else 0.0
                CalcResult("Projected Annual Yield", "${formatDecimal(annual, 1)} kg dry", listOf("Avg Monthly" to "${formatDecimal(annual / 12.0, 1)} kg", "Est. Gross Revenue" to formatDecimal(rev, 2)))
            }
        },
        // 5. Wet-to-dry recovery
        CalculatorDef(
            5, "Wet-to-Dry Recovery", "Postharvest bean drying recovery %", "Postharvest",
            "Recovery % = (dry bean weight ÷ wet bean weight) × 100",
            listOf(
                CalcField("wet", "Wet Bean Weight (kg)", "212"),
                CalcField("dry", "Dry Bean Weight (kg)", "82.5")
            )
        ) { m ->
            val wet = num(m, "wet"); val dry = num(m, "dry")
            if (wet <= 0 || dry < 0 || wet.isNaN() || dry.isNaN()) {
                CalcResult("Error", "—", error = "Wet weight must be greater than 0.")
            } else {
                val rec = safePercent(dry, wet)
                CalcResult("Dry Bean Recovery", "${formatDecimal(rec, 1)}%", listOf("Weight Loss" to "${formatDecimal(wet - dry, 1)} kg", "Typical benchmark" to "35% – 40%"))
            }
        },
        // 6. Pest infestation
        CalculatorDef(
            6, "Pest Infestation Rate", "Percentage of affected trees or pods", "Agronomy",
            "Infestation % = (affected units ÷ inspected units) × 100",
            listOf(
                CalcField("inspected", "Inspected Units (trees/pods)", "480"),
                CalcField("affected", "Affected Units", "52")
            )
        ) { m ->
            val ins = num(m, "inspected"); val aff = num(m, "affected")
            if (ins <= 0 || aff < 0 || ins.isNaN() || aff.isNaN()) {
                CalcResult("Error", "—", error = "Inspected units must be greater than 0.")
            } else {
                val pct = safePercent(aff, ins)
                val band = when { pct < 5 -> "Low"; pct < 15 -> "Moderate"; pct < 30 -> "High"; else -> "Critical" }
                CalcResult("Infestation Rate", "${formatDecimal(pct, 1)}%", listOf("Severity Band" to band, "Healthy Units" to formatDecimal((ins - aff).coerceAtLeast(0.0), 0)))
            }
        },
        // 7. Production cost
        CalculatorDef(
            7, "Production Cost / kg", "Unit cost of producing cacao beans", "Finance",
            "Cost/kg = total attributable production expenses ÷ total weight (kg)",
            listOf(
                CalcField("expenses", "Total Production Expenses", "19330"),
                CalcField("weight", "Total Production Weight (kg)", "140")
            )
        ) { m ->
            val exp = num(m, "expenses"); val w = num(m, "weight")
            if (exp < 0 || w <= 0 || exp.isNaN() || w.isNaN()) {
                CalcResult("Error", "—", error = "Production weight must be greater than 0.")
            } else {
                CalcResult("Cost per Kilogram", formatDecimal(safeDiv(exp, w), 2), listOf("Expenses" to formatDecimal(exp, 2), "Weight" to "${formatDecimal(w, 1)} kg"))
            }
        },
        // 8. Break-even selling price
        CalculatorDef(
            8, "Break-Even Selling Price", "Minimum price to cover farm expenses", "Finance",
            "Break-even price = total attributable expenses ÷ sellable quantity",
            listOf(
                CalcField("expenses", "Total Expenses", "25000"),
                CalcField("qty", "Sellable Quantity (kg)", "150")
            )
        ) { m ->
            val exp = num(m, "expenses"); val q = num(m, "qty")
            if (exp < 0 || q <= 0 || exp.isNaN() || q.isNaN()) {
                CalcResult("Error", "—", error = "Sellable quantity must be greater than 0.")
            } else {
                val be = safeDiv(exp, q)
                CalcResult("Break-Even Price / kg", formatDecimal(be, 2), listOf("At +20% margin" to formatDecimal(be / 0.8, 2), "At +30% markup" to formatDecimal(be * 1.3, 2)))
            }
        },
        // 9. Profit margin
        CalculatorDef(
            9, "Profit Margin", "Net profit relative to revenue", "Finance",
            "Profit margin % = (net profit ÷ revenue) × 100",
            listOf(
                CalcField("revenue", "Total Revenue", "41300"),
                CalcField("cost", "Total Cost", "24500")
            )
        ) { m ->
            val rev = num(m, "revenue"); val cost = num(m, "cost")
            if (rev <= 0 || cost < 0 || rev.isNaN() || cost.isNaN()) {
                CalcResult("Error", "—", error = "Revenue must be greater than 0.")
            } else {
                val profit = rev - cost
                CalcResult("Profit Margin", "${formatDecimal(safePercent(profit, rev), 1)}%", listOf("Net Profit" to formatDecimal(profit, 2)))
            }
        },
        // 10. Markup
        CalculatorDef(
            10, "Markup Percentage", "Profit added relative to cost", "Finance",
            "Markup % = (profit ÷ cost) × 100",
            listOf(
                CalcField("cost", "Product Cost", "150"),
                CalcField("price", "Selling Price", "220")
            )
        ) { m ->
            val cost = num(m, "cost"); val price = num(m, "price")
            if (cost <= 0 || price < 0 || cost.isNaN() || price.isNaN()) {
                CalcResult("Error", "—", error = "Cost must be greater than 0.")
            } else {
                val profit = price - cost
                CalcResult("Markup %", "${formatDecimal(safePercent(profit, cost), 1)}%", listOf("Unit Profit" to formatDecimal(profit, 2)))
            }
        },
        // 11. ROI
        CalculatorDef(
            11, "Return on Investment (ROI)", "Evaluate farm capital upgrades", "Finance",
            "ROI % = (net return ÷ investment cost) × 100",
            listOf(
                CalcField("return", "Net Return", "58000"),
                CalcField("investment", "Investment Cost", "40000")
            )
        ) { m ->
            val ret = num(m, "return"); val inv = num(m, "investment")
            if (inv <= 0 || ret.isNaN() || inv.isNaN()) {
                CalcResult("Error", "—", error = "Investment cost must be greater than 0.")
            } else {
                CalcResult("ROI", "${formatDecimal(safePercent(ret, inv), 1)}%", listOf("Net Gain Ratio" to "${formatDecimal(safeDiv(ret, inv), 2)}x"))
            }
        },
        // 12. Labor cost
        CalculatorDef(
            12, "Labor Cost", "Total crew expense for farm work", "Operations",
            "Total labor = workers × working days × daily wage",
            listOf(
                CalcField("workers", "Worker Count", "3"),
                CalcField("days", "Working Days", "6"),
                CalcField("wage", "Daily Wage / Worker", "500")
            )
        ) { m ->
            val w = num(m, "workers"); val d = num(m, "days"); val wage = num(m, "wage")
            if (w <= 0 || d <= 0 || wage < 0 || w.isNaN() || d.isNaN()) {
                CalcResult("Error", "—", error = "Enter valid worker count and days.")
            } else {
                val total = w * d * wage
                CalcResult("Total Labor Cost", formatDecimal(total, 2), listOf("Total Person-Days" to formatDecimal(w * d, 1)))
            }
        },
        // 13. Electricity cost
        CalculatorDef(
            13, "Electricity Cost", "Dryer, grinder, or roaster power usage", "Processing",
            "kWh = (watts × hours) ÷ 1,000; Cost = kWh × rate",
            listOf(
                CalcField("watts", "Power Rating (Watts)", "1200"),
                CalcField("hours", "Operating Hours", "10"),
                CalcField("rate", "Rate per kWh", "12.5")
            )
        ) { m ->
            val watts = num(m, "watts"); val h = num(m, "hours"); val rate = num(m, "rate")
            if (watts <= 0 || h <= 0 || rate < 0 || watts.isNaN() || h.isNaN()) {
                CalcResult("Error", "—", error = "Enter valid wattage and hours.")
            } else {
                val kwh = watts * h / 1000.0
                CalcResult("Electricity Cost", formatDecimal(kwh * rate, 2), listOf("Consumption" to "${formatDecimal(kwh, 2)} kWh"))
            }
        },
        // 14. Irrigation water cost
        CalculatorDef(
            14, "Irrigation Water Cost", "Pump volume and energy cost estimate", "Operations",
            "Liters = flow (L/min) × minutes; Power = kW × hrs × rate",
            listOf(
                CalcField("flow", "Pump Flow (L/min)", "40"),
                CalcField("hours", "Pump Hours", "4"),
                CalcField("kw", "Pump Power (kW)", "1.1"),
                CalcField("rate", "Electricity Rate / kWh", "12.5")
            )
        ) { m ->
            val f = num(m, "flow"); val h = num(m, "hours"); val kw = num(m, "kw"); val r = num(m, "rate")
            if (f <= 0 || h <= 0 || kw < 0 || r < 0) {
                CalcResult("Error", "—", error = "Flow rate and hours must be greater than 0.")
            } else {
                val liters = f * h * 60.0
                val kwh = kw * h
                CalcResult("Irrigation Cost", formatDecimal(kwh * r, 2), listOf("Water Pumped" to "${formatDecimal(liters, 0)} L", "Energy Used" to "${formatDecimal(kwh, 2)} kWh"))
            }
        },
        // 15. Annual farm profitability
        CalculatorDef(
            15, "Annual Farm Profitability", "Full-year cacao enterprise outlook", "Finance",
            "Profit = (production × price) − annual expenses",
            listOf(
                CalcField("prod", "Annual Production (kg)", "1250"),
                CalcField("price", "Selling Price / kg", "285"),
                CalcField("exp", "Annual Expenses", "168000")
            )
        ) { m ->
            val p = num(m, "prod"); val pr = num(m, "price"); val e = num(m, "exp")
            if (p <= 0 || pr <= 0 || e < 0) {
                CalcResult("Error", "—", error = "Production and selling price must be > 0.")
            } else {
                val rev = p * pr
                val profit = rev - e
                CalcResult("Annual Operating Profit", formatDecimal(profit, 2), listOf("Gross Revenue" to formatDecimal(rev, 2), "Avg Monthly Profit" to formatDecimal(profit / 12.0, 2), "Margin" to "${formatDecimal(safePercent(profit, rev), 1)}%"))
            }
        },
        // 16. Chocolate formulation
        CalculatorDef(
            16, "Chocolate Formulation", "Blend two ingredients to hit target cacao %", "Processing",
            "Ratio A = (Target % − B %) ÷ (A % − B %)",
            listOf(
                CalcField("cacaoA", "Ingredient A Cacao %", "100"),
                CalcField("cacaoB", "Ingredient B Cacao %", "0"),
                CalcField("target", "Target Cacao %", "70"),
                CalcField("batch", "Total Batch Weight (g)", "1000")
            )
        ) { m ->
            val a = num(m, "cacaoA"); val b = num(m, "cacaoB"); val t = num(m, "target"); val w = num(m, "batch")
            val low = minOf(a, b); val high = maxOf(a, b)
            when {
                a.isNaN() || b.isNaN() || t.isNaN() || w <= 0 -> CalcResult("Error", "—", error = "Enter valid percentages and positive batch weight.")
                a == b -> CalcResult("Error", "—", error = "Ingredient cacao percentages must be different.")
                t < low || t > high -> CalcResult("Error", "—", error = "Target % must lie between ${formatDecimal(low, 1)}% and ${formatDecimal(high, 1)}%.")
                else -> {
                    val weightA = w * (t - b) / (a - b)
                    val weightB = w - weightA
                    CalcResult("Blend Ratio Ready", "${formatDecimal(weightA, 1)}g A + ${formatDecimal(weightB, 1)}g B", listOf("Ingredient A (${formatDecimal(a, 0)}%)" to "${formatDecimal(weightA, 1)} g", "Ingredient B (${formatDecimal(b, 0)}%)" to "${formatDecimal(weightB, 1)} g"))
                }
            }
        },
        // 17. Tablea production costing
        CalculatorDef(
            17, "Tablea Production Costing", "Unit cost per pack of pure cacao tablea", "Processing",
            "Unit cost = (materials + labor + power + pack + overhead) ÷ units",
            listOf(
                CalcField("materials", "Raw Cacao Beans Cost", "2850"),
                CalcField("labor", "Labor Cost", "600"),
                CalcField("power", "Electricity Cost", "220"),
                CalcField("pack", "Packaging Cost", "350"),
                CalcField("overhead", "Overhead", "200"),
                CalcField("units", "Total Packs Produced", "36")
            )
        ) { m ->
            val total = listOf("materials", "labor", "power", "pack", "overhead").sumOf { num(m, it).takeIf { !it.isNaN() } ?: 0.0 }
            val units = num(m, "units")
            if (units <= 0 || units.isNaN()) {
                CalcResult("Error", "—", error = "Units produced must be greater than 0.")
            } else {
                val unitCost = total / units
                CalcResult("Cost per Pack", formatDecimal(unitCost, 2), listOf("Total Batch Cost" to formatDecimal(total, 2), "At 40% Markup" to formatDecimal(unitCost * 1.4, 2)))
            }
        },
        // 18. Selling price calculator
        CalculatorDef(
            18, "Selling Price Calculator", "Price from target markup or margin %", "Finance",
            "Markup: cost × (1 + r) • Margin: cost ÷ (1 − r)",
            listOf(
                CalcField("cost", "Unit Cost", "120"),
                CalcField("pct", "Target % (e.g. 30)", "30"),
                CalcField("mode", "Pricing Mode", "Markup", isSelect = true, options = listOf("Markup", "Profit Margin"))
            )
        ) { m ->
            val cost = num(m, "cost"); val pct = num(m, "pct")
            val mode = m["mode"] ?: "Markup"
            if (cost <= 0 || pct < 0 || cost.isNaN() || pct.isNaN()) {
                CalcResult("Error", "—", error = "Enter valid positive cost and percentage.")
            } else if (mode == "Profit Margin" && pct >= 100.0) {
                CalcResult("Error", "—", error = "Margin % must be less than 100%.")
            } else {
                val price = if (mode == "Markup") cost * (1.0 + pct / 100.0) else cost / (1.0 - pct / 100.0)
                CalcResult("Recommended Price", formatDecimal(price, 2), listOf("Unit Profit" to formatDecimal(price - cost, 2), "Mode" to mode))
            }
        },
        // 19. Unit converter
        CalculatorDef(
            19, "Agricultural Unit Converter", "Weight, area, and liquid conversions", "Utility",
            "Instant exact conversion across farm measurement units",
            listOf(
                CalcField("value", "Value", "1.0"),
                CalcField("from", "From Unit", "ha", isSelect = true, options = listOf("g", "kg", "t", "lb", "m²", "ha", "acre", "L", "mL")),
                CalcField("to", "To Unit", "m²", isSelect = true, options = listOf("g", "kg", "t", "lb", "m²", "ha", "acre", "L", "mL"))
            )
        ) { m ->
            val v = num(m, "value"); val from = m["from"] ?: "ha"; val to = m["to"] ?: "m²"
            val groupWeight = mapOf("g" to 1.0, "kg" to 1000.0, "t" to 1_000_000.0, "lb" to 453.59237)
            val groupArea = mapOf("m²" to 1.0, "ha" to 10_000.0, "acre" to 4046.8564224)
            val groupVol = mapOf("mL" to 1.0, "L" to 1000.0)
            val groups = listOf(groupWeight, groupArea, groupVol)
            val grp = groups.firstOrNull { from in it && to in it }
            when {
                v.isNaN() -> CalcResult("Error", "—", error = "Enter a valid number.")
                grp == null -> CalcResult("Error", "—", error = "Select two compatible units (weight, area, or volume).")
                else -> {
                    val out = v * grp[from]!! / grp[to]!!
                    CalcResult("Converted Value", "${formatDecimal(out, 4)} $to", listOf("Input" to "${formatDecimal(v, 4)} $from"))
                }
            }
        },
        // 20. Farm rehabilitation costing
        CalculatorDef(
            20, "Farm Rehabilitation Costing", "Budget for side-grafting & replanting", "Field",
            "Total = trees × (scion/seedling + labor + inputs) + contingency",
            listOf(
                CalcField("trees", "Trees to Rehabilitate", "150"),
                CalcField("material", "Planting Material / Tree", "65"),
                CalcField("labor", "Grafting & Pruning Labor / Tree", "85"),
                CalcField("inputs", "Other Inputs / Tree", "40"),
                CalcField("contingency", "Contingency %", "10")
            )
        ) { m ->
            val trees = num(m, "trees"); val mat = num(m, "material"); val lab = num(m, "labor"); val inp = num(m, "inputs"); val cont = num(m, "contingency")
            if (trees <= 0 || trees.isNaN()) {
                CalcResult("Error", "—", error = "Enter a valid number of trees.")
            } else {
                val base = trees * (mat + lab + inp)
                val total = base * (1.0 + (cont.takeIf { !it.isNaN() && it >= 0 } ?: 0.0) / 100.0)
                CalcResult("Est. Rehabilitation Cost", formatDecimal(total, 2), listOf("Base Cost" to formatDecimal(base, 2), "Cost per Tree" to formatDecimal(total / trees, 2)))
            }
        }
    )
}
