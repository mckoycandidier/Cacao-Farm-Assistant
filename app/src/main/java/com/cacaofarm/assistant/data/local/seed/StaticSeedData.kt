package com.cacaofarm.assistant.data.local.seed

import com.cacaofarm.assistant.data.local.entity.*
import java.util.Calendar

object StaticSeedData {

    fun defaultVarieties(): List<CacaoVarietyEntity> = listOf(
        CacaoVarietyEntity("var_ccn51", "CCN51", "Colección Castro Naranjal 51", "Ecuador", 560.0, 1.8, "High-yielding clone; requires well-managed fermentation for balanced flavor."),
        CacaoVarietyEntity("var_uf18", "UF18", "United Fruit 18", "Costa Rica / PH Standard", 480.0, 1.4, "Widely recommended NSIC-registered clone in the Philippines with bold cacao flavor."),
        CacaoVarietyEntity("var_br25", "BR25", "Batu Puteh / PH BR25", "Malaysia / PH Standard", 450.0, 1.3, "Strong vigor, good pod size, widely used in intercropped systems."),
        CacaoVarietyEntity("var_pg610", "PG610", "PG610 Selection", "Regional Clone", 440.0, 1.2, "Moderate vigor clone suited for smallholder planting with regular pruning."),
        CacaoVarietyEntity("var_mo2", "MO2", "MO2 Clone", "Regional Clone", 430.0, 1.15, "Balanced canopy habit; track pod productivity per zone."),
        CacaoVarietyEntity("var_w10", "W10", "W10 Selection", "Philippines", 460.0, 1.25, "Commonly paired with UF18 and BR25 for pollination diversity."),
        CacaoVarietyEntity("var_em1", "EM", "EM Varieties", "Philippines", 450.0, 1.2, "Local EM selections; record exact clone code in zone notes.")
    )

