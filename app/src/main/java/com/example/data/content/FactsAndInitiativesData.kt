package com.example.data.content

enum class FactStatus(val label: String) {
    VERIFIED_ACHIEVEMENT("Verified Achievement"),
    ANNOUNCED_TARGET("Announced Target"),
    PROJECTION("Projection"),
    PROPOSED_IDEA("Proposed Idea")
}

data class FactStatisticItem(
    val id: String,
    val sector: String,
    val title: String,
    val metricHighlight: String,
    val details: String,
    val status: FactStatus,
    val source: String,
    val publicationDate: String,
    val lastUpdatedDate: String
)

data class GovernmentInitiativeItem(
    val id: String,
    val sector: String,
    val name: String,
    val ministry: String,
    val launchYear: String,
    val objective: String,
    val keyFeatures: List<String>,
    val officialPortal: String,
    val statusNote: String
)

object FactsAndInitiativesRepository {
    val sectors: List<String> = listOf(
        "All",
        "Economic Indicators",
        "Infrastructure Development",
        "Education & Literacy",
        "Healthcare Development",
        "Agriculture & Food Security",
        "Employment & Skill Development",
        "Energy Production",
        "Digital Transformation",
        "Scientific Achievements",
        "Environmental Sustainability",
        "2047 Development Targets"
    )

