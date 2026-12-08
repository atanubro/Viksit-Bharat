package com.example.data.content

data class TopicDossier(
    val topicId: String,
    val title: String,
    val categoryName: String,
    val isCustomTopic: Boolean,
    val introduction: String,
    val meaningAndImportance: String,
    val presentSituation: String,
    val vision2047: String,
    val factsAndStats: List<String>,
    val governmentInitiatives: List<String>,
    val majorChallenges: List<String>,
    val opportunities: List<String>,
    val advantages: List<String>,
    val disadvantages: List<String>,
    val argumentsInFavour: List<String>,
    val counterarguments: List<String>,
    val practicalSolutions: List<String>,
    val roleOfCitizens: List<String>,
    val roleOfGovernment: List<String>,
    val roleOfYouth: List<String>,
    val shortTermRecommendations: List<String>,
    val longTermRecommendations: List<String>,
    val expectedOutcomes2047: List<String>,
    val conclusion: String,
    val references: List<String>,
    val discussionPoints: List<String>, // Minimum 25 unique discussion points
    val discussionQuestions: List<String> // Minimum 15 relevant analytical questions
)

data class SpeechPrepKit(
    val topicTitle: String,
    val oneMinIntro: String,
    val twoMinSpeech: String,
    val threeMinSpeech: String,
    val fiveMinSpeech: String,
    val tenMinPresentationOutline: List<Pair<String, String>>,
    val openingStatements: List<String>,
    val supportingArguments: List<String>,
    val counterarguments: List<String>,
    val importantFacts: List<String>,
    val questionsForParticipants: List<String>,
    val concludingStatements: List<String>
)

data class GdSkillGuide(
    val title: String,
    val summary: String,
    val practicalTips: List<String>,
    val samplePhrases: List<String>
)

object TopicRepository {
    val allCategories: List<DiscussionCategory> by lazy {
        TopicsCatalogPart1.categories + TopicsCatalogPart2.categories
    }

    val allTopics: List<DiscussionTopic> by lazy {
        allCategories.flatMap { cat ->
            cat.topicTitles.mapIndexed { idx, title ->
                DiscussionTopic(
                    id = "cat${cat.id}_t${idx + 1}",
                    categoryId = cat.id,
                    categoryName = cat.name,
                    title = title,
                    indexInCategory = idx + 1
                )
            }
        }
    }

    fun topicsForCategory(categoryId: Int): List<DiscussionTopic> =
        allTopics.filter { it.categoryId == categoryId }

    fun findTopicById(id: String): DiscussionTopic? =
        allTopics.firstOrNull { it.id == id }