    fun defaultPestReferences(): List<PestReferenceEntity> = listOf(
        PestReferenceEntity(
            id = "pest_cpb",
            commonName = "Cacao Pod Borer (CPB)",
            scientificName = "Conopomorpha cramerella",
            category = "Insect",
            description = "Major insect pest attacking developing cacao pods. Larvae tunnel inside the pod husk and pulp, disrupting bean development.",
            symptoms = "Uneven or premature yellowing/ripening of pods, tiny pinhole exit marks on the husk.",
            visibleDamage = "Clumped, hardened, undersized beans fused inside the pod cavity with brown feeding galleries.",
            prevention = "Regular ripe-pod harvesting (every 1–2 weeks), canopy pruning for sunlight and airflow, and pod sleeving on small plots.",
            culturalManagement = "Collect and bury or compost infested husks away from trees. Maintain clean understory and consistent sanitation.",
            ipmGuidance = "Combine frequent harvesting, pruning, sanitation, and biological controls (such as black ant conservation where practiced). Consult DA/ATI for any approved product guidance.",
            referenceSources = "Philippine DA / ATI / DOST-PCAARRD Cacao IPM References",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_bpr",
            commonName = "Black Pod Rot",
            scientificName = "Phytophthora palmivora",
            category = "Disease",
            description = "Fungal-like disease thriving in high humidity, heavy rainfall, and overly dense shaded canopies.",
            symptoms = "Small water-soaked spots that turn firm, dark brown to black with sharp edges.",
            visibleDamage = "Rapid browning of the entire pod husk and rotting white-to-brown interior beans.",
            prevention = "Maintain open canopy via formative and maintenance pruning, improve soil drainage, avoid waterlogging.",
            culturalManagement = "Immediately remove infected pods during regular rounds and dispose away from healthy trees. Sanitize harvesting tools between trees.",
            ipmGuidance = "Prioritize airflow, drainage, and prompt sanitation. Verify registered treatments only through official agricultural extension offices and current product labels.",
            referenceSources = "Philippine DA / BPI / DOST-PCAARRD References",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_mirid",
            commonName = "Cacao Mirid Bugs",
            scientificName = "Helopeltis spp.",
            category = "Insect",
            description = "Sap-sucking bugs whose feeding lesions on young pods and shoots create entry points for secondary pathogens.",
            symptoms = "Circular dark sunken lesions scattered over pod husks and wilting young flushes.",
            visibleDamage = "Scarred or deformed pods, blackened shoots, dieback on young twigs.",
            prevention = "Regulate overhead shade to avoid overly damp microclimates; monitor early morning when bugs are active.",
            culturalManagement = "Inspect borders and shaded pockets regularly. Prune dead shoots and preserve natural predators.",
            ipmGuidance = "Threshold-based monitoring paired with shade management and sanitation. No unverified chemical rates are provided here.",
            referenceSources = "Philippine DA / ATI Integrated Pest Management Summaries",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_vsd",
            commonName = "Vascular Streak Dieback (VSD)",
            scientificName = "Ceratobasidium theobromae",
            category = "Disease",
            description = "Systemic disease causing yellowing leaves, twig dieback, and dark vascular streaking inside split stems.",
            symptoms = "Chlorotic leaves with green speckled patches, raised lenticels on bark, premature leaf fall.",
            visibleDamage = "Three characteristic brown streaks inside petiole scars and progressive branch death.",
            prevention = "Source certified disease-free planting materials and maintain nursery hygiene.",
            culturalManagement = "Prune infected branches about 30–40 cm below the last visible dark vascular streak; disinfect pruning shears.",
            ipmGuidance = "Early detection, sanitary pruning, and planting tolerant varieties recommended by local agricultural agencies.",
            referenceSources = "DOST-PCAARRD / DA Cacao Production Guide",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_stem_borer",
            commonName = "Stem Borers",
            scientificName = "Zeuzera spp. / Batocera spp.",
            category = "Insect",
            description = "Wood-boring larvae that tunnel inside branches and trunks, weakening structural strength and sap flow.",
            symptoms = "Sawdust-like frass pellets around small bark holes and sudden wilting of individual limbs.",
            visibleDamage = "Hollowed galleries inside woody branches leading to breakage during windstorms.",
            prevention = "Inspect trunks during pruning cycles and keep tree bark free of unnecessary mechanical wounds.",
            culturalManagement = "Prune and destroy heavily tunneled dead branches; clear frass holes mechanically where reachable.",
            ipmGuidance = "Routine trunk scouting and sanitary removal of damaged limbs reduce population buildup.",
            referenceSources = "ATI / DA Field Scouting Guides",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_mealybug",
            commonName = "Mealybugs",
            scientificName = "Planococcus spp.",
            category = "Insect",
            description = "Soft-bodied white waxy insects clustering on pod peduncles, flower cushions, and tender shoots.",
            symptoms = "Cottony white masses accompanied by sticky honeydew and black sooty mold.",
            visibleDamage = "Weakened shoots, stressed young pods, and reduced photosynthesis when sooty mold builds up.",
            prevention = "Control excessive dust and monitor ant-tending behavior closely.",
            culturalManagement = "Prune heavily infested shoots and gently wash or brush localized colonies on young trees.",
            ipmGuidance = "Encourage beneficial insects such as ladybird beetles and lacewings; verify any input with local extension technicians.",
            referenceSources = "ATI / General Cacao IPM Guidance",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_scale",
            commonName = "Scale Insects",
            scientificName = "Coccidae / Diaspididae",
            category = "Insect",
            description = "Small armored or soft sap-feeders anchored along stems, leaf veins, and pod surfaces.",
            symptoms = "Small raised brown, tan, or waxy bumps on bark and leaves; occasional sooty mold.",
            visibleDamage = "Localized chlorosis and reduced twig vigor during prolonged dry spells.",
            prevention = "Avoid water stress through mulching and proper shade density.",
            culturalManagement = "Remove severely encrusted twigs and foster natural parasitoids.",
            ipmGuidance = "Field scouting and canopy health maintenance before considering approved horticultural interventions.",
            referenceSources = "General Tropical Agronomy IPM Summaries",
            reviewDate = "2026-01",
            editorialNote = "Requires editorial review with local municipal agriculture office for region-specific advisories."
        ),
        PestReferenceEntity(
            id = "pest_aphid",
            commonName = "Aphids",
            scientificName = "Toxoptera aurantii",
            category = "Insect",
            description = "Tiny dark sap-sucking insects clustering on young succulent cacao flushes and flower buds.",
            symptoms = "Curling or distorted young leaves covered in glossy honeydew.",
            visibleDamage = "Stunted flush growth on seedlings and newly grafted trees.",
            prevention = "Inspect nurseries weekly and isolate new seedlings before transplanting.",
            culturalManagement = "Pinch off heavily curled tip clusters; preserve syrphid larvae and ladybugs.",
            ipmGuidance = "Biological balance typically keeps light aphid populations in check in mature stands.",
            referenceSources = "ATI Nursery Management Summaries",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_termite",
            commonName = "Termites",
            scientificName = "Isoptera spp.",
            category = "Insect",
            description = "Social wood-feeding insects that often attack weakened trunks, roots, or decaying wood near trees.",
            symptoms = "Mud shelter tubes climbing up the trunk base and flaky hollowed dead bark.",
            visibleDamage = "Weakened collar tissue and toppling of heavily compromised older trees.",
            prevention = "Avoid piling rotting timber against living trunks; protect pruning cuts cleanly.",
            culturalManagement = "Remove earthen tunnels manually during dry inspections and improve overall tree vigor.",
            ipmGuidance = "Focus on sanitation of deadwood and keeping living trees healthy; verify approved barrier guidance officially.",
            referenceSources = "General Plantation Sanitation Guides",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_rat",
            commonName = "Rats (Rodents)",
            scientificName = "Rattus spp.",
            category = "Vertebrate",
            description = "Nocturnal rodents that gnaw open maturing cacao pods to consume sweet mucilage surrounding beans.",
            symptoms = "Large jagged holes chewed near the pod tip or side with scattered husked beans on the ground.",
            visibleDamage = "Direct pod loss and rapid secondary fungal rot in opened pods.",
            prevention = "Keep farm borders and weed mats trimmed to reduce nesting cover; harvest ripe pods promptly.",
            culturalManagement = "Practice regular field sanitation, avoid leaving ripe fallen pods, and use mechanical traps where appropriate.",
            ipmGuidance = "Consistent habitat sanitation and timely harvesting are the most effective non-chemical defenses.",
            referenceSources = "DA / ATI Smallholder Vertebrate Pest Management",
            reviewDate = "2026-01"
        ),
        PestReferenceEntity(
            id = "pest_squirrel",
            commonName = "Squirrels",
            scientificName = "Sciuridae spp.",
            category = "Vertebrate",
            description = "Daytime arboreal rodents feeding on ripe pods, particularly along forested or dense canopy edges.",
            symptoms = "Cleanly chewed oval openings high on canopy pods during daylight hours.",
            visibleDamage = "Bean loss and spoiled pods left hanging on upper limbs.",
            prevention = "Harvest mature pods on schedule so fragrant overripe pods do not attract wildlife.",
            culturalManagement = "Manage connecting tree canopies near farm perimeters and maintain clean harvest intervals.",
            ipmGuidance = "Prioritize habitat and harvest-timing management in accordance with local wildlife rules.",
            referenceSources = "General Agroforestry Reference Summaries",
            reviewDate = "2026-01",
            editorialNote = "Check local wildlife ordinances before applying any deterrent or control method."
        ),
        PestReferenceEntity(
            id = "pest_other",
            commonName = "Canker & Pod Stress Disorders",
            scientificName = "Phytophthora / Environmental",
            category = "Disease",
            description = "Bark cankers or physiological pod cherelle wilt linked to poor drainage, sun scorch, or nutrient imbalance.",
            symptoms = "Dark reddish oozing patches on trunk bark or shriveled small immature pods (cherelles).",
            visibleDamage = "Bark cracking, reduced pod set, and weakened fruiting cushions.",
            prevention = "Maintain balanced shade, soil organic matter, and unobstructed surface drainage channels.",
            culturalManagement = "Track recurring affected trees by zone and inspect soil pH and organic matter annually.",
            ipmGuidance = "Pair sanitation with balanced nutrition and drainage audits; consult local agronomists for persistent bark lesions.",
            referenceSources = "DOST-PCAARRD / DA Field Advisory Summaries",
            reviewDate = "2026-01",
            editorialNote = "Image observations never constitute a confirmed laboratory diagnosis."
        )
    )