    val facts: List<FactStatisticItem> = listOf(
        FactStatisticItem(
            id = "f1",
            sector = "Economic Indicators",
            title = "Global Economic Standing",
            metricHighlight = "Top 5 Nominal • 3rd by PPP",
            details = "India ranks among the five largest economies globally in nominal USD GDP terms and is the third-largest economy by Purchasing Power Parity (PPP).",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "Economic Survey of India / IMF World Economic Outlook",
            publicationDate = "July 2024",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f2",
            sector = "Economic Indicators",
            title = "RBI Inflation Targeting Mandate",
            metricHighlight = "4% CPI (+/- 2% Band)",
            details = "The Reserve Bank of India's Monetary Policy Committee operates under a statutory flexible inflation targeting framework centered at 4% Consumer Price Index inflation.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "Reserve Bank of India (RBI)",
            publicationDate = "RBI Act Amendment Framework",
            lastUpdatedDate = "2025-01-15"
        ),
        FactStatisticItem(
            id = "f3",
            sector = "Economic Indicators",
            title = "Multidimensional Poverty Reduction",
            metricHighlight = "Significant Decline (2013–2023)",
            details = "NITI Aayog's discussion paper using National Multidimensional Poverty Index indicators documented substantial reductions in multidimensional poverty across health, education, and living standards.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "NITI Aayog Discussion Paper on Multidimensional Poverty",
            publicationDate = "January 2024",
            lastUpdatedDate = "2024-12-01"
        ),
        FactStatisticItem(
            id = "f4",
            sector = "Infrastructure Development",
            title = "PM GatiShakti Integrated GIS Layers",
            metricHighlight = "1,600+ Data Layers Integrated",
            details = "The PM GatiShakti National Master Plan integrates geospatial data across central ministries and states/UTs to streamline multimodal connectivity and cut project delays.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "DPIIT / Press Information Bureau (PIB)",
            publicationDate = "October 2024",
            lastUpdatedDate = "2025-01-20"
        ),
        FactStatisticItem(
            id = "f5",
            sector = "Infrastructure Development",
            title = "Indian Railways Broad-Gauge Electrification",
            metricHighlight = "Near 100% Broad Gauge",
            details = "Indian Railways rapidly expanded broad-gauge route electrification, supporting its announced goal of becoming a Net-Zero Carbon Emitter by 2030.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "Ministry of Railways / PIB",
            publicationDate = "2024-25 Rail Review",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f6",
            sector = "Infrastructure Development",
            title = "Metro Rail Network Expansion",
            metricHighlight = "20+ Cities • ~1,000 km",
            details = "Operational metro rail networks in India expanded across more than 20 cities, ranking India among the largest metro rail networks worldwide.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "Ministry of Housing and Urban Affairs (MoHUA)",
            publicationDate = "January 2025",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f7",
            sector = "Education & Literacy",
            title = "Higher Education GER Goal (NEP 2020)",
            metricHighlight = "50% GER Target by 2035",
            details = "The National Education Policy 2020 sets an explicit policy goal of raising Gross Enrolment Ratio in higher education (including vocational education) to 50% by 2035.",
            status = FactStatus.ANNOUNCED_TARGET,
            source = "Ministry of Education — NEP 2020 Policy Document",
            publicationDate = "July 2020",
            lastUpdatedDate = "2025-01-10"
        ),
        FactStatisticItem(
            id = "f8",
            sector = "Education & Literacy",
            title = "Public Education Investment Benchmark",
            metricHighlight = "6% of GDP Goal",
            details = "Both NEP 2020 and earlier national education commissions recommend progressively reaching 6% of GDP in combined Centre-State public education spending.",
            status = FactStatus.ANNOUNCED_TARGET,
            source = "Ministry of Education / Economic Survey",
            publicationDate = "July 2020",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f9",
            sector = "Education & Literacy",
            title = "Women's Representation in STEM Graduates",
            metricHighlight = "Over 40% of STEM Graduates",
            details = "AISHE and World Bank data show women represent over 40% of tertiary STEM graduates in India, among the highest ratios globally, though workplace retention remains a focus area.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "AISHE (Ministry of Education) / World Bank",
            publicationDate = "2024",
            lastUpdatedDate = "2025-01-15"
        ),
        FactStatisticItem(
            id = "f10",
            sector = "Healthcare Development",
            title = "Declining Out-of-Pocket Health Expenditure",
            metricHighlight = "Below 40% of Total Health Spend",
            details = "National Health Accounts estimates report a sustained decline in citizens' out-of-pocket expenditure share alongside increased government health spending.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "Ministry of Health & Family Welfare (NHA Estimates)",
            publicationDate = "September 2024",
            lastUpdatedDate = "2025-01-12"
        ),
        FactStatisticItem(
            id = "f11",
            sector = "Healthcare Development",
            title = "Ayushman Bharat Coverage Expansion",
            metricHighlight = "Senior Citizens 70+ Included",
            details = "Ayushman Bharat PM-JAY provides annual secondary and tertiary hospitalization coverage of ₹5 lakh per eligible family and was expanded to cover senior citizens aged 70 and above regardless of income.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "National Health Authority (NHA) / PIB",
            publicationDate = "October 2024",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f12",
            sector = "Agriculture & Food Security",
            title = "Smallholder Landholding Structure",
            metricHighlight = ">85% Small & Marginal Farms",
            details = "Over 85% of India's operational agricultural holdings are under 2 hectares, making FPO aggregation, micro-irrigation, and allied income streams critical for farmer prosperity.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "Agriculture Census, Ministry of Agriculture",
            publicationDate = "Agriculture Census Report",
            lastUpdatedDate = "2024-11-20"
        ),
        FactStatisticItem(
            id = "f13",
            sector = "Agriculture & Food Security",
            title = "Global Dairy & Millet Leadership",
            metricHighlight = "#1 Milk & Millet Producer",
            details = "India ranks as the world's largest producer of milk and a leading global producer of millets (Shree Anna), pulses, and spices.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "Ministry of Agriculture & Farmers Welfare / FAO",
            publicationDate = "2024",
            lastUpdatedDate = "2025-01-18"
        ),
        FactStatisticItem(
            id = "f14",
            sector = "Employment & Skill Development",
            title = "Recognized Startup Ecosystem Scale",
            metricHighlight = "1.4+ Lakh DPIIT Startups",
            details = "India has grown into one of the world's top three startup ecosystems, with nearly half of DPIIT-recognized startups emerging from Tier-2 and Tier-3 cities.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "DPIIT Startup India / PIB",
            publicationDate = "2024-25 Review",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f15",
            sector = "Employment & Skill Development",
            title = "Demographic Dividend Window",
            metricHighlight = "Youth Median Age Under 30",
            details = "India's working-age share is projected to remain highly favourable through the 2030s and early 2040s before gradual demographic aging accelerates post-2047.",
            status = FactStatus.PROJECTION,
            source = "UN World Population Prospects / Economic Survey",
            publicationDate = "2024",
            lastUpdatedDate = "2025-01-10"
        ),
        FactStatisticItem(
            id = "f16",
            sector = "Energy Production",
            title = "Non-Fossil Electricity Capacity Goal",
            metricHighlight = "500 GW Target by 2030",
            details = "Under India's Panchamrit pledges, India aims to achieve 500 GW of non-fossil electricity generation capacity and ~50% cumulative electric power capacity from non-fossil sources by 2030.",
            status = FactStatus.ANNOUNCED_TARGET,
            source = "Ministry of New & Renewable Energy (MNRE) / UNFCCC NDC",
            publicationDate = "COP26 & Updated NDC",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f17",
            sector = "Energy Production",
            title = "National Green Hydrogen Target",
            metricHighlight = "5 MMT/Year by 2030",
            details = "The National Green Hydrogen Mission targets developing at least 5 Million Metric Tonnes per annum of green hydrogen production capacity by 2030.",
            status = FactStatus.ANNOUNCED_TARGET,
            source = "MNRE / PIB",
            publicationDate = "January 2023",
            lastUpdatedDate = "2025-01-15"
        ),
        FactStatisticItem(
            id = "f18",
            sector = "Digital Transformation",
            title = "UPI Real-Time Payment Leadership",
            metricHighlight = "15+ Billion Monthly Txns",
            details = "Unified Payments Interface (UPI) leads global real-time digital payment volumes, empowering street vendors, MSMEs, and cross-border payment linkages.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "NPCI / Reserve Bank of India",
            publicationDate = "2024-25 Monthly Bulletins",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f19",
            sector = "Digital Transformation",
            title = "IndiaAI Sovereign Compute Initiative",
            metricHighlight = "10,000+ GPU Compute Mission",
            details = "The IndiaAI Mission supports shared high-performance AI compute infrastructure, AIKosh non-personal datasets, and indigenous multilingual foundation models.",
            status = FactStatus.ANNOUNCED_TARGET,
            source = "Ministry of Electronics & IT (MeitY) / PIB",
            publicationDate = "March 2024",
            lastUpdatedDate = "2025-01-30"
        ),
        FactStatisticItem(
            id = "f20",
            sector = "Scientific Achievements",
            title = "Chandrayaan-3 Lunar South Pole Landing",
            metricHighlight = "First Nation Near Lunar South Pole",
            details = "On August 23, 2023, ISRO's Chandrayaan-3 achieved a historic soft landing near the Moon's south polar region; August 23 is celebrated as National Space Day.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "ISRO / Department of Space",
            publicationDate = "August 2023",
            lastUpdatedDate = "2025-01-10"
        ),
        FactStatisticItem(
            id = "f21",
            sector = "Scientific Achievements",
            title = "Bharatiya Antariksh Station & Lunar Human Mission",
            metricHighlight = "BAS 2035 • Moon Mission 2040",
            details = "India's long-term space roadmap targets establishing the Bharatiya Antariksh Station by 2035 and landing an Indian astronaut on the Moon by 2040.",
            status = FactStatus.ANNOUNCED_TARGET,
            source = "Department of Space / PIB",
            publicationDate = "October 2023",
            lastUpdatedDate = "2025-01-15"
        ),
        FactStatisticItem(
            id = "f22",
            sector = "Environmental Sustainability",
            title = "SDG India Index Composite Improvement",
            metricHighlight = "Score Rose 57 (2018) → 71 (2023-24)",
            details = "NITI Aayog's SDG India Index 2023-24 recorded broad-based progress across states in poverty reduction, clean energy, sanitation, and health indicators.",
            status = FactStatus.VERIFIED_ACHIEVEMENT,
            source = "NITI Aayog SDG India Index 2023-24",
            publicationDate = "July 2024",
            lastUpdatedDate = "2025-01-15"
        ),
        FactStatisticItem(
            id = "f23",
            sector = "Environmental Sustainability",
            title = "India Net-Zero Emissions Commitment",
            metricHighlight = "Net-Zero by 2070",
            details = "India committed at COP26 to reach Net-Zero greenhouse gas emissions by 2070 while cutting projected emissions intensity of GDP by 45% by 2030 from 2005 levels.",
            status = FactStatus.ANNOUNCED_TARGET,
            source = "MoEFCC / UNFCCC",
            publicationDate = "November 2021 / Updated 2022",
            lastUpdatedDate = "2025-01-15"
        ),
        FactStatisticItem(
            id = "f24",
            sector = "2047 Development Targets",
            title = "High-Income Economy Aspiration by 2047",
            metricHighlight = "Projected Multi-Trillion Scale",
            details = "NITI Aayog approach papers model sustained ~7-8%+ annual real growth over two decades to lift India into high-income status by 2047, contingent on structural reforms and productivity.",
            status = FactStatus.PROJECTION,
            source = "NITI Aayog Approach Paper / Economic Survey",
            publicationDate = "July 2024",
            lastUpdatedDate = "2025-02-01"
        ),
        FactStatisticItem(
            id = "f25",
            sector = "2047 Development Targets",
            title = "District-Level Citizen SDG & AI Advisory Compact",
            metricHighlight = "Proposed Civic Policy Model",
            details = "Economists and civic researchers propose pairing every district's 2047 roadmap with open multilingual outcome dashboards and annual youth-citizen social audits.",
            status = FactStatus.PROPOSED_IDEA,
            source = "Policy Dialogue Synthesis (Non-Official Proposal)",
            publicationDate = "2025",
            lastUpdatedDate = "2025-02-01"
        )
    )

