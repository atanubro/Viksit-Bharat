package com.example.data.content

data class DiscussionCategory(
    val id: Int,
    val name: String,
    val shortSummary: String,
    val keyPolicies: List<String>,
    val verifiedFacts: List<String>,
    val coreChallenges: List<String>,
    val keyOpportunities: List<String>,
    val vision2047Anchor: String,
    val references: List<String>,
    val topicTitles: List<String>
)

data class DiscussionTopic(
    val id: String,
    val categoryId: Int,
    val categoryName: String,
    val title: String,
    val indexInCategory: Int
)

object TopicsCatalogPart1 {
    val categories: List<DiscussionCategory> = listOf(
        DiscussionCategory(
            id = 1,
            name = "Vision and objectives of Viksit Bharat 2047",
            shortSummary = "Long-term national roadmap towards India's centenary of independence focusing on economic prosperity, social equity, sustainability, and good governance.",
            keyPolicies = listOf(
                "NITI Aayog Viksit Bharat @2047 Vision Framework",
                "Sabka Saath, Sabka Vikas, Sabka Vishwas, Sabka Prayas framework",
                "Aspirational Districts & Aspirational Blocks Programmes",
                "Cooperative & Competitive Federalism through State Vision Documents"
            ),
            verifiedFacts = listOf(
                "India commemorates 100 years of independence on August 15, 2047 (Official Milestone).",
                "NITI Aayog coordinates multi-ministry and state-level sectoral consultations for the 2047 roadmap (Source: NITI Aayog).",
                "World Bank defines high-income status using Gross National Income (GNI) per capita thresholds updated annually (Source: World Bank)."
            ),
            coreChallenges = listOf(
                "Bridging inter-state and urban-rural human development disparities",
                "Avoiding the middle-income trap through productivity and R&D upgrades",
                "Ensuring demographic dividend translates into formal employment before aging sets in"
            ),
            keyOpportunities = listOf(
                "Young working-age population powering innovation and global services",
                "Digital Public Infrastructure scaling transparent welfare and commerce",
                "Alignment of state-level growth hubs with national logistics corridors"
            ),
            vision2047Anchor = "A prosperous, inclusive, sustainable, and globally respected high-income nation with universal access to quality education, healthcare, and dignified livelihoods.",
            references = listOf("NITI Aayog (niti.gov.in)", "Economic Survey of India", "World Bank Country Classification", "India.gov.in"),
            topicTitles = listOf(
                "Defining a Developed India: Beyond GDP Per Capita to Human Well-Being",
                "Role of Cooperative Federalism in Achieving State-Level 2047 Targets",
                "Overcoming the Middle-Income Trap: Lessons for India's Next Two Decades",
                "Balancing Rapid Economic Growth with Ecological Sustainability by 2047",
                "Aspirational Districts to Aspirational Blocks: Grassroots Convergence Models",
                "Measuring Progress Towards 2047: Key Socio-Economic Indicators That Matter",
                "How Constitutional Values Guide the Viksit Bharat 2047 Roadmap",
                "Bridging the North-South and East-West Regional Development Divide",
                "Citizen Participation and Civic Responsibility in Long-Term Nation Building",
                "Institutional Reforms Needed in Judiciary, Bureaucracy, and Local Bodies",
                "Integrating Traditional Knowledge Systems with Modern Development Planning",
                "Public-Private Partnerships as Catalysts for 2047 Infrastructure Goals",
                "Building Resilient Supply Chains and Economic Sovereignty by 2047",
                "The Four Pillars of Viksit Bharat: Youth, Women, Farmers, and the Underprivileged",
                "Role of Indian Diaspora in Knowledge Transfer and Investment Towards 2047",
                "Long-Term Policy Continuity Across Electoral Cycles for Structural Reforms",
                "Strengthening Municipal Governance for India's Urban Century",
                "Social Cohesion and Pluralism as Foundations of Sustained Prosperity",
                "Data-Driven Policymaking: Strengthening India's Statistical Ecosystem",
                "From Welfare Delivery to Capability Empowerment: Rethinking Social Policy"
            )
        ),
        DiscussionCategory(
            id = 2,
            name = "Economic growth and development",
            shortSummary = "Sustained macroeconomic expansion, productivity gains, formalization, capital formation, and inclusive wealth creation.",
            keyPolicies = listOf(
                "Goods and Services Tax (GST) unified indirect tax framework",
                "Insolvency and Bankruptcy Code (IBC) for credit discipline",
                "Production Linked Incentive (PLI) schemes across 14 strategic sectors",
                "Reserve Bank of India inflation-targeting monetary policy framework"
            ),
            verifiedFacts = listOf(
                "India is among the world's five largest economies by nominal GDP and third largest by Purchasing Power Parity (Source: IMF / Economic Survey).",
                "MoSPI publishes quarterly and annual GDP estimates alongside CPI inflation data (Source: MoSPI).",
                "RBI's flexible inflation targeting framework centers on 4% CPI with a +/- 2% tolerance band (Source: RBI)."
            ),
            coreChallenges = listOf(
                "Raising private corporate investment and household savings rates",
                "Formalizing the large informal workforce while keeping compliance light for MSMEs",
                "Managing global trade headwinds, energy import bills, and fiscal deficits"
            ),
            keyOpportunities = listOf(
                "Expanding domestic consumption driven by rising middle-class incomes",
                "Global diversification of manufacturing and Global Capability Centres (GCCs)",
                "Deepening domestic capital markets and financial inclusion via Jan Dhan-UPI"
            ),
            vision2047Anchor = "A diversified, resilient multi-trillion-dollar economy driven by high-value manufacturing, digital services, thriving MSMEs, and broad-based household prosperity.",
            references = listOf("Economic Survey of India", "Union Budget Documents (indiabudget.gov.in)", "Reserve Bank of India (rbi.org.in)", "MoSPI (mospi.gov.in)"),
            topicTitles = listOf(
                "Achieving Sustained 7-8% Real GDP Growth Over Two Decades: Feasibility and Reforms",
                "Formalization of India's Informal Economy: Benefits and Transition Safeguards",
                "MSMEs as the Backbone of Viksit Bharat: Solving Credit and Scale Bottlenecks",
                "GST 2.0: Simplifying Tax Slabs and Expanding the Direct Tax Base",
                "Balancing Fiscal Consolidation with High Public Capital Expenditure",
                "Global Capability Centres (GCCs): Elevating India from Back-Office to Innovation Hub",
                "Financial Inclusion Beyond Bank Accounts: Credit, Insurance, and Pension Deepening",
                "Tackling Income and Wealth Inequality During High-Growth Transitions",
                "Factor Market Reforms in Land and Labour for Competitive Enterprise",
                "Role of Domestic Retail Investors and Deep Bond Markets in Financing Growth",
                "Inflation Management and Protecting Real Wages for Low-Income Households",
                "Boosting India's Merchandise Export Share in Global Trade by 2047",
                "Services-Led vs Manufacturing-Led Growth: Finding India's Optimal Mix",
                "Corporate Governance, Competition Policy, and Preventing Market Concentration",
                "Monetization of Public Assets vs Strategic Disinvestment: Evaluating Outcomes",
                "Regional Economic Corridors and State-Level Ease of Doing Business",
                "Blue Economy and Coastal Trade as New Engines of National Wealth",
                "Digital Payments and Account Aggregator Framework in Democratizing Credit",
                "Impact of Demographic Transition on Household Savings and Pension Systems",
                "Building Globally Competitive Indian Multinationals by 2047"
            )
        ),
        DiscussionCategory(
            id = 3,
            name = "Infrastructure and connectivity",
            shortSummary = "Multimodal logistics, ports, aviation, broadband, power grids, and integrated urban-rural physical networks.",
            keyPolicies = listOf(
                "PM GatiShakti National Master Plan for multimodal connectivity",
                "National Infrastructure Pipeline (NIP) & National Logistics Policy",
                "Sagarmala Programme for port-led development & UDAN regional aviation",
                "BharatNet optical fiber network for Gram Panchayats"
            ),
            verifiedFacts = listOf(
                "PM GatiShakti integrates GIS data layers across central ministries and states to reduce project overlaps (Source: PIB / DPIIT).",
                "National Logistics Policy aims to bring logistics costs in India closer to global benchmarks (Source: Ministry of Commerce & Industry).",
                "Operational airports in India expanded significantly over the past decade under UDAN regional connectivity (Source: Ministry of Civil Aviation)."
            ),
            coreChallenges = listOf(
                "Land acquisition delays, utility shifting, and right-of-way clearances",
                "Long-term project financing and municipal bond market depth",
                "Climate-proofing infrastructure against floods, heatwaves, and coastal erosion"
            ),
            keyOpportunities = listOf(
                "Reducing logistics costs to boost MSME and agricultural competitiveness",
                "Multimodal logistics parks linking rail, road, inland waterways, and ports",
                "Green hydrogen pipelines, EV charging corridors, and smart power grids"
            ),
            vision2047Anchor = "Seamless, low-carbon, multimodal physical and digital connectivity integrating every village, industrial cluster, port, and border town.",
            references = listOf("PM GatiShakti Portal (dpiit.gov.in)", "Press Information Bureau (pib.gov.in)", "Ministry of Ports, Shipping and Waterways", "NITI Aayog"),
            topicTitles = listOf(
                "PM GatiShakti: How Integrated GIS Planning Reduces Infrastructure Delays",
                "Cutting India's Logistics Costs to Global Benchmarks: Policy and Execution",
                "Inland Waterways and Coastal Shipping: Unlocking Low-Carbon Freight",
                "UDAN and Tier-2/Tier-3 Aviation Connectivity: Economic Multiplier Effects",
                "Modernizing Major and Minor Ports Under Sagarmala for Maritime Leadership",
                "Financing Trillion-Dollar Infrastructure: Viability Gap Funding and InvITs",
                "Climate-Resilient Infrastructure Design for Floods, Cyclones, and Heatwaves",
                "Last-Mile Rural Connectivity and Cold-Chain Logistics for Perishable Produce",
                "National Power Grid Modernization and Energy Storage Infrastructure",
                "BharatNet and High-Speed Rural Broadband: Bridging the Connectivity Gap",
                "Multimodal Logistics Parks (MMLPs) and Containerized Freight Efficiency",
                "Standardizing Urban Public Transit: Metro, RRTS, and Feeder Bus Integration",
                "Quality Assurance and Lifecycle Maintenance of Public Infrastructure Assets",
                "Transshipment Hubs in India: Reducing Dependence on Foreign Ports",
                "Cross-Border Connectivity Initiatives with South and Southeast Asia",
                "Smart Warehousing and Automated Customs for Faster Export Turnaround",
                "Balancing Infrastructure Expansion with Wildlife Corridors and Forest Conservation",
                "Public-Private Partnership (PPP) Contract Reform for Fair Risk Sharing",
                "Digital Twins and AI in Infrastructure Monitoring and Predictive Maintenance",
                "Accessible Infrastructure for Persons with Disabilities and Senior Citizens"
            )
        ),
        DiscussionCategory(
            id = 4,
            name = "Road, railway and border infrastructure development",
            shortSummary = "Expressways, dedicated freight corridors, high-speed rail modernization, road safety, and strategic border connectivity.",
            keyPolicies = listOf(
                "Bharatmala Pariyojana & National Highway Corridor Development",
                "Dedicated Freight Corridors (Eastern & Western DFC) and Amrit Bharat Stations",
                "Kavach Indigenous Automatic Train Protection System",
                "Border Roads Organisation (BRO) strategic tunnels, bridges, and Vibrant Villages Programme"
            ),
            verifiedFacts = listOf(
                "India operates one of the world's largest road networks and railway systems (Source: MoRTH / Indian Railways).",
                "Indian Railways has achieved near-complete broad-gauge electrification targeting Net Zero carbon emissions by 2030 (Source: Ministry of Railways).",
                "BRO has constructed strategic all-weather tunnels such as Atal Tunnel and Sela Tunnel in high-altitude regions (Source: Ministry of Defence / PIB)."
            ),
            coreChallenges = listOf(
                "High road accident fatalities requiring engineering, enforcement, and trauma care",
                "Railway passenger-freight cross-subsidization and track congestion",
                "Extreme terrain, landslides, and fragile ecology in Himalayan border zones"
            ),
            keyOpportunities = listOf(
                "Modal shift of bulk freight from diesel trucks to electrified Dedicated Freight Corridors",
                "Semi-high-speed Vande Bharat and high-speed rail corridors connecting economic hubs",
                "Dual-use border highways boosting both national security and local tourism/livelihoods"
            ),
            vision2047Anchor = "Zero-fatality smart highways, high-speed electrified railways, and resilient all-weather border corridors supporting security and regional prosperity.",
            references = listOf("Ministry of Road Transport & Highways (morth.nic.in)", "Ministry of Railways (indianrailways.gov.in)", "Border Roads Organisation (bro.gov.in)", "PIB"),
            topicTitles = listOf(
                "Road Safety Mission 2047: Engineering, Enforcement, and Emergency Trauma Care",
                "Dedicated Freight Corridors: Shifting Bulk Cargo from Road to Rail",
                "High-Speed Rail vs Semi-High-Speed Upgrades: Investment Priorities for India",
                "Scaling Kavach and Modern Signalling for Zero-Accident Railway Operations",
                "Strategic Border Roads and Tunnels: Balancing Security and Mountain Ecology",
                "Vibrant Villages Programme: Turning Border Settlements into Thriving Communities",
                "Indian Railways' Net-Zero Carbon 2030 Target and Renewable Traction Power",
                "Expressway Networks and Industrial Cluster Development Along Corridors",
                "GNSS-Based Satellite Tolling: Eliminating Toll Plaza Congestion",
                "Station Redevelopment Under Amrit Bharat: Integrating Urban Spaces with Transit",
                "Electrification of Highways and Long-Haul Trucking Corridors",
                "Rural Road Maintenance Beyond Construction Under PM Gram Sadak Yojana",
                "Private Participation in Railway Rolling Stock and Freight Terminals",
                "Landslide Mitigation and Slope Stabilization in Himalayan Highway Projects",
                "Improving General and Sleeper Class Passenger Dignity and Capacity",
                "North-East Rail and Highway Integration: Connecting Every State Capital",
                "Use of Recycled Plastic, Fly Ash, and Steel Slag in Sustainable Road Building",
                "Regional Rapid Transit Systems (RRTS) for Decongesting Megacities",
                "Bridge Health Monitoring Systems and Aging Rail Infrastructure Upgrades",
                "Freight Tariff Rationalization to Make Indian Railways Globally Competitive"
            )
        ),
        DiscussionCategory(
            id = 5,
            name = "Science, technology and innovation",
            shortSummary = "Deep-tech breakthroughs, basic sciences, semiconductor ecosystems, quantum computing, biotechnology, and intellectual property.",
            keyPolicies = listOf(
                "Anusandhan National Research Foundation (ANRF)",
                "National Quantum Mission & India Semiconductor Mission (ISM)",
                "BioE3 Policy (Biotechnology for Economy, Environment, and Employment)",
                "Atal Innovation Mission (AIM) & Atal Tinkering Labs in schools"
            ),
            verifiedFacts = listOf(
                "India climbed markedly in the Global Innovation Index over the past decade (Source: WIPO / NITI Aayog).",
                "India is among the top countries globally in scientific publication volume and startup ecosystem size (Source: DST / DPIIT).",
                "India Semiconductor Mission supports fabrication, ATMP/OSAT facilities, and chip design ecosystems (Source: MeitY)."
            ),
            coreChallenges = listOf(
                "Gross Expenditure on R&D (GERD) remains below 1% of GDP compared to 2-4% in developed peers",
                "Low private-sector share in foundational research and deep-tech commercialization",
                "Brain drain of top PhD researchers and slow lab-to-market IP transfer"
            ),
            keyOpportunities = listOf(
                "ANRF catalyzing university-industry collaborative research across state universities",
                "Frugal, population-scale innovation in med-tech, agri-tech, and climate-tech",
                "Domestic chip design, quantum communication, and 6G standard-setting leadership"
            ),
            vision2047Anchor = "A global science and deep-tech powerhouse generating high-value patents, sovereign semiconductor and quantum capabilities, and inclusive innovations.",
            references = listOf("Department of Science & Technology (dst.gov.in)", "MeitY (meity.gov.in)", "WIPO Global Innovation Index", "NITI Aayog"),
            topicTitles = listOf(
                "Raising India's R&D Spending Beyond 2% of GDP: Role of Private Industry",
                "Anusandhan National Research Foundation: Transforming State University Research",
                "India Semiconductor Mission: From Chip Design Talent to Domestic Fabrication",
                "National Quantum Mission: Preparing India for Quantum Computing and Security",
                "Biotechnology and BioE3: Advancing Genomics, Vaccines, and Biomanufacturing",
                "Strengthening India's Patent Ecosystem and Intellectual Property Rights",
                "Bridging the Lab-to-Market Valley of Death for Deep-Tech Startups",
                "Cultivating Scientific Temper and Inquiry Through Atal Tinkering Labs",
                "Retaining and Attracting Global STEM Talent to Indian Research Institutes",
                "Open-Source Technology and Digital Standards as Strategic Soft Power",
                "Indigenous Medical Devices and Diagnostics for Affordable Healthcare",
                "Advanced Materials, Battery Chemistry, and Critical Minerals Processing",
                "6G Leadership and Indigenous Telecom Stack Development",
                "Ethics and Regulation in Gene Editing, Synthetic Biology, and Neurotech",
                "Robotics and Industrial Automation in Precision Manufacturing",
                "Women in STEM Leadership: Closing the Leaky Pipeline in Research",
                "Science Communication in Indian Languages to Combat Misinformation",
                "Frugal Innovation Models for Global South Development Challenges",
                "Supercomputing Access Under National Supercomputing Mission for Academia",
                "Public Funding Accountability vs Academic Freedom in Basic Sciences"
            )
        ),
        DiscussionCategory(
            id = 6,
            name = "Artificial intelligence and digital transformation",
            shortSummary = "Sovereign AI compute, Indian-language AI models, Digital Public Infrastructure (DPI), ethical AI governance, and workforce readiness.",
            keyPolicies = listOf(
                "IndiaAI Mission (Compute capacity, AIKosh datasets, Foundation Models, FutureSkills)",
                "Bhashini National Language Translation Mission",
                "Digital Personal Data Protection (DPDP) Act, 2023",
                "India Stack & Digital Public Infrastructure (Aadhaar, UPI, DigiLocker, ONDC, ABDM)"
            ),
            verifiedFacts = listOf(
                "UPI processes billions of real-time digital transactions monthly, becoming a global DPI benchmark (Source: NPCI / RBI).",
                "IndiaAI Mission was approved to build indigenous GPU compute capacity and Indian-language datasets (Source: MeitY / PIB).",
                "Bhashini enables voice and text AI across India's 22 scheduled languages (Source: MeitY)."
            ),
            coreChallenges = listOf(
                "Algorithmic bias, deepfakes, synthetic misinformation, and privacy risks",
                "Job displacement in routine IT services, BPOs, and entry-level knowledge work",
                "High energy and water footprint of hyperscale AI data centres"
            ),
            keyOpportunities = listOf(
                "Multilingual voice-first AI delivering agriculture, health, and legal advice to rural citizens",
                "Exporting India's open DPI architecture to developing nations worldwide",
                "AI-assisted personalized tutoring and early disease screening at population scale"
            ),
            vision2047Anchor = "Human-centric, inclusive, multilingual AI and open Digital Public Infrastructure empowering every citizen while upholding privacy, safety, and trust.",
            references = listOf("MeitY IndiaAI (indiaai.gov.in)", "Bhashini (bhashini.gov.in)", "NPCI / RBI Payment Statistics", "UNESCO AI Ethics Recommendations"),
            topicTitles = listOf(
                "IndiaAI Mission: Building Sovereign Compute and Multilingual Foundation Models",
                "Bhashini and Vernacular AI: Breaking the English Barrier in Digital India",
                "Impact of Generative AI on India's IT Services Industry and Reskilling Imperatives",
                "Regulating Deepfakes and AI Misinformation Without Stifling Innovation",
                "Digital Personal Data Protection Act: Balancing Citizen Privacy with AI Innovation",
                "AI in Rural Healthcare: Early Screening, Triage, and Tele-Diagnostics",
                "Precision Agriculture Powered by Satellite Imagery and AI Advisory Tools",
                "ONDC and Open Networks: Democratizing E-Commerce for Small Kirana Stores",
                "AI in Indian Classrooms: Personalized Learning vs Critical Thinking Risks",
                "Ethical AI Governance: Preventing Algorithmic Bias in Credit and Policing",
                "Exporting India's Digital Public Infrastructure (DPI) as Global Diplomacy",
                "Green Data Centres: Managing Energy and Water Demand of AI Infrastructure",
                "AI-Assisted Judicial Translation and Case Management to Clear Backlogs",
                "Empowering Persons with Disabilities Through Assistive Speech and Vision AI",
                "Open Datasets (AIKosh) and Responsible Data Sharing for Startups",
                "Human-in-the-Loop Governance for Autonomous Systems in Public Services",
                "Combating Digital Fraud and AI-Driven Voice Cloning Scams",
                "Bridging the Urban-Rural and Gender Digital Divide in AI Adoption",
                "Role of Startups vs Big Tech in Shaping India's AI Ecosystem",
                "Preparing Indian Youth for Human-AI Collaborative Careers by 2047"
            )
        ),
        DiscussionCategory(
            id = 7,
            name = "Education and skill development",
            shortSummary = "NEP 2020 implementation, foundational literacy, vocational integration, higher education excellence, and lifelong reskilling.",
            keyPolicies = listOf(
                "National Education Policy (NEP) 2020",
                "NIPUN Bharat Mission for Foundational Literacy and Numeracy",
                "PM SHRI Schools, PM Kaushal Vikas Yojana (PMKVY), & Skill India Digital Hub",
                "Academic Bank of Credits (ABC) and multidisciplinary higher education"
            ),
            verifiedFacts = listOf(
                "NEP 2020 sets a target of 50% Gross Enrolment Ratio (GER) in higher education by 2035 (Source: Ministry of Education).",
                "NEP 2020 reiterates public investment target of 6% of GDP in education (Source: Ministry of Education).",
                "NIPUN Bharat focuses on universal foundational literacy and numeracy by Grade 3 (Source: Ministry of Education)."
            ),
            coreChallenges = listOf(
                "Learning outcome gaps despite near-universal primary school enrolment",
                "Teacher vacancies, continuous professional training, and rural school infrastructure",
                "Mismatch between college degrees and industry employability skills"
            ),
            keyOpportunities = listOf(
                "Integrating vocational skills, coding, and apprenticeships from middle school onward",
                "Mother-tongue foundational learning boosting conceptual comprehension",
                "Global demand for skilled Indian healthcare, engineering, and green-tech professionals"
            ),
            vision2047Anchor = "Equitable, joyful, multidisciplinary, and globally benchmarked education equipping every learner with critical thinking, values, and future-ready skills.",
            references = listOf("Ministry of Education (education.gov.in)", "Ministry of Skill Development & Entrepreneurship", "AISHE & UDISE+ Reports", "ASER / NCERT"),
            topicTitles = listOf(
                "Implementing NEP 2020 on the Ground: Progress, Bottlenecks, and State Flexibility",
                "Foundational Literacy and Numeracy (NIPUN Bharat): Fixing the Learning Crisis Early",
                "Mother-Tongue Instruction in Early Schooling vs English Fluency Demands",
                "Making Vocational Education Aspirational and Dignified for Indian Youth",
                "Closing the Employability Gap: Industry-Aligned Curricula and Apprenticeships",
                "Reforming High-Stakes Entrance Exams and Reducing Coaching Culture Stress",
                "Raising Public Education Spending Towards 6% of GDP Effectively",
                "Teacher Training, Autonomy, and Digital Empowerment in Rural Schools",
                "Building World-Class Multidisciplinary Indian Universities Ranked Globally",
                "EdTech and Hybrid Learning: Lessons Learned and Equity Safeguards",
                "Mental Health, Counselling, and Holistic Well-Being in Schools and Colleges",
                "Lifelong Learning and Mid-Career Reskilling for an Automated Economy",
                "Internationalization of Indian Higher Education and Foreign University Campuses",
                "Inclusive Education for Tribal, Marginalized, and Differently Abled Learners",
                "Academic Bank of Credits and Flexible Multiple Entry-Exit Degree Pathways",
                "Integrating Financial Literacy, Civic Ethics, and Climate Education in Schools",
                "Strengthening ITIs and Polytechnics for Advanced Manufacturing Skills",
                "Role of Public Libraries and Community Knowledge Centres in Rural India",
                "Accreditation Reforms and Curbing Substandard Higher Education Institutions",
                "Preparing India as the Skill Capital of the World by 2047"
            )
        ),
        DiscussionCategory(
            id = 8,
            name = "Employment and entrepreneurship",
            shortSummary = "Formal job creation, startup ecosystem maturity, gig worker social security, labour-intensive manufacturing, and rural enterprise.",
            keyPolicies = listOf(
                "Startup India & Fund of Funds for Startups (FFS)",
                "PM Mudra Yojana, Stand-Up India, & PM Vishwakarma Scheme",
                "Employment Linked Incentive (ELI) & National Apprenticeship Promotion Scheme",
                "Code on Social Security extending frameworks to gig and platform workers"
            ),
            verifiedFacts = listOf(
                "India hosts one of the largest DPIIT-recognized startup ecosystems globally spanning Tier-2 and Tier-3 cities (Source: DPIIT).",
                "Periodic Labour Force Survey (PLFS) published by MoSPI tracks workforce participation and unemployment indicators (Source: MoSPI).",
                "Service sector and MSMEs account for the bulk of non-farm employment in India (Source: Economic Survey)."
            ),
            coreChallenges = listOf(
                "Creating sufficient high-productivity non-farm jobs for youth entering the workforce annually",
                "Low female labour force participation in formal urban sectors",
                "Social security, income stability, and algorithmic transparency for gig workers"
            ),
            keyOpportunities = listOf(
                "Labour-intensive exports in textiles, electronics assembly, footwear, and food processing",
                "Tier-2/Tier-3 startups solving local Bharat problems in agri, health, and logistics",
                "Green economy jobs in solar installation, EV maintenance, and circular recycling"
            ),
            vision2047Anchor = "Full, productive, formal, and dignified employment powered by vibrant entrepreneurship across cities, small towns, and villages.",
            references = listOf("MoSPI PLFS Reports", "DPIIT Startup India (startupindia.gov.in)", "Ministry of Labour & Employment", "Economic Survey"),
            topicTitles = listOf(
                "Creating Quality Non-Farm Jobs for India's Growing Working-Age Population",
                "Startup India Beyond Metros: Catalyzing Tier-2 and Tier-3 Innovation Hubs",
                "Gig Economy Workers: Designing Portable Social Security and Fair Pay",
                "Boosting Female Labour Force Participation Through Safe Transit and Childcare",
                "Reviving Labour-Intensive Manufacturing in Textiles, Footwear, and Toys",
                "PM Vishwakarma and Traditional Artisans: Linking Heritage Craft to Global Markets",
                "From Job Seekers to Job Creators: Embedding Entrepreneurship in Universities",
                "Access to Venture Capital and Domestic Risk Funding for Deep-Tech Founders",
                "Rural Non-Farm Enterprises and Agro-Processing as Local Employment Engines",
                "Green Collar Jobs: Preparing Youth for Renewable Energy and EV Sectors",
                "Simplifying Labour Compliance for Small Businesses While Protecting Worker Rights",
                "Addressing Youth Underemployment and Skills Mismatch Among Graduates",
                "Care Economy and Geriatric Healthcare as Major Employment Sectors by 2047",
                "Social Entrepreneurship: Solving Public Problems Through Sustainable Business Models",
                "Ethical Workplace Culture, Productivity, and Work-Life Balance in Modern India",
                "Overcoming Fear of Failure: Second-Chance Policies for Honest Entrepreneurs",
                "Apprenticeship-Embedded Degree Programmes for Smooth Campus-to-Career Transitions",
                "Role of Cooperatives and Self-Help Groups in Collective Rural Enterprise",
                "Creative Economy, Gaming, Media, and Design as Youth Career Frontiers",
                "Future of Work 2047: Remote Work, Digital Nomads, and Decentralized Talent"
            )
        ),
        DiscussionCategory(
            id = 9,
            name = "Agriculture and rural development",
            shortSummary = "Farmer income resilience, climate-smart farming, crop diversification, FPOs, agri-tech, and prosperous village economies.",
            keyPolicies = listOf(
                "PM-KISAN income support & Pradhan Mantri Fasal Bima Yojana (PMFBY)",
                "Formation and Promotion of 10,000 Farmer Producer Organizations (FPOs)",
                "Digital Agriculture Mission, e-NAM, & Agriculture Infrastructure Fund (AIF)",
                "National Mission on Natural Farming & Shree Anna (Millet) Promotion"
            ),
            verifiedFacts = listOf(
                "Agriculture and allied sectors employ over 40% of India's workforce while contributing under a fifth of GDP (Source: Economic Survey / MoSPI).",
                "India is a leading global producer of milk, pulses, spices, and millets (Source: Ministry of Agriculture / FAO).",
                "Small and marginal farmers holding under 2 hectares represent over 85% of Indian landholdings (Source: Agriculture Census)."
            ),
            coreChallenges = listOf(
                "Fragmented small landholdings limiting mechanization and bargaining power",
                "Groundwater depletion in water-intensive crop belts and climate variability",
                "Post-harvest wastage due to gaps in cold storage, grading, and direct market access"
            ),
            keyOpportunities = listOf(
                "Value addition in food processing, dairy, fisheries, horticulture, and GI-tagged exports",
                "FPOs aggregating small farmers for collective input buying and direct buyer contracts",
                "Precision irrigation, Kisan Drones, soil health analytics, and agrivoltaics"
            ),
            vision2047Anchor = "Climate-resilient, tech-enabled, profitable agriculture integrated with modern rural infrastructure, processing clusters, and high farmer prosperity.",
            references = listOf("Ministry of Agriculture & Farmers Welfare (agriwelfare.gov.in)", "NABARD", "ICAR", "Economic Survey"),
            topicTitles = listOf(
                "Doubling Real Farmer Incomes Sustainably Through Crop Diversification",
                "Farmer Producer Organizations (FPOs): Scaling Collective Bargaining for Smallholders",
                "Climate-Smart Agriculture: Heat-Tolerant Seeds and Adaptive Cropping Patterns",
                "Micro-Irrigation and Per Drop More Crop: Saving India's Depleting Aquifers",
                "Shree Anna (Millets) Revolution: Nutrition Security and Dryland Farmer Prosperity",
                "Digital Agriculture Mission: AgriStack, Soil Health Cards, and Kisan Drones",
                "Reducing Post-Harvest Food Loss Through Village-Level Cold Chains",
                "Natural and Organic Farming: Balancing Ecological Health with National Food Security",
                "Food Processing Industries as the Bridge Between Farm Gate and Global Exports",
                "Reforming Agricultural Marketing, e-NAM, and Direct Farm-to-Fork Supply Chains",
                "Dairy, Fisheries, and Poultry: Allied Sectors Driving Resilient Rural Income",
                "Crop Insurance (PMFBY) Reform: Faster Satellite-Based Claim Settlements",
                "Solar Pumps (PM-KUSUM) and Agrivoltaics: Turning Farmers into Energy Producers",
                "Land Leasing Reforms and SVAMITVA Property Cards Unlocking Rural Credit",
                "Attracting Educated Rural Youth into Modern Agri-Entrepreneurship",
                "Reducing Chemical Fertilizer Imbalance and Promoting Nano-Nutrients",
                "Women Farmers' Land Rights, Credit Access, and Recognition in Agriculture",
                "Rurban Clusters: Bringing Urban Amenities to Villages Without Forced Migration",
                "Strengthening Gram Panchayats for Participatory Village Development Plans",
                "Agricultural Export Competitiveness and Sanitary Standards for Global Markets"
            )
        ),
        DiscussionCategory(
            id = 10,
            name = "Healthcare and public welfare",
            shortSummary = "Universal health coverage, preventive care, digital health records, mental health, nutrition, and dignified social protection.",
            keyPolicies = listOf(
                "Ayushman Bharat (PM-JAY health assurance & Ayushman Arogya Mandirs)",
                "Ayushman Bharat Digital Mission (ABDM) for interoperable health IDs",
                "POSHAN Abhiyaan & Anaemia Mukt Bharat for maternal and child nutrition",
                "Jan Aushadhi Kendras for affordable generic medicines & Tele-MANAS mental health"
            ),
            verifiedFacts = listOf(
                "Ayushman Bharat PM-JAY provides secondary and tertiary hospitalization cover to eligible vulnerable families and senior citizens 70+ (Source: NHA / PIB).",
                "Out-of-pocket expenditure (OOPE) as a share of total health expenditure has declined in National Health Accounts estimates (Source: MoHFW).",
                "India supplies a large share of global generic medicines and vaccines (Source: Department of Pharmaceuticals)."
            ),
            coreChallenges = listOf(
                "Rising burden of non-communicable diseases (diabetes, hypertension, cardiovascular)",
                "Urban-rural skew in specialist doctors, nurses, and diagnostic labs",
                "Childhood stunting, anaemia, and air-pollution linked respiratory illnesses"
            ),
            keyOpportunities = listOf(
                "Strong primary healthcare via Ayushman Arogya Mandirs preventing costly hospitalization",
                "Interoperable ABDM records and eSanjeevani telemedicine scaling specialist reach",
                "Integrating evidence-based AYUSH preventive wellness with modern medicine"
            ),
            vision2047Anchor = "Accessible, affordable, preventive-first universal healthcare achieving high healthy life expectancy, zero malnutrition, and world-class medical innovation.",
            references = listOf("Ministry of Health & Family Welfare (mohfw.gov.in)", "National Health Authority (nha.gov.in)", "NFHS-5 Data", "WHO India"),
            topicTitles = listOf(
                "Universal Health Coverage by 2047: Expanding Ayushman Bharat Sustainably",
                "Strengthening Primary Healthcare Through Ayushman Arogya Mandirs",
                "Combating the Rising Epidemic of Diabetes, Hypertension, and Lifestyle Diseases",
                "Ayushman Bharat Digital Mission: Interoperable Health Records and Patient Privacy",
                "Eliminating Child Malnutrition, Stunting, and Anaemia Across India",
                "Bridging the Rural-Urban Gap in Doctors, Nurses, and Allied Health Workforce",
                "Mental Health Matters: Scaling Tele-MANAS and Destigmatizing Care",
                "Generic Medicines and Jan Aushadhi Kendras: Lowering Out-of-Pocket Health Costs",
                "Preparing India's Healthcare System for an Aging Population by 2047",
                "One Health Approach: Preventing Zoonotic Diseases and Antimicrobial Resistance",
                "Integrating Evidence-Based AYUSH and Preventive Wellness with Modern Medicine",
                "Eliminating Tuberculosis and Neglected Tropical Diseases Ahead of Global Targets",
                "Medical Device Self-Reliance: Reducing High Import Dependence in Diagnostics",
                "Telemedicine (eSanjeevani) in Reaching Remote, Tribal, and Mountain Communities",
                "Public Health Spending Targets: Moving Towards 2.5-3% of GDP Efficiently",
                "Maternal Health and Safe Institutional Deliveries in Aspirational Districts",
                "Regulating Private Healthcare Pricing and Quality Standards Fairly",
                "Clean Drinking Water (Jal Jeevan Mission) and Sanitation as Preventive Medicine",
                "Positioning India as an Ethical Global Hub for Medical Value Travel",
                "Pandemic Preparedness: Domestic Vaccine R&D and Real-Time Disease Surveillance"
            )
        ),
        DiscussionCategory(
            id = 11,
            name = "Women empowerment",
            shortSummary = "Women-led development across education, economic agency, STEM leadership, governance, financial autonomy, and safety.",
            keyPolicies = listOf(
                "Nari Shakti Vandan Adhiniyam (Women's Reservation Act) in legislatures",
                "Lakhpati Didi & Deendayal Antyodaya Yojana–NRLM Self-Help Groups",
                "Beti Bachao Beti Padhao, Sukanya Samriddhi Yojana, & PM Ujjwala Yojana",
                "Mission Shakti (Sambal & Samarthya) for safety, One Stop Centres, and crèches"
            ),
            verifiedFacts = listOf(
                "India has achieved near-gender parity in primary, secondary, and higher education Gross Enrolment Ratios (Source: AISHE / UDISE+).",
                "Over 40% of STEM graduates in India are women, among the highest shares globally (Source: Ministry of Education / World Bank).",
                "Women constitute nearly half of elected representatives in Panchayati Raj Institutions across several states (Source: Ministry of Panchayati Raj)."
            ),
            coreChallenges = listOf(
                "Unpaid domestic care burden restricting formal workforce continuity",
                "Safety in public spaces, workplaces, and online digital environments",
                "Underrepresentation in corporate boards, senior judiciary, and venture capital funding"
            ),
            keyOpportunities = listOf(
                "Closing gender workforce gaps could add substantially to India's GDP by 2047",
                "Rural Self-Help Groups evolving into digitally connected micro-enterprises and drone Didis",
                "Expanded legislative representation shaping inclusive health, water, and urban budgets"
            ),
            vision2047Anchor = "True women-led development where every girl and woman enjoys equal safety, economic independence, leadership representation, and bodily autonomy.",
            references = listOf("Ministry of Women & Child Development (wcd.nic.in)", "NITI Aayog Women Entrepreneurship Platform", "PLFS / NFHS-5", "UN Women"),
            topicTitles = listOf(
                "From Women's Development to Women-Led Development: Meaning and Impact",
                "Nari Shakti Vandan Adhiniyam: Transforming Representation in Parliament and Assemblies",
                "Lakhpati Didi and Rural SHGs: Scaling Grassroots Women Entrepreneurship",
                "Recognizing and Redistributing Unpaid Care Work to Boost Formal Employment",
                "Women in STEM Careers: Converting High Graduation Rates into Leadership Roles",
                "Safe Cities and Safe Public Transport as Economic Enablers for Working Women",
                "Closing the Digital Gender Divide in Smartphone Ownership and Internet Skills",
                "Financial Inclusion, Property Ownership, and Collateral-Free Credit for Women",
                "Maternity Benefits, Paternity Leave, and Affordable Childcare Infrastructure",
                "Preventing Workplace Harassment: Effective Implementation of the PoSH Act",
                "Women in Panchayati Raj: Ending Proxy Representation and Building Leadership",
                "Combating Online Harassment, Cyberstalking, and Non-Consensual Deepfakes",
                "Women Farmers and Agri-Tech Leadership Through Namo Drone Didi Initiatives",
                "Addressing Anaemia, Reproductive Health, and Menstrual Hygiene Dignity",
                "Breaking Glass Ceilings in Judiciary, Corporate Boards, and Startup Funding",
                "Women in Armed Forces, Space Missions, and National Security Leadership",
                "Legal Literacy and Fast-Track Justice Delivery for Crimes Against Women",
                "Sports Ecosystem for Girls: Transforming Grassroots Athletics and Recognition",
                "Empowering Tribal and Marginalized Women Through Education and Forest Rights",
                "Engaging Men and Boys as Allies in Building Gender-Equal Homes and Workplaces"
            )
        ),
        DiscussionCategory(
            id = 12,
            name = "Youth participation in nation-building",
            shortSummary = "Harnessing India's demographic dividend through civic volunteering, innovation, digital fluency, sports, and democratic engagement.",
            keyPolicies = listOf(
                "Mera Yuva Bharat (MY Bharat) youth engagement platform",
                "National Youth Policy & National Service Scheme (NSS) / NCC",
                "Khelo India & Target Olympic Podium Scheme (TOPS)",
                "Smart India Hackathon & Yuva Sangam cultural exchange"
            ),
            verifiedFacts = listOf(
                "India has one of the world's youngest populations with a median age under 30 (Source: UN Population Data / Census projections).",
                "MY Bharat platform connects youth aged 15-29 with experiential learning and community volunteering (Source: Ministry of Youth Affairs & Sports).",
                "Smart India Hackathon engages hundreds of thousands of students annually to solve real governance problems (Source: Ministry of Education)."
            ),
            coreChallenges = listOf(
                "Youth anxiety over employment competition, exam pressures, and social media addiction",
                "Substance abuse risks and declining physical fitness among urban youth",
                "Bridging aspirations between metropolitan and rural/small-town youth"
            ),
            keyOpportunities = listOf(
                "Peak demographic dividend window stretching through the 2040s",
                "Student-led climate action, civic tech, literacy drives, and local governance audits",
                "Global cultural, tech, and sporting leadership led by confident Indian youth"
            ),
            vision2047Anchor = "Empowered, ethical, skilled, and civically active youth steering India's innovation, democracy, sports, and social harmony into 2047.",
            references = listOf("Ministry of Youth Affairs & Sports (yas.nic.in)", "MY Bharat (mybharat.gov.in)", "NITI Aayog Youth Reports", "UN Youth Indicators"),
            topicTitles = listOf(
                "Turning India's Demographic Dividend into a Development Dividend Before 2047",
                "Mera Yuva Bharat (MY Bharat): Mainstreaming Experiential Civic Volunteering",
                "Smart India Hackathon Model: Youth Solving Real-World Governance Challenges",
                "Youth Leadership in Local Democracy, Gram Sabhas, and Municipal Planning",
                "Combating Digital Addiction and Promoting Mental Resilience Among Students",
                "Khelo India to Olympic Readiness: Building a Grassroots Sports Culture",
                "Youth-Led Climate Action, Zero-Waste Campuses, and Tree Stewardship",
                "Responsible Social Media Citizenship: Fact-Checking and Civil Online Discourse",
                "NCC, NSS, and Bharat Scouts: Instilling Discipline, Empathy, and Disaster Readiness",
                "Preventing Substance Abuse Among Youth Through Community and School Support",
                "Student Entrepreneurship Cells and Campus Incubators Beyond Premier Institutes",
                "Yuva Sangam and Inter-State Youth Exchanges for National Integration",
                "Encouraging Youth Participation in Ethical Politics and Policy Fellowships",
                "Bridging the Aspiration Gap Between Rural Youth and Urban Opportunities",
                "Financial Literacy and Early Investing Habits for Young Indian Earners",
                "Youth Volunteering in Adult Literacy and Digital Empowerment for Seniors",
                "From Brain Drain to Brain Circulation: Engaging Young Global Indians",
                "Youth Voices in Designing Safer, Greener, Walkable Indian Cities",
                "Cultivating Debate, Critical Inquiry, and Respectful Disagreement in Colleges",
                "What Every Young Indian Can Contribute Today Towards Viksit Bharat 2047"
            )
        ),
        DiscussionCategory(
            id = 13,
            name = "Defence and national security",
            shortSummary = "Defence indigenization, tri-service modernization, cyber & space deterrence, maritime security, and internal resilience.",
            keyPolicies = listOf(
                "Positive Indigenisation Lists & Defence Acquisition Procedure",
                "Innovations for Defence Excellence (iDEX) for startups & MSMEs",
                "Defence Industrial Corridors in Uttar Pradesh and Tamil Nadu",
                "Theatre Commands & Tri-Service Integration initiatives"
            ),
            verifiedFacts = listOf(
                "India's domestic defence production and defence exports have reached record highs in recent fiscal years (Source: Ministry of Defence / PIB).",
                "iDEX has awarded hundreds of contracts to Indian startups for drone, AI, and sensor technologies (Source: Ministry of Defence).",
                "India commissioned its first indigenously built aircraft carrier INS Vikrant in 2022 (Source: PIB / Indian Navy)."
            ),
            coreChallenges = listOf(
                "Securing long contested land borders alongside vast Indian Ocean maritime lanes",
                "Emerging grey-zone threats: cyber warfare, autonomous drone swarms, and disinformation",
                "Reducing import reliance for high-thrust aero engines and precision sensors"
            ),
            keyOpportunities = listOf(
                "Domestic private sector and deep-tech startups co-developing dual-use defence tech",
                "Growing India's role as a trusted defence exporter and net security provider in Indo-Pacific",
                "Indigenous satellites, NavIC navigation, and sovereign cybersecurity stacks"
            ),
            vision2047Anchor = "A self-reliant, technologically advanced, integrated defence architecture safeguarding India's sovereignty, citizens, and regional peace.",
            references = listOf("Ministry of Defence (mod.gov.in)", "PIB Defence Releases", "DRDO", "iDEX (idex.gov.in)"),
            topicTitles = listOf(
                "Atmanirbharta in Defence: Reducing Import Dependence While Maintaining Readiness",
                "iDEX and Deep-Tech Startups Transforming India's Military Innovation",
                "Autonomous Drones, Counter-Drone Systems, and Future Warfare Preparedness",
                "Theatre Commands and Tri-Service Synergy for Modern Multi-Domain Operations",
                "Maritime Security in the Indian Ocean Region and Blue-Water Naval Modernization",
                "Space-Based Surveillance, Anti-Satellite Deterrence, and NavIC Sovereignty",
                "Cyber Defence and Protecting Critical National Infrastructure from State Actors",
                "Indigenous Aero-Engine R&D: Solving India's Toughest Defence Technology Challenge",
                "Defence Industrial Corridors in UP and Tamil Nadu: Catalyzing MSME Supply Chains",
                "Expanding India's Defence Exports to Friendly Partner Nations Responsibly",
                "Border Management Modernization: Smart Fencing, Sensors, and Rapid Mobility",
                "Role of Artificial Intelligence in Intelligence Fusion and Logistics",
                "Internal Security: Tackling Narco-Terrorism, Extremism, and Money Laundering",
                "Coastal Security Architecture and Fisherman Community Intelligence Networks",
                "Economic Security: Protecting Critical Minerals, Energy Routes, and Telecom Cores",
                "Civil-Military Fusion in Disaster Relief, HADR, and Dual-Use R&D",
                "Modernizing Police Forces and Forensic Science Infrastructure Across States",
                "Veterans' Welfare and Transitioning Military Talent into Industry Leadership",
                "Countering Hybrid Warfare and Foreign Information Manipulation",
                "Balancing Defence Modernization Budgets with Long-Term Economic Growth"
            )
        ),
        DiscussionCategory(
            id = 14,
            name = "Atmanirbhar Bharat",
            shortSummary = "Building domestic resilience, global competitiveness, critical supply-chain autonomy, and local-to-global value creation.",
            keyPolicies = listOf(
                "Atmanirbhar Bharat Abhiyaan five pillars (Economy, Infrastructure, System, Demography, Demand)",
                "Vocal for Local & One District One Product (ODOP)",
                "National Critical Mineral Mission & Domestic API/Bulk Drug Parks",
                "Public Procurement Preference for Make in India orders"
            ),
            verifiedFacts = listOf(
                "ODOP identifies unique agricultural, craft, and manufactured products across Indian districts for branding and export (Source: DPIIT).",
                "India is building Bulk Drug Parks and Medical Device Parks to reduce strategic import concentration (Source: Department of Pharmaceuticals).",
                "Atmanirbhar Bharat emphasizes global integration from a position of strength rather than protectionist isolation (Source: PIB / Economic Survey)."
            ),
            coreChallenges = listOf(
                "Avoiding inefficient protectionism that raises input costs for domestic exporters",
                "Import concentration in active pharmaceutical ingredients, solar wafers, and specialty chemicals",
                "Scaling quality standards of local MSMEs to match stringent global benchmarks"
            ),
            keyOpportunities = listOf(
                "Strategic autonomy in clean tech, chips, pharma APIs, and telecom equipment",
                "ODOP and GI-tagged local products creating brand equity worldwide",
                "Integrating Indian firms into resilient global supply chains as trusted partners"
            ),
            vision2047Anchor = "A self-confident, globally integrated India that designs, innovates, and produces critical technologies at world-class quality and competitive scale.",
            references = listOf("DPIIT (dpiit.gov.in)", "PIB", "Economic Survey of India", "NITI Aayog"),
            topicTitles = listOf(
                "Atmanirbhar Bharat: Strategic Resilience vs Protectionism — Where Is the Balance?",
                "One District One Product (ODOP): Taking Local Indian Craft and Agro-Goods Global",
                "Achieving Self-Reliance in Active Pharmaceutical Ingredients (APIs) and Bulk Drugs",
                "Critical Minerals and Rare Earths: Securing Supply Chains for India's Green Future",
                "Vocal for Local: Changing Consumer Mindsets Through World-Class Indian Quality",
                "Building Domestic Solar Polysilicon, Ingot, and Wafer Manufacturing Capacity",
                "Indigenous Operating Systems, Cloud Stacks, and Sovereign Digital Capabilities",
                "Self-Reliance in Edible Oils and Pulses to Cut Food Import Vulnerability",
                "Strengthening Bureau of Indian Standards (BIS) for Zero-Defect Indian Products",
                "Domestic Toy, Furniture, and Consumer Electronics Turnaround Stories",
                "Public Procurement Policies as a Launchpad for Innovative Indian Startups",
                "Indigenizing Heavy Machinery, Tunnel Boring Equipment, and Capital Goods",
                "Energy Independence by 2047: Reducing Fossil Fuel Import Dependency",
                "Building Global Indian Consumer Brands Instead of Contract Manufacturing Alone",
                "Role of Swadeshi Design Aesthetics in Global Fashion, Architecture, and Tech",
                "Strengthening Cooperative Dairy and Rural Producer Brands Across States",
                "Reducing Specialty Chemical and Battery Cell Import Dependence",
                "Developing Indigenous Open-Source Hardware and RISC-V Microprocessors",
                "How Atmanirbhar Bharat Strengthens India's Voice in Global Trade Negotiations",
                "Measuring Real Self-Reliance: Domestic Value Addition vs Final Assembly"
            )
        ),
        DiscussionCategory(
            id = 15,
            name = "Make in India",
            shortSummary = "Transforming India into a premier global manufacturing, assembly, design, and export hub across high-value industries.",
            keyPolicies = listOf(
                "Make in India 2.0 across 27 manufacturing and services sectors",
                "Production Linked Incentive (PLI) Schemes across 14 sectors",
                "National Industrial Corridor Development Programme (NICDP) smart industrial cities",
                "PM MITRA Mega Integrated Textile Region and Apparel Parks"
            ),
            verifiedFacts = listOf(
                "India has emerged as one of the world's largest mobile phone manufacturing hubs with sharp growth in electronics exports (Source: MeitY / PIB).",
                "PLI schemes link financial incentives directly to incremental sales and domestic production output (Source: DPIIT).",
                "12 new industrial smart cities under NICDP were approved to offer plug-and-play manufacturing infrastructure (Source: PIB)."
            ),
            coreChallenges = listOf(
                "Raising manufacturing's share of GDP significantly above its historical ~16-17% range",
                "Competitive industrial power tariffs, logistics speed, and predictable trade tariffs",
                "Deepening component ecosystems rather than relying purely on SKD/CKD assembly"
            ),
            keyOpportunities = listOf(
                "Global China+1 supply chain diversification into electronics, EVs, and pharma",
                "Plug-and-play industrial smart cities reducing factory setup timelines",
                "Transitioning from Make in India to Design and Innovate in India"
            ),
            vision2047Anchor = "A world-leading, green, Industry 4.0 manufacturing powerhouse contributing 25%+ of GDP with deep component ecosystems and global export leadership.",
            references = listOf("Make in India / DPIIT (dpiit.gov.in)", "NICDC (nicdc.in)", "MeitY Electronics Reports", "Economic Survey"),
            topicTitles = listOf(
                "Moving from Assembly to High Domestic Value Addition in Electronics Manufacturing",
                "Evaluating the Production Linked Incentive (PLI) Scheme: Wins and Course Corrections",
                "Industrial Smart Cities (NICDP): How Plug-and-Play Parks Attract Global Factories",
                "Making India a Global Hub for Electric Vehicles and Battery Pack Manufacturing",
                "PM MITRA Parks: Reclaiming India's Global Leadership in Textiles and Technical Fabrics",
                "Lowering Industrial Power Costs and Open-Access Green Energy for Factories",
                "From Make in India to Design in India: Capturing Higher Value Chain Margins",
                "China+1 Supply Chain Shift: What India Must Fix to Win Global Anchor Investors",
                "Zero Defect, Zero Effect (ZED): Raising Quality and Green Standards in MSMEs",
                "Shipbuilding and Marine Engineering: Reviving India's Maritime Manufacturing",
                "Aerospace Component Manufacturing and Civil Aircraft Assembly Potential",
                "Single-Window Clearances (NSWS) and Decriminalizing Minor Business Compliance",
                "Industry 4.0, IoT, and Smart Factories in Traditional Indian Manufacturing Belts",
                "Tariff Policy Reform: Balancing Input Competitiveness with Domestic Protection",
                "Special Economic Zones (SEZs) Modernization for Domestic and Export Synergy",
                "Automotive Component Exports and Precision Engineering Excellence",
                "Strengthening Industrial Testing Labs and Certification Infrastructure",
                "State-Level Manufacturing Competition: Learning from Tamil Nadu, Gujarat, and Maharashtra",
                "Worker Housing, Safety, and Skill Upgradation Around Industrial Corridors",
                "Green Steel, Green Aluminium, and Preparing Exports for Global Carbon Borders"
            )
        )
    )
}