    fun defaultKnowledgeArticles(): List<KnowledgeArticleEntity> = listOf(
        article("k01", "1. Introduction to cacao farming", "Cacao Farming Fundamentals", "Botany, ideal tropical climate, and smallholder farm planning basics.", "Cacao (Theobroma cacao) thrives in warm, humid tropical zones typically between 20°N and 20°S latitude, with annual rainfall around 1,500–2,500 mm and elevations generally below 600–800 meters. Consistent weekly field observation—monitoring flowering, pod development, canopy health, and cash flow—forms the backbone of resilient cacao agribusiness.", "DA / ATI Cacao Production Guide"),
        article("k02", "2. Cacao varieties", "Selecting Productive Clones", "Overview of UF18, BR25, CCN51, W10, and mixed-clone pollination.", "In Philippine orchards, NSIC-registered clones such as UF18 and BR25 are widely planted alongside high-yielding CCN51 and complementary selections like W10, MO2, PG610, and EM lines. Planting at least two to three compatible clones within a zone improves cross-pollination and buffers yield risk against seasonal stress.", "DA / NSIC / DOST-PCAARRD"),
        article("k03", "3. Seedling production", "Raising Vigorous Grafted Seedlings", "Nursery shade, potting media, watering, and hardening off.", "Healthy planting material determines orchard performance for 20+ years. Use well-drained loamy soil blended with aged compost in perforated polybags under 50–75% nursery shade. Perform grafting with clean scions from verified mother trees, protect shoots from excess rain, and gradually harden seedlings before field transplanting.", "ATI Nursery Management Manual"),
        article("k04", "4. Farm establishment", "Site Preparation & Transplanting", "Clearing, holing, windbreaks, and rainy-season establishment.", "Select deep, fertile, well-drained soils with pH ideally between 5.5 and 6.5. Dig planting holes ahead of the rainy season, blend topsoil with decomposed organic matter, and establish temporary shade (such as banana) 4–6 months prior to transplanting cacao seedlings to shield young leaves from scorching sun.", "DA Cacao Establishment Guide"),
        article("k05", "5. Planting systems", "Spacing & Layout Options", "Square, rectangular, and hedgerow density calculations.", "Standard monocrop spacing is commonly 3m × 3m (~1,111 trees/ha), while intensive setups may use 3m × 2.5m (~1,333 trees/ha). Under mature coconut stands, double-row or wider alley layouts preserve sunlight for both crops. Always use the Planting Density calculator before ordering seedlings.", "DOST-PCAARRD Cacao TechnoGuide"),
        article("k06", "6. Cacao and coconut intercropping", "Maximizing Land Under Coconut", "Dual-income agroforestry principles for coconut farmers.", "Cacao pairs naturally with mature coconut palms (typically 8–10m tall) which provide partial dappled shade. Space cacao trees carefully away from coconut root zones and harvest lanes to allow nut collection. Track coconut income separately under Intercropping Income to evaluate whole-farm profitability.", "PCA / DA Intercropping Guidelines"),
        article("k07", "7. Shade management", "Balancing Light & Humidity", "Temporary vs permanent shade ratios from seedling to maturity.", "Young cacao needs 50–70% shade during its first two years, transitioning to roughly 25–35% filtered shade once the mature canopy closes. Too much shade suppresses flowering and invites Black Pod Rot; too little shade causes leaf scorch and soil drying. Prune shade trees before rainy seasons.", "ATI / DOST-PCAARRD"),
        article("k08", "8. Soil management", "Soil Health & pH Basics", "Sampling techniques, drainage, and organic mulching.", "Collect composite soil samples across each distinct farm zone before planning nutrient budgets. Ideal cacao soils are slightly acidic (pH 5.5–6.5) with rich organic matter and zero standing water. Retain pruned leaf litter and composted pod husks inside the orchard perimeter to nourish roots naturally.", "DA / BSWM Soil Testing Basics"),
        article("k09", "9. Nutrient management", "Balanced Fertilization Planning", "Matching organic and inorganic inputs to soil test results.", "Apply fertilizers based on verified soil analysis and local agricultural recommendations rather than guesswork. Split annual applications during periods with adequate soil moisture, placing inputs near the drip line rather than directly against the trunk. Always track remaining bags accurately to control costs.", "BSWM / DOST-PCAARRD (Verify local rates)", true),
        article("k10", "10. Pruning", "Formative, Maintenance & Sanitary Pruning", "Shaping strong canopies for airflow and easy harvesting.", "Formative pruning creates a single sturdy main stem branching cleanly around 1.2–1.5 m high. Maintenance pruning removes low hanging limbs, water sprouts (chupons), and crossing inward branches to let dappled light hit inner fruiting cushions. Always sanitize blades between diseased trees.", "DA / ATI Pruning Guide"),
        article("k11", "11. Farm rehabilitation", "Restoring Old or Unproductive Trees", "Side grafting, chupon grafting, and gap replanting.", "Rather than clearing entire aging orchards, selective rehabilitation lets farmers renew unproductive trees while keeping income flowing. Healthy basal chupons can be budded or side-grafted with superior clones like UF18 or BR25. Track rehabilitation costs and expected payback carefully in Calculator 20.", "DOST-PCAARRD Rehabilitation Guide"),
        article("k12", "12. Pest management", "Integrated Pest Scouting", "Weekly monitoring routines and non-chemical prevention.", "Effective pest management starts with scheduled weekly scouting rather than reactive spraying. Record inspected trees, affected pods, and severity percentages per zone. Prioritize clean harvesting, airflow pruning, and habitat sanitation. Always verify product labels through official agricultural extension offices.", "DA / BPI IPM Guidelines"),
        article("k13", "13. Disease management", "Preventing Fungal & Vascular Issues", "Sanitation, drainage, and early pruning discipline.", "Fungal pod rots and vascular diseases spread fastest in stagnant moisture and dense unpruned canopies. Keep drainage ditches clear, pick diseased pods promptly, and disinfect tools with safe sanitizers when working near symptomatic branches. Remember: visual photos alone are never confirmed lab diagnoses.", "BPI / DOST-PCAARRD Disease Guide"),
        article("k14", "14. Harvesting", "Harvesting at Peak Ripeness", "Recognizing mature pods and protecting flower cushions.", "Harvest pods only when fully ripe—yellow/orange for most golden pods and reddish-orange shifts for purple-skinned clones. Use sharp knives or secateurs to cut cleanly close to the pod stalk without tearing the trunk cushion. Break pods promptly and extract wet beans without mixing diseased or germinated seeds.", "ATI Postharvest Primer"),
        article("k15", "15. Fermentation", "Box & Tray Fermentation Basics", "Temperature rise, turning schedule, and bean aroma development.", "Fermentation develops classic chocolate flavor precursors and reduces bitterness. Place drained wet beans into slotted wooden boxes or trays covered with banana leaves and burlap sacks. Typically lasting 5–7 days, turn the mass every 48 hours so heat (reaching ~45–50°C) and oxygen distribute evenly across the batch.", "DOST-PCAARRD Fermentation Protocol"),
        article("k16", "16. Drying", "Sun & Solar Drying Best Practices", "Achieving safe 6.5–7.5% moisture without mold or smoke.", "Spread fermented beans in thin layers (3–5 cm) on raised drying beds or solar dryers, stirring frequently for uniform airflow. Protect beans immediately from rain and evening dew. Properly dried beans snap crisply between fingers, have deep brown cracked nibs, and generally target 6.5–7.5% moisture for safe storage.", "ATI / DA Postharvest Standards"),
        article("k17", "17. Storage", "Protecting Dried Beans from Moisture & Pests", "Jute bags, pallets, ventilation, and odor separation.", "Store completely cooled dried beans in clean food-grade jute sacks placed on raised wooden pallets at least 15 cm off the floor and away from walls. Never store cacao near fuel, fertilizers, soap, or strong spices because cocoa butter absorbs foreign odors easily. Monitor warehouse humidity routinely.", "PNS Cacao Bean Storage Practices"),
        article("k18", "18. Quality grading", "Cut Test & Grading Essentials", "Evaluating slaty, moldy, purple, and well-fermented beans.", "Perform a simple cut test on a sample of 100 dried beans by slicing lengthwise. Well-fermented beans show fissured, rich brown interiors with pleasant aroma. Watch for defects: moldy beans, insect-damaged beans, germinated beans, slaty (unfermented gray), and flat beans. Record grade clearly on every drying batch.", "Philippine National Standard (PNS) Cacao"),
        article("k19", "19. Tablea production", "Small-Scale Tablea Processing", "Roasting, winnowing, grinding, and molding pure cacao liquor.", "Traditional Philippine tablea transforms clean, properly fermented dried beans into pure roasted cacao tablets. Key steps include sorting, uniform roasting, cracking/winnowing husks from nibs, fine grinding into cocoa liquor, tempering/molding, and hygienic packaging. Use Calculator 17 to include energy, packaging, and labor in unit pricing.", "DTI / DOST Tablea Processing Guide"),
        article("k20", "20. Chocolate production", "Bean-to-Bar Formulation Basics", "Balancing cacao liquor, cocoa butter, milk powder, and sugar.", "Dark and milk chocolate formulations hinge on target cacao percentage and smooth particle refining. Track batch weight, conch/grinding electricity, losses during winnowing, and packaging costs carefully. Use Calculator 16 to blend two cacao-percentage ingredients accurately to reach your target recipe.", "DOST-ITDI / Artisan Cacao References", true),
        article("k21", "21. Farm entrepreneurship", "Record-Keeping & Profitability", "Separating cash flow, operating costs, and capital expenses.", "Strong agricultural businesses treat every hectare as an enterprise. Always separate capital investments (like building a solar dryer) from monthly operating expenses (like harvest labor). Monitor unit production cost per kilogram, break-even selling price, and buyer receivables weekly to avoid cash crunches.", "ATI Farm Business School"),
        article("k22", "22. Climate resilience", "Adapting Orchards to Extreme Weather", "Drought mulching, drainage buffers, and shade resilience.", "With shifting dry spells and intense typhoons, resilient cacao farms rely on deep organic mulch to preserve soil moisture, diversified intercrops for stable household cash flow, windbreak perimeter trees, and rapid post-storm sanitation to prevent outbreaks of pod rot and stem damage.", "DA Climate-Resilient Agriculture Guide")
    )