    val initiatives: List<GovernmentInitiativeItem> = listOf(
        GovernmentInitiativeItem(
            id = "g1",
            sector = "Infrastructure Development",
            name = "PM GatiShakti National Master Plan",
            ministry = "DPIIT / Ministry of Commerce & Industry",
            launchYear = "2021",
            objective = "Synchronize multimodal infrastructure planning across 16+ ministries and states using a shared GIS platform.",
            keyFeatures = listOf(
                "Integrates roads, railways, ports, airports, telecom, and industrial parks",
                "Reduces utility overlaps and project approval delays",
                "Supports National Logistics Policy cost-reduction targets"
            ),
            officialPortal = "dpiit.gov.in",
            statusNote = "Active Nationwide"
        ),
        GovernmentInitiativeItem(
            id = "g2",
            sector = "Digital Transformation",
            name = "IndiaAI Mission & Bhashini",
            ministry = "Ministry of Electronics & Information Technology (MeitY)",
            launchYear = "2024 / 2022",
            objective = "Build sovereign AI compute, datasets (AIKosh), multilingual voice/text models, and startup innovation.",
            keyFeatures = listOf(
                "Shared GPU compute access for startups, researchers, and students",
                "Bhashini voice and translation stack across 22 Eighth Schedule languages",
                "Safe & Trusted AI governance frameworks"
            ),
            officialPortal = "indiaai.gov.in",
            statusNote = "Active Rollout"
        ),
        GovernmentInitiativeItem(
            id = "g3",
            sector = "Education & Literacy",
            name = "National Education Policy (NEP) 2020 & NIPUN Bharat",
            ministry = "Ministry of Education",
            launchYear = "2020 / 2021",
            objective = "Transform school and higher education towards critical thinking, foundational literacy, mother-tongue learning, and vocational skills.",
            keyFeatures = listOf(
                "5+3+3+4 curricular structure replacing rote memorization",
                "Academic Bank of Credits and flexible multidisciplinary degrees",
                "Universal foundational literacy and numeracy by Grade 3"
            ),
            officialPortal = "education.gov.in",
            statusNote = "Phased State Implementation"
        ),
        GovernmentInitiativeItem(
            id = "g4",
            sector = "Healthcare Development",
            name = "Ayushman Bharat (PM-JAY & ABDM)",
            ministry = "Ministry of Health & Family Welfare / NHA",
            launchYear = "2018 / 2021",
            objective = "Deliver universal health coverage via primary Ayushman Arogya Mandirs, ₹5 lakh secondary/tertiary insurance, and digital ABHA health records.",
            keyFeatures = listOf(
                "Cashless hospitalization cover including senior citizens aged 70+",
                "Over 1.7 lakh primary health wellness centres nationwide",
                "Consent-based interoperable digital health IDs (ABHA)"
            ),
            officialPortal = "nha.gov.in",
            statusNote = "Active Nationwide"
        ),
        GovernmentInitiativeItem(
            id = "g5",
            sector = "Energy Production",
            name = "National Green Hydrogen Mission & PM-Surya Ghar",
            ministry = "Ministry of New & Renewable Energy (MNRE)",
            launchYear = "2023 / 2024",
            objective = "Decarbonize heavy industry through green hydrogen while empowering 1 crore households with rooftop solar electricity.",
            keyFeatures = listOf(
                "SIGHT incentives for domestic electrolyser & green hydrogen manufacturing",
                "Direct rooftop solar subsidies for residential households",
                "Supports India's 500 GW non-fossil 2030 & 2070 Net-Zero commitments"
            ),
            officialPortal = "mnre.gov.in",
            statusNote = "Active Rollout"
        ),
        GovernmentInitiativeItem(
            id = "g6",
            sector = "Agriculture & Food Security",
            name = "Digital Agriculture Mission & 10,000 FPO Scheme",
            ministry = "Ministry of Agriculture & Farmers Welfare",
            launchYear = "2024 / 2020",
            objective = "Build Digital Public Infrastructure for farming (AgriStack) while strengthening smallholders through Farmer Producer Organizations.",
            keyFeatures = listOf(
                "Farmer ID, digital crop surveys, and soil-profile mapping",
                "Collective input purchasing, grading, and direct e-NAM sales via FPOs",
                "Supports faster PMFBY crop insurance and institutional KCC credit"
            ),
            officialPortal = "agriwelfare.gov.in",
            statusNote = "Active Rollout"
        ),
        GovernmentInitiativeItem(
            id = "g7",
            sector = "Economic Indicators",
            name = "Production Linked Incentive (PLI) & India Semiconductor Mission",
            ministry = "DPIIT / MeitY & Line Ministries",
            launchYear = "2020 / 2021",
            objective = "Scale globally competitive domestic manufacturing across 14 strategic sectors plus semiconductor fabrication and assembly.",
            keyFeatures = listOf(
                "Outcome-linked incentives tied to incremental domestic sales",
                "Boosted electronics, mobile, pharma, solar PV, and auto components",
                "Building India's first commercial semiconductor fabs and OSAT plants"
            ),
            officialPortal = "ism.gov.in",
            statusNote = "Active Nationwide"
        ),
        GovernmentInitiativeItem(
            id = "g8",
            sector = "Scientific Achievements",
            name = "Anusandhan National Research Foundation (ANRF) & ONOS",
            ministry = "Department of Science & Technology (DST)",
            launchYear = "2023 / 2024",
            objective = "Catalyze basic and applied research across state universities and provide universal journal access under One Nation One Subscription.",
            keyFeatures = listOf(
                "Crowds in private industry and philanthropic R&D co-funding",
                "Nationwide subscription to leading international scholarly journals",
                "Bridges premier institutes with regional universities"
            ),
            officialPortal = "dst.gov.in",
            statusNote = "Operationalized"
        ),
        GovernmentInitiativeItem(
            id = "g9",
            sector = "Employment & Skill Development",
            name = "PM Vishwakarma, Lakhpati Didi & MY Bharat",
            ministry = "MoMSME / MoRD / Ministry of Youth Affairs",
            launchYear = "2023",
            objective = "Empower traditional artisans, rural women SHG entrepreneurs, and youth volunteers across India.",
            keyFeatures = listOf(
                "Toolkit grants, skilling, and collateral-free credit for 18 artisan trades",
                "Target to empower 3 crore rural women SHG members as Lakhpati Didis",
                "MY Bharat digital platform connecting youth with experiential civic projects"
            ),
            officialPortal = "mybharat.gov.in",
            statusNote = "Active Nationwide"
        ),
        GovernmentInitiativeItem(
            id = "g10",
            sector = "Environmental Sustainability",
            name = "Jal Jeevan Mission & Mission LiFE",
            ministry = "Ministry of Jal Shakti / MoEFCC / NITI Aayog",
            launchYear = "2019 / 2022",
            objective = "Provide functional tap water to every rural household while inspiring mindful, climate-positive citizen lifestyles globally.",
            keyFeatures = listOf(
                "Community-led village water committees (Pani Samitis) and water testing",
                "75 practical LiFE actions to conserve water, energy, and cut single-use plastic",
                "Integrated with Amrit Sarovar and rainwater harvesting"
            ),
            officialPortal = "jaljeevanmission.gov.in",
            statusNote = "Active Nationwide"
        )
    )
}