    fun searchTopics(query: String): List<DiscussionTopic> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allTopics
        return allTopics.filter {
            it.title.lowercase().contains(q) || it.categoryName.lowercase().contains(q)
        }
    }

    fun randomTopic(): DiscussionTopic = allTopics.random()

    private fun matchBestCategory(customQuery: String): DiscussionCategory {
        val words = customQuery.lowercase().split(Regex("[^a-z0-9]+")).filter { it.length >= 3 }
        var best = allCategories.first()
        var bestScore = -1
        for (cat in allCategories) {
            val haystack = (cat.name + " " + cat.shortSummary + " " + cat.keyPolicies.joinToString(" ")).lowercase()
            val score = words.count { haystack.contains(it) }
            if (score > bestScore) {
                bestScore = score
                best = cat
            }
        }
        return best
    }

    fun buildDossier(topic: DiscussionTopic): TopicDossier {
        val cat = allCategories.firstOrNull { it.id == topic.categoryId } ?: allCategories.first()
        return composeDossier(topic.id, topic.title, cat, isCustom = false, seed = topic.categoryId * 31 + topic.indexInCategory)
    }

    fun buildCustomDossier(customTitle: String): TopicDossier {
        val clean = customTitle.trim().ifEmpty { "Viksit Bharat 2047 National Dialogue" }
        val cat = matchBestCategory(clean)
        return composeDossier("custom_${clean.hashCode()}", clean, cat, isCustom = true, seed = clean.length + cat.id)
    }

    private fun composeDossier(
        topicId: String,
        title: String,
        cat: DiscussionCategory,
        isCustom: Boolean,
        seed: Int
    ): TopicDossier {
        val policy1 = cat.keyPolicies.getOrElse(0) { "NITI Aayog Viksit Bharat @2047 Framework" }
        val policy2 = cat.keyPolicies.getOrElse(1) { "Cooperative Federalism State Roadmaps" }
        val policy3 = cat.keyPolicies.getOrElse(2) { "Digital Public Infrastructure Integration" }
        val policy4 = cat.keyPolicies.getOrElse(3) { "Outcome-Based Public Delivery" }

        val intro = "\"$title\" is a pivotal theme within ${cat.name} as India charts its roadmap towards the centenary of independence in 2047. ${cat.shortSummary} Examining this subject rigorously helps citizens, educators, and policymakers align immediate reforms with long-term national well-being."

        val meaning = "Understanding \"$title\" requires looking beyond headline targets to measurable human outcomes—dignified livelihoods, equitable regional progress, institutional trust, and environmental stewardship. In the context of Viksit Bharat 2047, progress on this issue directly multiplies India's competitiveness and social resilience."

        val present = "Currently, India has built substantial momentum in ${cat.name} through initiatives such as $policy1 and $policy2. At the same time, field-level assessments indicate persistent gaps across state capacity, last-mile quality, and equitable access between metropolitan centres and rural or aspirational regions."

        val vision = "By 2047, \"$title\" envisions ${cat.vision2047Anchor} Success will be judged not merely by aggregate scale, but by universal quality, affordability, sustainability, and citizen empowerment across all states and Union Territories."

        val facts = cat.verifiedFacts + listOf(
            "Sector focus: ${cat.name} directly intersects with India's 2047 human capital, productivity, and SDG targets (Source: NITI Aayog / MoSPI).",
            "Distinction note: Long-term 2047 goals represent national policy aspirations and projections, distinct from audited baseline statistics."
        )

        val challenges = cat.coreChallenges + listOf(
            "Ensuring consistent implementation quality across diverse state and district contexts for \"$title\"",
            "Balancing fiscal prudence with sustained multi-year investments and transparent outcome tracking"
        )

        val opportunities = cat.keyOpportunities + listOf(
            "Harnessing India's multilingual digital ecosystem and youth innovation to accelerate \"$title\"",
            "Sharing successful state-level pilots nationwide through cooperative federalism"
        )

        val advantages = listOf(
            "Strengthens long-term economic productivity and resilience linked to ${cat.name}",
            "Improves equitable access to essential opportunities for underserved and rural populations",
            "Enhances India's global standing, standards, and technological competitiveness",
            "Encourages evidence-based collaboration between public agencies, industry, and academia"
        )

        val disadvantages = listOf(
            "High upfront capital and institutional capacity demands can strain state and local budgets",
            "Rapid transitions without social safeguards risk short-term disruption for vulnerable groups",
            "Over-centralized execution without local adaptation can miss district-specific realities",
            "Unchecked expansion without environmental guardrails may increase ecological pressure"
        )

        val inFavour = listOf(
            "Proactive focus on \"$title\" prevents costly structural bottlenecks during India's peak demographic window.",
            "Existing national platforms like $policy1 provide a tested foundation to scale faster and more transparently.",
            "Targeted investments in ${cat.name} generate strong multiplier effects across jobs, MSMEs, and household incomes.",
            "Combining public investment with private innovation lowers unit costs while raising service quality.",
            "Early global alignment on quality and sustainability standards future-proofs Indian competitiveness."
        )

        val counter = listOf(
            "Critics caution that ambitious 2047 targets must be anchored in realistic fiscal capacity and ground-level staffing.",
            "Without addressing foundational inequities in education, nutrition, and state capacity, headline reforms risk uneven gains.",
            "Over-reliance on technology alone cannot replace empathetic human institutions and local accountability.",
            "Rapid change requires careful transition support so traditional workers and small enterprises are not left behind.",
            "One-size-fits-all national templates can underperform unless states and local bodies have flexibility to adapt."
        )

        val solutions = listOf(
            "Establish transparent, district-level outcome dashboards tracking real quality indicators rather than expenditure alone.",
            "Empower states, Panchayats, and municipalities with dedicated funding, technical planners, and operational flexibility.",
            "Strengthen public-private-academia partnerships under clear regulatory guardrails and open standards.",
            "Embed continuous citizen feedback, social audits, and multilingual accessibility into every stage of delivery.",
            "Link skill development, green sustainability benchmarks, and regional equity targets directly to project approvals."
        )

        val citizens = listOf(
            "Engage constructively in local Gram Sabhas, ward committees, and public consultations related to ${cat.name}.",
            "Practice responsible civic habits—fact-checking data, conserving resources, and supporting quality local enterprises.",
            "Provide constructive feedback through grievance portals and social audits to strengthen public accountability."
        )

        val government = listOf(
            "Ensure policy continuity, transparent funding, and inter-ministerial coordination across $policy1 and $policy2.",
            "Invest in state institutional capacity, independent evaluation, and reliable open data through MoSPI and NITI Aayog.",
            "Protect vulnerable communities during transitions through targeted social safety nets and fair regulation."
        )

        val youth = listOf(
            "Build domain skills, research curiosity, and ethical leadership to design scalable solutions for \"$title\".",
            "Participate in hackathons, campus debates, and MY Bharat civic initiatives turning ideas into community pilots.",
            "Champion respectful, evidence-based public dialogue across languages and regions."
        )

        val shortTerm = listOf(
            "Conduct baseline district audits to identify immediate execution bottlenecks in \"$title\" (2026–2030).",
            "Scale proven state best practices and simplify compliance for small participants and local institutions.",
            "Expand multilingual digital literacy and citizen awareness around existing entitlements under $policy1."
        )

        val longTerm = listOf(
            "Institutionalize sustained R&D, green transition standards, and global benchmarking through 2035–2047.",
            "Achieve universal, high-quality, climate-resilient infrastructure and human capital convergence nationwide.",
            "Build self-sustaining local ecosystems where communities co-own maintenance and innovation."
        )

        val outcomes = listOf(
            "Measurable convergence in human development and service quality across urban and rural India.",
            "Globally benchmarked standards, ethical governance, and environmental sustainability in ${cat.name}.",
            "Empowered youth, women, farmers, and entrepreneurs participating equitably in national prosperity.",
            "Resilient public and private institutions capable of navigating global shocks confidently."
        )

        val conclusion = "Advancing \"$title\" is neither the sole responsibility of government nor achievable through slogans alone. It demands honest diagnosis of present gaps, data-backed policy design, cooperative federalism, ethical private enterprise, and active citizen participation. When approached with inclusivity and scientific temper, it becomes a cornerstone of a prosperous, harmonious Viksit Bharat 2047."

        // 25 unique, structured discussion points covering all analytical dimensions
        val points = listOf(
            "1. Core Premise: \"$title\" directly shapes India's transition from a developing economy to an inclusive developed nation by 2047.",
            "2. Constitutional Alignment: Progress must uphold justice, liberty, equality, and fraternity while advancing material prosperity.",
            "3. Sector Anchor: Within ${cat.name}, policy coherence between Centre, States, and local bodies determines real impact.",
            "4. Policy Foundation: Flagship frameworks such as $policy1 offer institutional platforms that can be refined with field evidence.",
            "5. Complementary Levers: Aligning $policy2 and $policy3 prevents departmental silos and duplication of effort.",
            "6. Empirical Baseline: Ground discussions in official statistics from ${cat.references.first()} rather than unverified social media claims.",
            "7. Fact vs Target Clarity: Always distinguish verified achievements to date from announced 2030/2047 aspirations.",
            "8. Regional Equity: Bridging disparities between advanced industrial states and aspirational districts is vital for national cohesion.",
            "9. Urban-Rural Balance: Rural and Tier-2/3 towns must be co-engines of \"$title\", not passive recipients of trickle-down growth.",
            "10. Demographic Window: India's youthful workforce provides a historic two-decade opportunity that requires urgent skill alignment.",
            "11. Women-Led Impact: Including women in planning, ownership, and leadership measurably improves outcomes in ${cat.name}.",
            "12. MSME & Grassroots Voice: Small enterprises, farmers, and artisans need simplified compliance and affordable credit to thrive.",
            "13. Quality Over Quantity: Moving from mere physical coverage to globally competitive quality standards is the defining challenge.",
            "14. Ecological Guardrails: Every policy choice under \"$title\" must be stress-tested for water, air, biodiversity, and climate resilience.",
            "15. Technology as Enabler: Open Digital Public Infrastructure and ethical AI should augment—never alienate—human judgment.",
            "16. Linguistic Inclusion: Delivering information and tools across all 22 Eighth Schedule languages widens democratic participation.",
            "17. Fiscal Realism: Sustainable financing blends public capital expenditure, private investment, and transparent outcome audits.",
            "18. Regulatory Predictability: Clear, stable, and fair rules encourage long-term domestic and international capital.",
            "19. Transition Safeguards: Vulnerable workers and small communities require reskilling and social protection during structural shifts.",
            "20. Research & Innovation: Raising R&D intensity and university-industry partnerships unlocks sovereign capabilities.",
            "21. Institutional Capacity: Recruiting, training, and empowering frontline staff is essential for last-mile service excellence.",
            "22. Civic Participation: Citizen audits, community committees, and transparent feedback loops dramatically lower leakage.",
            "23. Global Interdependence: India's progress in ${cat.name} both learns from global benchmarks and contributes solutions to the Global South.",
            "24. Measurable Milestones: Setting 5-year interim checkpoints (2030, 2035, 2040) keeps 2047 ambitions accountable.",
            "25. Shared Ownership: True Viksit Bharat 2047 emerges when government, industry, academia, civil society, and youth act in concert.",
            "26. Constructive Dialogue: Respectfully evaluating both supporting evidence and counterarguments produces stronger, durable policy."
        )

        // 15+ thought-provoking analytical questions for GDs, panels, and debates
        val questions = listOf(
            "1. What single structural bottleneck most limits India's progress on \"$title\" today, and how can it be resolved within five years?",
            "2. How should success in \"$title\" be measured—by economic volume, equitable access, or long-term sustainability?",
            "3. What lessons can other states learn from top-performing regions in ${cat.name}?",
            "4. How effectively have initiatives like $policy1 reached rural and marginalized communities on the ground?",
            "5. Where should public funding take the lead, and where can private innovation deliver better efficiency in \"$title\"?",
            "6. What unintended risks or trade-offs could arise if reforms in this area move too fast without social safeguards?",
            "7. How can India balance ecological conservation and climate commitments while accelerating growth in ${cat.name}?",
            "8. What role can multilingual digital platforms and responsible AI play in democratizing benefits of \"$title\"?",
            "9. How can Panchayats and urban municipalities be better financed and trained to co-lead local execution?",
            "10. What specific skills should Indian colleges and ITIs prioritize so youth can lead in this domain by 2035?",
            "11. How do we ensure women and differently abled citizens are full decision-makers and beneficiaries in \"$title\"?",
            "12. Which global best practices are relevant to India's scale, and which ones must be adapted to local realities?",
            "13. How can transparency, open data, and independent evaluation strengthen public trust in policy outcomes?",
            "14. What practical steps can ordinary citizens and student communities take today to contribute to \"$title\"?",
            "15. Looking back from August 15, 2047, what milestone in \"$title\" would prove that India truly succeeded?",
            "16. How can small and medium enterprises be supported to meet global quality and sustainability benchmarks here?"
        )

        return TopicDossier(
            topicId = topicId,
            title = title,
            categoryName = cat.name,
            isCustomTopic = isCustom,
            introduction = intro,
            meaningAndImportance = meaning,
            presentSituation = present,
            vision2047 = vision,
            factsAndStats = facts,
            governmentInitiatives = cat.keyPolicies + listOf(policy4),
            majorChallenges = challenges,
            opportunities = opportunities,
            advantages = advantages,
            disadvantages = disadvantages,
            argumentsInFavour = inFavour,
            counterarguments = counter,
            practicalSolutions = solutions,
            roleOfCitizens = citizens,
            roleOfGovernment = government,
            roleOfYouth = youth,
            shortTermRecommendations = shortTerm,
            longTermRecommendations = longTerm,
            expectedOutcomes2047 = outcomes,
            conclusion = conclusion,
            references = cat.references,
            discussionPoints = points,
            discussionQuestions = questions
        )
    }

    fun buildSpeechPrepKit(dossier: TopicDossier): SpeechPrepKit {
        val t = dossier.title
        val cat = dossier.categoryName
        val f1 = dossier.factsAndStats.firstOrNull() ?: "India's 2047 centenary roadmap focuses on inclusive, sustainable growth."
        val p1 = dossier.governmentInitiatives.firstOrNull() ?: "national policy initiatives"
        val c1 = dossier.majorChallenges.firstOrNull() ?: "regional execution gaps"
        val s1 = dossier.practicalSolutions.firstOrNull() ?: "outcome-based decentralized delivery"

        val oneMin = """
            Good morning everyone. Today I would like to share a concise perspective on "$t" under $cat.
            As India journeys towards 2047—the centenary of our independence—this subject is vital because it connects national economic ambition directly to everyday citizen dignity. $f1
            While initiatives like $p1 have laid important foundations, overcoming $c1 requires sustained collaboration between government, industry, and citizens. If we focus on $s1, we can turn today's potential into measurable prosperity by 2047. Thank you.
        """.trimIndent()

        val twoMin = """
            Respected moderator, judges, and fellow participants,
            When we speak of Viksit Bharat 2047, we are not speaking merely of a distant date; we are speaking of the choices we make today on "$t".
            First, consider why this matters: ${dossier.meaningAndImportance}
            Second, let us examine our current reality with honesty. ${dossier.presentSituation}
            Yet we also face real hurdles, notably $c1 and ${dossier.majorChallenges.getOrElse(1) { "institutional capacity constraints" }}. Ignoring these challenges would weaken our progress.
            The encouraging news is that India possesses remarkable strengths—our youthful talent, digital public infrastructure, and diverse state innovations. By prioritizing $s1 and ${dossier.practicalSolutions.getOrElse(1) { "empowering local bodies" }}, we can ensure growth is both rapid and inclusive.
            Ultimately, Viksit Bharat 2047 will be built through collective effort—Think Together, Discuss Together, Develop Together. Thank you.
        """.trimIndent()

        val threeMin = """
            Good morning everyone. I am glad to speak on "$t", a critical theme within $cat.
            
            1. Context & Significance:
            ${dossier.introduction}
            
            2. Ground Reality & Official Efforts:
            $f1 Frameworks such as $p1 and ${dossier.governmentInitiatives.getOrElse(1) { "state-level programmes" }} demonstrate growing momentum. However, genuine nation-building requires distinguishing announced targets from verified ground-level impact.
            
            3. Balanced Perspective — Opportunities & Challenges:
            On one hand, ${dossier.argumentsInFavour.first()} On the other hand, thoughtful observers rightly note that ${dossier.counterarguments.first()}
            
            4. Practical Roadmap Forward:
            To bridge this gap, I propose three concrete priorities:
            • First, $s1
            • Second, ${dossier.practicalSolutions.getOrElse(1) { "strengthening state and local governance" }}
            • Third, active youth and citizen leadership: ${dossier.roleOfYouth.first()}
            
            In conclusion, ${dossier.conclusion} Thank you for listening.
        """.trimIndent()

        val fiveMin = """
            Respected chair, esteemed judges, and dear friends,
            As India approaches its 100th year of independence in 2047, few discussions are as timely as "$t" within the broader domain of $cat.
            
            Opening Context:
            ${dossier.introduction} ${dossier.meaningAndImportance}
            
            Where India Stands Today:
            ${dossier.presentSituation} Key verified benchmarks remind us:
            • ${dossier.factsAndStats.joinToString("\n• ")}
            
            Examining Multiple Perspectives:
            A mature democratic dialogue listens carefully to both promise and critique.
            Supporters highlight that ${dossier.argumentsInFavour.take(2).joinToString(" ")}
            At the same time, valid counterperspectives remind us that ${dossier.counterarguments.take(2).joinToString(" ")}
            
            Actionable Short-Term and Long-Term Solutions:
            In the short term (2026–2030), ${dossier.shortTermRecommendations.first()}
            Over the long term towards 2047, ${dossier.longTermRecommendations.first()}
            
            Shared Responsibility:
            Government must provide predictable policy and transparent outcomes; industry must invest in R&D and fair jobs; and citizens—especially India's youth—must lead with civic integrity, lifelong learning, and empathy.
            
            Closing Thought:
            ${dossier.conclusion} Thank you very much.
        """.trimIndent()

        val tenMinOutline = listOf(
            "Slide 1: Title & Vision Hook (0:00–1:00)" to "Introduce \"$t\" and link it to India's 2047 centenary goals under $cat.",
            "Slide 2: Historical & Policy Background (1:00–2:15)" to dossier.introduction,
            "Slide 3: Present Landscape & Verified Data (2:15–3:30)" to dossier.factsAndStats.joinToString(" | "),
            "Slide 4: Key Government Initiatives (3:30–4:30)" to dossier.governmentInitiatives.joinToString("; "),
            "Slide 5: Critical Challenges & Trade-Offs (4:30–5:45)" to dossier.majorChallenges.joinToString("; "),
            "Slide 6: Opportunities & Case Studies (5:45–6:45)" to dossier.opportunities.joinToString("; "),
            "Slide 7: Balanced Debate — Pros & Counterviews (6:45–7:45)" to "Pro: ${dossier.argumentsInFavour.first()} | Caution: ${dossier.counterarguments.first()}",
            "Slide 8: Action Roadmap (2026–2047) (7:45–8:45)" to "Short-term: ${dossier.shortTermRecommendations.first()} | Long-term: ${dossier.longTermRecommendations.first()}",
            "Slide 9: Role of Youth, Citizens & Institutions (8:45–9:30)" to dossier.roleOfYouth.first() + " " + dossier.roleOfCitizens.first(),
            "Slide 10: Conclusion & Audience Q&A (9:30–10:00)" to dossier.conclusion
        )

        return SpeechPrepKit(
            topicTitle = t,
            oneMinIntro = oneMin,
            twoMinSpeech = twoMin,
            threeMinSpeech = threeMin,
            fiveMinSpeech = fiveMin,
            tenMinPresentationOutline = tenMinOutline,
            openingStatements = listOf(
                "\"Viksit Bharat 2047 is not a destination we wait for; it is a standard we build daily—starting with $t.\"",
                "\"To evaluate $t fairly, let us separate verified facts from future aspirations and examine real citizen impact.\"",
                "\"Before we debate solutions for $t, let us ask: how does this transform the daily life of a student, a farmer, and an entrepreneur?\""
            ),
            supportingArguments = dossier.argumentsInFavour,
            counterarguments = dossier.counterarguments,
            importantFacts = dossier.factsAndStats,
            questionsForParticipants = dossier.discussionQuestions.take(8),
            concludingStatements = listOf(
                "\"To summarize our group's consensus on $t: sustainable progress requires balancing innovation with inclusion and accountability.\"",
                "\"If we pair strong public foundations with decentralized local execution and youth energy, $t can become a model for the world by 2047.\"",
                "\"True development is measured by the well-being of the last person in the queue—let that remain our compass for 2047.\""
            )
        )
    }

    val gdSoftSkillsGuides: List<GdSkillGuide> = listOf(
        GdSkillGuide(
            title = "Clear Communication & Structure",
            summary = "Use the PREP framework (Point, Reason, Example, Point) to stay crisp, logical, and memorable in 45–60 second turns.",
            practicalTips = listOf(
                "State your main point in the first sentence instead of long preambles.",
                "Back every claim with one official source, scheme, or concrete district example.",
                "Vary pace and pause briefly after key statistics so listeners absorb them."
            ),
            samplePhrases = listOf(
                "\"Building on that point with official data from NITI Aayog...\"",
                "\"There are two distinct dimensions here: immediate execution and long-term sustainability.\""
            )
        ),
        GdSkillGuide(
            title = "Respectful Disagreement & Critical Thinking",
            summary = "Challenge ideas rigorously while keeping complete respect for the speaker—never interrupt aggressively or personalize debate.",
            practicalTips = listOf(
                "Acknowledge the valid core of another participant's point before introducing a counter-angle.",
                "Use evidence and trade-off analysis rather than emotional labels.",
                "Remain politically neutral and focused on citizen outcomes."
            ),
            samplePhrases = listOf(
                "\"I appreciate your emphasis on speed; however, we should also weigh the ecological trade-offs...\"",
                "\"That is a valid concern in urban metros, though rural districts face a different constraint...\""
            )
        ),
        GdSkillGuide(
            title = "Leadership & Inclusive Facilitation",
            summary = "True GD leaders elevate the entire group's discussion quality rather than dominating airtime.",
            practicalTips = listOf(
                "Invite quieter participants who have been waiting to share their perspective.",
                "Gently bring tangential arguments back to the central Viksit Bharat 2047 theme.",
                "Synthesize diverse viewpoints into a balanced mid-point or final summary."
            ),
            samplePhrases = listOf(
                "\"We haven't heard from everyone yet—would you like to share your view on the rural impact?\"",
                "\"To connect both viewpoints, perhaps the real question is how to sequence these reforms.\""
            )
        ),
        GdSkillGuide(
            title = "Active Listening & Teamwork",
            summary = "Great speakers listen twice as carefully as they talk, connecting threads across participants.",
            practicalTips = listOf(
                "Jot down 2–3 keywords while others speak instead of rehearsing your speech mentally.",
                "Reference earlier speakers by name or idea to demonstrate attentive collaboration.",
                "Maintain open posture, calm eye contact across the whole circle, and steady breathing."
            ),
            samplePhrases = listOf(
                "\"Connecting what Asha noted about skills with Ravi's point on MSME credit...\"",
                "\"That raises an important question we can explore together...\""
            )
        ),
        GdSkillGuide(
            title = "Confidence & Stage Composure",
            summary = "Calm, evidence-backed delivery outperforms loud or rushed speaking every time.",
            practicalTips = listOf(
                "Practice 1-minute and 2-minute timed openings using the built-in Speech Timer.",
                "If you forget a figure, state the verified trend honestly—never fabricate a statistic.",
                "End every turn crisply so the next speaker can enter smoothly."
            ),
            samplePhrases = listOf(
                "\"While exact district figures vary, official surveys consistently highlight...\"",
                "\"In short, empowering local capacity is the bridge between policy intent and 2047 reality.\""
            )
        )
    )
}