    private fun article(
        id: String,
        category: String,
        title: String,
        summary: String,
        content: String,
        source: String,
        needsReview: Boolean = false
    ) = KnowledgeArticleEntity(
        id = id,
        category = category,
        title = title,
        summary = summary,
        content = content,
        sourceReference = source,
        reviewDate = "2026-01",
        requiresEditorialReview = needsReview
    )

    data class DemoBundle(
        val farm: FarmEntity,
        val zones: List<FarmZoneEntity>,
        val trees: List<TreeRecordEntity>,
        val harvests: List<HarvestEntity>,
        val pests: List<PestRecordEntity>,
        val fertilizers: List<FertilizerProductEntity>,
        val fertilizerLogs: List<FertilizerLogEntity>,
        val fermentations: List<FermentationBatchEntity>,
        val dryings: List<DryingBatchEntity>,
        val inventory: List<InventoryItemEntity>,
        val buyers: List<BuyerEntity>,
        val sales: List<SaleEntity>,
        val transactions: List<TransactionEntity>,
        val workers: List<WorkerEntity>,
        val attendance: List<AttendanceEntity>,
        val tasks: List<FarmTaskEntity>
    )

    fun buildDemoBundle(): DemoBundle {
        val now = System.currentTimeMillis()
        fun daysAgo(days: Int): Long = now - days * 86_400_000L
        fun daysAhead(days: Int): Long = now + days * 86_400_000L
        fun monthsAgo(m: Int): Long = Calendar.getInstance().apply {
            add(Calendar.MONTH, -m)
            set(Calendar.DAY_OF_MONTH, 15)
        }.timeInMillis

        val farmId = "demo_farm_01"
        val farm = FarmEntity(
            id = farmId,
            name = "Demo Cacao Integrated Farm",
            ownerName = "Mateo Dela Cruz (Demo)",
            address = "Sitio Maligaya, Brgy. San Isidro",
            municipality = "Calinan",
            province = "Davao del Sur",
            country = "Philippines",
            totalAreaHa = 2.0,
            cultivatedAreaHa = 1.85,
            establishedDateMillis = daysAgo(1800),
            description = "Sample 2-hectare coconut-cacao integrated farm demonstrating offline tracking across zones, harvests, postharvest, and finances.",
            irrigationAvailable = true,
            soilType = "Clay Loam",
            elevationMeters = 320.0,
            intercroppingInfo = "Coconut palms (10m x 10m) with border bananas & Gliricidia shade",
            isDemo = true
        )

        val zones = listOf(
            FarmZoneEntity("demo_z1", farmId, "Zone A – North Slope", 0.75, "3m x 3m", daysAgo(1600), "UF18", 450, 390, 50, 10, 20, 35, 65, "Primary mature bearing stand under coconut.", isDemo = true),
            FarmZoneEntity("demo_z2", farmId, "Zone B – East Terrace", 0.70, "3m x 3m", daysAgo(1400), "CCN51", 430, 360, 62, 8, 15, 30, 58, "High-yielding clone; weekly pod scouting.", isDemo = true),
            FarmZoneEntity("demo_z3", farmId, "Zone C – Creek Flat", 0.55, "3m x 2.5m", daysAgo(900), "BR25", 320, 230, 82, 8, 10, 22, 40, "Younger expansion block with drainage ditch.", isDemo = true)
        )

        val trees = listOf(
            TreeRecordEntity("demo_t1", farmId, "demo_z1", "GRP-A-UF18", true, 390, "UF18", daysAgo(1600), "Grafted", "Healthy", "Bearing", null, 6, 1.4, null, "Mature bearing group", isDemo = true),
            TreeRecordEntity("demo_t2", farmId, "demo_z1", "GRP-A-YOUNG", true, 50, "UF18", daysAgo(500), "Grafted", "Healthy", "Non-bearing", null, 4, 0.0, null, "Gap replants", isDemo = true),
            TreeRecordEntity("demo_t3", farmId, "demo_z2", "GRP-B-CCN51", true, 360, "CCN51", daysAgo(1400), "Grafted", "Healthy", "Bearing", null, 8, 1.7, null, "Top yield block", isDemo = true),
            TreeRecordEntity("demo_t4", farmId, "demo_z2", "GRP-B-YOUNG", true, 62, "CCN51", daysAgo(450), "Grafted", "Healthy", "Non-bearing", null, 0, 0.0, null, "New rows", isDemo = true),
            TreeRecordEntity("demo_t5", farmId, "demo_z3", "GRP-C-BR25", true, 230, "BR25", daysAgo(900), "Grafted", "Healthy", "Bearing", null, 4, 1.2, null, "Good canopy shape", isDemo = true),
            TreeRecordEntity("demo_t6", farmId, "demo_z3", "GRP-C-YOUNG", true, 82, "BR25", daysAgo(300), "Grafted", "Stressed", "Non-bearing", null, 4, 0.0, null, "Monitor dry spell watering", isDemo = true)
        )

        val harvests = listOf(
            HarvestEntity("demo_h1", "HV-2026-001", farmId, "demo_z1", "UF18", monthsAgo(5), 210, 1450, 1340, 80, 30, 185.0, 185.0, 180000, 45000, "Ramon, Elena", null, "Good ripeness", true),
            HarvestEntity("demo_h2", "HV-2026-002", farmId, "demo_z2", "CCN51", monthsAgo(4), 240, 1680, 1550, 95, 35, 224.0, 224.0, 210000, 50000, "Ramon, Carlo", null, "Peak mid-year cycle", true),
            HarvestEntity("demo_h3", "HV-2026-003", farmId, "demo_z3", "BR25", monthsAgo(3), 180, 1120, 1020, 75, 25, 142.0, 142.0, 150000, 40000, "Elena, Carlo", null, "Clean pod separation", true),
            HarvestEntity("demo_h4", "HV-2026-004", farmId, "demo_z1", "UF18", monthsAgo(2), 230, 1590, 1465, 90, 35, 206.0, 206.0, 195000, 48000, "Ramon, Elena", null, "Consistent pod size", true),
            HarvestEntity("demo_h5", "HV-2026-005", farmId, "demo_z2", "CCN51", monthsAgo(1), 255, 1820, 1690, 92, 38, 248.0, 248.0, 225000, 52000, "Ramon, Carlo", null, "Strong wet bean recovery", true),
            HarvestEntity("demo_h6", "HV-2026-006", farmId, "demo_z1", "UF18", daysAgo(6), 240, 1640, 1510, 96, 34, 218.0, 120.0, 200000, 46000, "Ramon, Elena, Carlo", null, "98 kg ready for allocation", true)
        )

        val pests = listOf(
            PestRecordEntity("demo_p1", farmId, "demo_z2", "Cacao Pod Borer (CPB)", daysAgo(52), 120, 14, 480, 52, "Moderate", "Sanitary harvesting & buried damaged husks", "", daysAgo(25), 35000, "Monitoring", null, "Reduced after pruning", true),
            PestRecordEntity("demo_p2", farmId, "demo_z3", "Black Pod Rot", daysAgo(24), 95, 8, 320, 26, "Low", "Removed affected pods & cleared creek drain", "", daysAhead(5), 18000, "Monitoring", null, "Check after heavy rain", true),
            PestRecordEntity("demo_p3", farmId, "demo_z1", "Cacao Mirid Bugs", daysAgo(8), 100, 5, 350, 18, "Low", "Spot scouting & shade thinning scheduled", "", daysAhead(7), 0, "Open", null, "Minor edge feeding", true)
        )

        val fertilizers = listOf(
            FertilizerProductEntity("demo_f1", "Vermicompost Organic", "Organic", "Organic", "2-1-2", "Local Agri Coop", daysAgo(90), 500.0, 320.0, 1200, 600000, true),
            FertilizerProductEntity("demo_f2", "Complete 14-14-14", "Granular", "Inorganic", "14-14-14", "Davao Farm Supply", daysAgo(60), 200.0, 110.0, 3800, 760000, true)
        )

        val fertilizerLogs = listOf(
            FertilizerLogEntity("demo_fl1", farmId, "demo_z1", "demo_f1", "Vermicompost Organic", daysAgo(45), 360, 500.0, 180.0, 216000, "Ramon", daysAhead(45), "Ring-applied around drip line", true),
            FertilizerLogEntity("demo_fl2", farmId, "demo_z2", "demo_f2", "Complete 14-14-14", daysAgo(28), 360, 250.0, 90.0, 342000, "Carlo", daysAhead(62), "Soil-moist application", true)
        )

        val fermentations = listOf(
            FermentationBatchEntity("demo_fb1", farmId, "FERM-2026-014", "demo_h5", 248.0, daysAgo(26), "Wooden Box", "Box A (3-tier)", "Every 48 hours", daysAgo(20), 212.0, "Sweet fruity aroma, peak 48.5°C", 45000, 25000, "Completed", true, null, true),
            FermentationBatchEntity("demo_fb2", farmId, "FERM-2026-015", "demo_h6", 120.0, daysAgo(3), "Wooden Box", "Box B (2-tier)", "Every 48 hours", null, 0.0, "Turn #1 done, healthy heat rise", 25000, 12000, "Fermenting", false, null, true)
        )

        val dryings = listOf(
            DryingBatchEntity("demo_db1", farmId, "DRY-2026-014", "demo_fb1", "Solar Dryer", daysAgo(20), daysAgo(13), 212.0, 82.5, 6.9, "Grade A", 38000, "Completed", true, "Crisp snap, ~90% brown cut test", true)
        )

        val inventory = listOf(
            InventoryItemEntity("demo_inv1", farmId, "Dried Cacao Beans (Grade A)", "Dried cacao beans", "DRY-2026-014", 168.5, "kg", 18500, "Main Bodega", "Grade A", 40.0, true),
            InventoryItemEntity("demo_inv2", farmId, "Wet Cacao Beans (Unallocated)", "Wet cacao beans", "HV-2026-006", 98.0, "kg", 6200, "Fermentary Shed", "Standard", 20.0, true),
            InventoryItemEntity("demo_inv3", farmId, "Grafted UF18 Seedlings", "Cacao seedlings", "NUR-2026-A", 85.0, "pcs", 4500, "Nursery Bay 1", "Certified", 20.0, true),
            InventoryItemEntity("demo_inv4", farmId, "Artisan Tablea (250g packs)", "Tablea", "TAB-2026-04", 44.0, "packs", 9500, "Pack Room", "Premium", 10.0, true),
            InventoryItemEntity("demo_inv5", farmId, "Harvesting Jute Sacks", "Farm supplies", "SUP-SACK", 36.0, "pcs", 4800, "Main Bodega", "Standard", 15.0, true)
        )

        val buyers = listOf(
            BuyerEntity("demo_b1", "Mindanao Cacao Roasters", "MCR Trading Corp.", "0917-555-0142", "Toril, Davao City", "Buys Grade A fermented dry beans monthly", true),
            BuyerEntity("demo_b2", "San Isidro Farmers Coop", "SIFMPC", "0928-555-0198", "Calinan Public Market", "Accepts wet beans and Grade A/B dry beans", true)
        )

        val sales = listOf(
            SaleEntity("demo_s1", "SL-2026-011", farmId, "demo_b1", "Mindanao Cacao Roasters", "demo_inv1", "Dried Cacao Beans (Grade A)", "DRY-2026-012", 140.0, "kg", 29500, 0, 4130000, 4130000, "Bank Transfer", "Paid", daysAgo(15), "Smooth delivery", true),
            SaleEntity("demo_s2", "SL-2026-012", farmId, "demo_b2", "San Isidro Farmers Coop", "demo_inv4", "Artisan Tablea (250g packs)", "TAB-2026-04", 28.0, "packs", 18500, 10000, 508000, 350000, "Cash", "Partial", daysAgo(5), "Balance due next week", true)
        )

        val transactions = listOf(
            TransactionEntity("demo_tx1", farmId, "demo_z1", "INCOME", "Dry cacao bean sales", 4130000, "SL-2026-011 • Mindanao Cacao Roasters", "Bank Transfer", false, true, "SALE", "demo_s1", null, "", daysAgo(15), true),
            TransactionEntity("demo_tx2", farmId, "demo_z2", "INCOME", "Dry cacao bean sales", 3620000, "Previous month batch DRY-2026-011", "Cash", false, true, "MANUAL", "", null, "", monthsAgo(1), true),
            TransactionEntity("demo_tx3", farmId, "demo_z1", "INCOME", "Coconut sales", 950000, "Intercropped coconut copra harvest", "Cash", false, true, "MANUAL", "", null, "", daysAgo(20), true),
            TransactionEntity("demo_tx4", farmId, "", "INCOME", "Tablea sales", 350000, "Partial payment SL-2026-012", "Cash", false, true, "SALE", "demo_s2", null, "", daysAgo(5), true),
            TransactionEntity("demo_tx5", farmId, "demo_z1", "EXPENSE", "Labor", 1180000, "Monthly harvesting & pruning crew", "Cash", false, true, "MANUAL", "", null, "", daysAgo(14), true),
            TransactionEntity("demo_tx6", farmId, "demo_z2", "EXPENSE", "Fertilizers", 558000, "Vermicompost & Complete 14-14-14", "Cash", false, true, "MANUAL", "", null, "", daysAgo(28), true),
            TransactionEntity("demo_tx7", farmId, "", "EXPENSE", "Transportation", 195000, "Bean delivery to Davao buyer", "Cash", false, true, "MANUAL", "", null, "", daysAgo(15), true),
            TransactionEntity("demo_tx8", farmId, "", "EXPENSE", "Equipment", 840000, "Solar dryer plastic sheeting upgrade", "Cash", true, true, "MANUAL", "", null, "Capital expenditure", daysAgo(40), true),
            TransactionEntity("demo_tx9", farmId, "", "INCOME", "Dry cacao bean sales", 3180000, "Dry bean batch DRY-2026-009", "Cash", false, true, "MANUAL", "", null, "", monthsAgo(2), true),
            TransactionEntity("demo_tx10", farmId, "", "EXPENSE", "Labor", 980000, "Farm crew payroll", "Cash", false, true, "MANUAL", "", null, "", monthsAgo(2), true),
            TransactionEntity("demo_tx11", farmId, "", "EXPENSE", "Pest management", 35000, "Sanitation tools & traps", "Cash", false, true, "MANUAL", "", null, "", monthsAgo(1), true),
            TransactionEntity("demo_tx12", farmId, "", "INCOME", "Dry cacao bean sales", 2850000, "Dry bean batch DRY-2026-008", "Cash", false, true, "MANUAL", "", null, "", monthsAgo(3), true),
            TransactionEntity("demo_tx13", farmId, "", "EXPENSE", "Labor", 940000, "Harvest & sorting labor", "Cash", false, true, "MANUAL", "", null, "", monthsAgo(3), true)
        )

        val workers = listOf(
            WorkerEntity("demo_w1", "WK-001", farmId, "Ramon Santos", "0919-555-0101", "Brgy. San Isidro", "Daily", 50000, 6500, daysAgo(900), true, true),
            WorkerEntity("demo_w2", "WK-002", farmId, "Elena Mendoza", "0920-555-0102", "Brgy. San Isidro", "Daily", 50000, 6500, daysAgo(700), true, true),
            WorkerEntity("demo_w3", "WK-003", farmId, "Carlo Reyes", "0921-555-0103", "Sitio Maligaya", "Hourly", 45000, 6000, daysAgo(400), true, true)
        )

        val attendance = listOf(
            AttendanceEntity("demo_at1", "demo_w1", "Ramon Santos", farmId, daysAgo(1), 8.0, 1.0, "Box B turning & pruning", "Present", true),
            AttendanceEntity("demo_at2", "demo_w2", "Elena Mendoza", farmId, daysAgo(1), 8.0, 0.0, "Pod sorting & nursery watering", "Present", true),
            AttendanceEntity("demo_at3", "demo_w3", "Carlo Reyes", farmId, daysAgo(2), 4.0, 0.0, "Drainage clearing Zone C", "Half-day", true)
        )

        val tasks = listOf(
            FarmTaskEntity("demo_tk1", farmId, "demo_z1", "Turn Fermentation Box B (48h)", "Fermentation", "Check core temperature and cover neatly with banana leaves.", "Ramon Santos", now, daysAhead(0), "High", "None", true, false, null, true),
            FarmTaskEntity("demo_tk2", farmId, "demo_z3", "Follow-up Black Pod Inspection", "Pest Inspection", "Inspect 60 trees near creek flat after rains.", "Elena Mendoza", now, daysAhead(2), "High", "Weekly", true, false, null, true),
            FarmTaskEntity("demo_tk3", farmId, "demo_z2", "Maintenance Pruning – East Terrace", "Pruning", "Remove water sprouts and open center canopy.", "Carlo Reyes", now, daysAhead(5), "Medium", "Monthly", false, false, null, true),
            FarmTaskEntity("demo_tk4", farmId, "", "Collect Partial Payment SL-2026-012", "Payroll", "Follow up balance with San Isidro Farmers Coop.", "Mateo Dela Cruz", now, daysAhead(4), "Medium", "None", false, false, null, true)
        )

        return DemoBundle(farm, zones, trees, harvests, pests, fertilizers, fertilizerLogs, fermentations, dryings, inventory, buyers, sales, transactions, workers, attendance, tasks)
    }
}
