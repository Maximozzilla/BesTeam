package com.maximozzilla.profpm.data

/**
 * "Did you know" lessons. Each lesson pairs with a quiz module where one exists;
 * the documents lesson is standalone reference material.
 */
object LearningContent {

    fun modules(): List<LearningModule> = listOf(
        documentsLesson,
        initiatingLesson,
        planningCoreLesson,
        planningSubsidiaryLesson,
        executingLesson,
        monitoringLesson,
        closingLesson,
        agileLesson,
        businessLesson
    )

    fun byId(id: String): LearningModule? = modules().firstOrNull { it.id == id }

    /** Achievements that belong to the learning side; merged with the quiz ones. */
    val achievements = listOf(
        Achievement("scholar", "Scholar", "Complete every learning lesson."),
        Achievement("first_lesson", "Curious Mind", "Complete your first lesson.")
    )

    // -----------------------------------------------------------------
    // Standalone: documents across the project lifecycle
    // -----------------------------------------------------------------

    private val documentsLesson = LearningModule(
        id = "lesson_documents",
        title = "Project Documents Through the Lifecycle",
        subtitle = "What gets written, when, and who owns it",
        cards = listOf(
            LearningCard(
                headline = "Plans, baselines, and documents are three different things",
                body = "The project management plan holds subsidiary plans and the three baselines (scope, schedule, cost). Project documents sit outside the plan — registers, logs, and reports. Changing a baseline needs formal change control. Updating a document usually does not. Exam questions lean on this distinction constantly.",
                examTip = "If a question asks what needs a change request, check whether the item is a baseline or a document."
            ),
            LearningCard(
                headline = "Initiating produces surprisingly few documents",
                body = "Only two processes live here, so the outputs are thin: the project charter, the stakeholder register, and the first entries in the assumption log. The business case and benefits management plan already existed — they are inputs to the charter, prepared before the project was authorised.",
                examTip = "The business case is not created by the project manager and is not a project document."
            ),
            LearningCard(
                headline = "Planning generates the bulk of the paperwork",
                body = "Ten subsidiary plans (scope, requirements, schedule, cost, quality, resource, communications, risk, procurement, stakeholder engagement), plus change and configuration management plans, plus the three baselines. Alongside them come the scope statement, WBS and WBS dictionary, requirements traceability matrix, activity list, milestone list, network diagram, risk register, cost estimates, and the team charter.",
                examTip = "Ten subsidiary plans, three baselines. Worth memorising as a count — it catches out 'which of these is not a subsidiary plan' questions."
            ),
            LearningCard(
                headline = "Executing creates data, not information",
                body = "Direct and Manage Project Work produces deliverables, work performance DATA, issue log entries, and change requests. Raw data — hours booked, defects found, tasks finished — is not yet meaningful. Monitoring turns it into work performance INFORMATION, and reporting packages that into work performance REPORTS for stakeholders.",
                examTip = "Data is executing, information is monitoring, reports are what people actually read. Questions test this three-step chain often."
            ),
            LearningCard(
                headline = "Monitoring and controlling is where verification happens",
                body = "Control Quality produces quality control measurements and verified deliverables. Those verified deliverables then go to Validate Scope for customer sign-off, producing accepted deliverables. The change log records every request and its disposition, including rejections.",
                examTip = "Verified comes before accepted. Internal quality check first, customer acceptance second — never the reverse."
            ),
            LearningCard(
                headline = "Closing archives more than it creates",
                body = "The main new artefact is the final project report: performance summary, scope and quality outcomes, cost and schedule results, risk summary, and whether the expected benefits were achieved. Everything else is transfer and archival — closed procurement documentation, updated organisational process assets, and the lessons learned register folded into the organisational repository.",
                examTip = "The lessons learned register is a project document. The lessons learned repository is an organisational process asset. The register feeds the repository at closure."
            ),
            LearningCard(
                headline = "Registers versus logs",
                body = "A register holds items you analyse and plan responses for: stakeholder register, risk register, lessons learned register. A log tracks things as they happen: issue log, change log, assumption log. Rough rule — registers look forward, logs record what has already landed.",
                examTip = "Risk register is potential. Issue log is actual. A risk that occurs becomes an issue."
            ),
            LearningCard(
                headline = "Adaptive projects still produce documents",
                body = "They are just lighter and living. The product backlog replaces a fixed requirements document, the release plan replaces a detailed schedule, the definition of done replaces parts of the quality plan, and the information radiator replaces much of the status reporting. Hybrid projects run both sets side by side, which is exactly why hybrid governance is harder than either extreme.",
                examTip = "Agile does not mean no documentation. It means documentation that stays current because it is used daily."
            )
        )
    )

    // -----------------------------------------------------------------
    // Paired lessons
    // -----------------------------------------------------------------

    private val initiatingLesson = LearningModule(
        id = "lesson_initiating",
        title = "Initiating & Stakeholders",
        subtitle = "Authorisation, sponsors, and early influence",
        linkedQuizModuleId = "initiating",
        cards = listOf(
            LearningCard(
                headline = "The charter protects the project manager",
                body = "It is not paperwork for its own sake. The charter is the only document that formally grants you authority to apply organisational resources. Joining a project without one means you have responsibility without authority — which is why the correct answer to 'what do you do first' is almost always to get one created.",
                examTip = "No charter means no authorised project, regardless of how much work has already been done."
            ),
            LearningCard(
                headline = "Stakeholder influence is highest when cost of change is lowest",
                body = "At the start, stakeholders can reshape the project cheaply. As work progresses their influence drops while the cost of changing anything climbs steeply. This inverse relationship is why late requirements are so expensive and why early stakeholder identification pays for itself many times over.",
                examTip = "Identify Stakeholders is iterative. New stakeholders appear throughout, and missing one late is a classic root cause."
            ),
            LearningCard(
                headline = "The sponsor is not the customer",
                body = "The sponsor funds and champions the project inside the organisation and signs the charter. The customer receives and uses the result. Sometimes they are the same person; often they are not, and their interests can diverge sharply on scope and timing.",
                examTip = "Questions about funding and authorisation point to the sponsor. Questions about acceptance point to the customer."
            ),
            LearningCard(
                headline = "Assumptions are risks in disguise",
                body = "Every assumption logged at initiation is a statement you have chosen to believe without proof. When one turns out false, it becomes an issue immediately. Experienced project managers review the assumption log at every phase gate for exactly this reason.",
                examTip = "Constraints limit your options. Assumptions are beliefs you have not verified. Both belong in the assumption log."
            ),
            LearningCard(
                headline = "A project charter cannot be changed casually",
                body = "Because the sponsor issues it, the sponsor is the only one who can materially change it. If project objectives shift enough that the charter no longer describes reality, that is an escalation, not a change request the project manager approves.",
                examTip = "If a scenario has the PM rewriting the charter alone, that option is wrong."
            )
        )
    )

    private val planningCoreLesson = LearningModule(
        id = "lesson_planning_core",
        title = "Scope, Schedule & Budget",
        subtitle = "Baselines and how they break",
        linkedQuizModuleId = "planning_core",
        cards = listOf(
            LearningCard(
                headline = "The WBS covers 100% of the work",
                body = "Anything not in the WBS is not in the project. This is called the 100 percent rule, and it is what makes the WBS the defence against scope creep. It also means the WBS decomposes deliverables, not activities — activities come later, in Define Activities.",
                examTip = "Lowest level of the WBS is a work package. Below that you are into the activity list, which is a schedule artefact."
            ),
            LearningCard(
                headline = "The critical path has zero float, not maximum importance",
                body = "It is the longest path through the network and therefore the shortest possible duration. Activities on it have no slack — delay one day and the project slips one day. Activities off it can slip by their float without affecting the end date, which does not make them unimportant.",
                examTip = "A project can have more than one critical path. More critical paths means more risk."
            ),
            LearningCard(
                headline = "Crashing costs money, fast tracking costs certainty",
                body = "Crashing adds resources to critical path activities and always increases cost, often with diminishing returns as coordination overhead grows. Fast tracking overlaps sequential activities at no direct cost but raises the chance of rework, because later work starts on unfinished inputs.",
                examTip = "If the question says the budget is fixed, fast tracking. If it says risk must stay low, crashing."
            ),
            LearningCard(
                headline = "Contingency reserve and management reserve are not the same money",
                body = "Contingency reserve covers known-unknowns — identified risks — and sits inside the cost baseline, under the project manager's control. Management reserve covers unknown-unknowns, sits outside the baseline, and needs management approval to use. Using management reserve changes the cost baseline.",
                examTip = "Cost baseline plus management reserve equals total project budget."
            ),
            LearningCard(
                headline = "Estimates get sharper as you learn",
                body = "This is progressive elaboration. A rough order of magnitude early might be minus 25 to plus 75 percent; a definitive estimate later might be minus 5 to plus 10 percent. Being asked for a precise number on day one is a warning sign about the organisation, not a demand to be satisfied.",
                examTip = "Analogous estimating is fast, cheap, and least accurate. Bottom-up is slow, costly, and most accurate."
            )
        )
    )

    private val planningSubsidiaryLesson = LearningModule(
        id = "lesson_planning_subsidiary",
        title = "Risk, Resources & Strategy",
        subtitle = "Responses, reserves, and procurement",
        linkedQuizModuleId = "planning_subsidiary",
        cards = listOf(
            LearningCard(
                headline = "Risks have owners; unowned risks do not get managed",
                body = "Every entry in the risk register needs a named risk owner responsible for monitoring it and executing the response. A register full of risks with no owners is documentation theatre — a common real-world failure and a frequent wrong-answer trap.",
                examTip = "Risk owner monitors the risk. Response owner executes the action. They can differ."
            ),
            LearningCard(
                headline = "Five threat strategies, five opportunity mirrors",
                body = "Threats: escalate, avoid, transfer, mitigate, accept. Opportunities: escalate, exploit, share, enhance, accept. Avoid pairs with exploit (make it certain not to happen, or certain to happen), transfer pairs with share, mitigate pairs with enhance.",
                examTip = "Escalate and accept appear on both lists. The other three mirror each other."
            ),
            LearningCard(
                headline = "Transferring risk does not remove it",
                body = "Insurance, warranties, and fixed-price contracts move the financial impact to someone else. The event can still occur, you still suffer the schedule consequences, and you have now added a new risk: that the third party fails to perform.",
                examTip = "If an option says transfer eliminates the risk, it is wrong. Only avoid does that."
            ),
            LearningCard(
                headline = "Contract type decides who carries the risk",
                body = "Fixed price puts cost risk on the seller and suits well-defined scope. Cost reimbursable puts it on the buyer and suits uncertain scope. Time and materials sits in between and is best for small or short engagements where scope cannot be pinned down yet.",
                examTip = "Unclear scope plus fixed price is a recipe for change orders and disputes. That mismatch is often the hidden problem in a scenario."
            ),
            LearningCard(
                headline = "Communication channels explode as teams grow",
                body = "The formula is n(n-1)/2. Six people means 15 channels; twelve people means 66. Adding one person to a ten-person team adds ten new channels. This is the arithmetic behind keeping Agile teams small and why large projects need deliberate communication structure.",
                examTip = "Count stakeholders carefully in these questions — the PM is usually included."
            )
        )
    )

    private val executingLesson = LearningModule(
        id = "lesson_executing",
        title = "Executing & Team Leadership",
        subtitle = "Conflict, motivation, and what to do first",
        linkedQuizModuleId = "executing",
        cards = listOf(
            LearningCard(
                headline = "Collaborate beats compromise",
                body = "The five conflict modes rank in effectiveness: collaborate/problem-solve is best because it produces a genuine win-win; compromise is a lose-lose where nobody is fully satisfied; smoothing and withdrawing only postpone the conflict; forcing resolves it fast but damages the relationship.",
                examTip = "Unless the scenario signals an emergency, the answer involving confronting the problem together is correct."
            ),
            LearningCard(
                headline = "Most of the exam is about what to do NEXT",
                body = "Situational questions rarely ask what is technically correct. They ask what a competent project manager does first. Gather information before acting, address people directly before escalating, and never accept a change without running it through change control — regardless of who asked.",
                examTip = "Options that skip straight to escalation, termination, or blame are almost always wrong."
            ),
            LearningCard(
                headline = "Sponsors do not get to bypass change control",
                body = "Authority to request a change is not authority to skip its evaluation. Even a sponsor's request goes through a change request so the impact on scope, schedule, cost, quality, and risk is assessed and recorded. Implementing it directly is called scope creep even when the boss asked.",
                examTip = "Undocumented work added outside change control is gold plating or scope creep — both are errors."
            ),
            LearningCard(
                headline = "Managing quality and controlling quality are not the same",
                body = "Manage Quality is executing and audits the PROCESS — are we working the right way. Control Quality is monitoring and inspects the DELIVERABLE — is this thing correct. One produces process improvements, the other produces verified deliverables.",
                examTip = "Audit means Manage Quality. Inspect and measure means Control Quality."
            ),
            LearningCard(
                headline = "Tacit knowledge is the hard part",
                body = "Explicit knowledge — documents, code, specifications — is easy to transfer. Tacit knowledge is experience, judgement, and instinct, and it moves only through conversation, pairing, and shared work. That is why Manage Project Knowledge emphasises interaction over documentation.",
                examTip = "If a scenario is about capturing 'how we actually do it', the answer involves people talking, not a template."
            )
        )
    )

    private val monitoringLesson = LearningModule(
        id = "lesson_monitoring",
        title = "Monitoring, Controlling & Change",
        subtitle = "Earned value and the change pipeline",
        linkedQuizModuleId = "monitoring",
        cards = listOf(
            LearningCard(
                headline = "Three numbers drive all earned value maths",
                body = "Planned value (what you planned to have earned by now), earned value (the budgeted value of work actually done), and actual cost (what you spent). Everything else derives from these: CV = EV minus AC, SV = EV minus PV, CPI = EV over AC, SPI = EV over PV.",
                examTip = "Variance means subtract. Index means divide. Negative variance or an index below 1.0 is always bad news."
            ),
            LearningCard(
                headline = "Verified is not accepted",
                body = "Control Quality produces verified deliverables — internally checked as correct. Validate Scope produces accepted deliverables — formally signed off by the customer. Sending unverified work straight to the customer for acceptance is a sequencing error the exam tests repeatedly.",
                examTip = "Control Quality first, Validate Scope second. Remember: quality before acceptance."
            ),
            LearningCard(
                headline = "Rejected changes still get recorded",
                body = "The change log captures every request and its disposition: approved, rejected, or deferred. Rejections matter most, because six months later someone will insist the change was agreed. The log is the audit trail that settles it.",
                examTip = "A change request is not a change until the change control board approves it."
            ),
            LearningCard(
                headline = "Control thresholds prevent management by twitch",
                body = "The cost and schedule management plans define how far a variance may drift before action is required — often 10 percent either way. Without thresholds, teams either overreact to noise or ignore real drift until it is unrecoverable.",
                examTip = "If a question gives a variance and a threshold, compare them before choosing any corrective action."
            ),
            LearningCard(
                headline = "Preventive, corrective, and defect repair are different",
                body = "Corrective action realigns performance with the plan after a deviation. Preventive action reduces the chance of a future deviation. Defect repair fixes a non-conforming component. All three flow through integrated change control as change requests.",
                examTip = "Already happened means corrective. Might happen means preventive."
            )
        )
    )

    private val closingLesson = LearningModule(
        id = "lesson_closing",
        title = "Closing the Project",
        subtitle = "Why cancelled projects still get closed",
        linkedQuizModuleId = "closing",
        cards = listOf(
            LearningCard(
                headline = "Cancellation is not an excuse to skip closing",
                body = "Whether a project finishes successfully, is terminated for cause, or has its funding pulled, Close Project or Phase runs. Records are archived, procurements are closed, resources are released, and the reason for termination is documented. Skipping it destroys the organisation's ability to learn from the failure.",
                examTip = "Any question where a project ends early still has closing activities as the correct answer."
            ),
            LearningCard(
                headline = "Lessons learned are captured continuously, not at the end",
                body = "The lessons learned register is created early and updated throughout the project. Waiting until closure means capturing only what people still remember, which is the recent and the dramatic. At closure the register is transferred into the organisational repository.",
                examTip = "Register is the project document. Repository is the organisational asset."
            ),
            LearningCard(
                headline = "Release resources deliberately",
                body = "Team members need performance feedback, a formal release, and often help transitioning to the next assignment. Quietly reassigning people mid-closure leaves administrative work unfinished and damages your ability to recruit good people for the next project.",
                examTip = "Formal release comes after closure activities, not before."
            ),
            LearningCard(
                headline = "Handover includes the people who will operate it",
                body = "Transferring the product means transferring the ability to run it: documentation, training, support arrangements, and a defined operational owner. A technically complete system with no trained operator has not really been delivered.",
                examTip = "Transition requirements should have been planned during Define Scope, not improvised at the end."
            ),
            LearningCard(
                headline = "Success is measured against benefits, not deliverables",
                body = "The final report asks whether the expected benefits were achieved, not just whether the outputs shipped. A project delivered perfectly on time and budget that produces none of the promised savings has met its constraints and missed its purpose.",
                examTip = "Benefits often materialise after closure, which is why the benefits management plan names an owner who outlasts the project."
            )
        )
    )

    private val agileLesson = LearningModule(
        id = "lesson_agile",
        title = "Agile & Hybrid",
        subtitle = "Adaptive delivery and where it fits",
        linkedQuizModuleId = "agile",
        cards = listOf(
            LearningCard(
                headline = "Agile fixes time and cost, and lets scope flex",
                body = "Predictive work fixes scope and estimates the time and cost needed. Adaptive work inverts the triangle: the Sprint length and team are fixed, and how much gets delivered varies. This single inversion explains most of the differences in how the two are governed.",
                examTip = "If a scenario has a fixed deadline and uncertain requirements, adaptive or hybrid is usually the right answer."
            ),
            LearningCard(
                headline = "Velocity is a forecast, never a target",
                body = "The moment velocity becomes a performance target, teams inflate estimates and it stops measuring anything. It is team-specific, so comparing velocity between teams is meaningless. Use it to forecast a range of likely completion dates, nothing more.",
                examTip = "Average recent Sprints, divide remaining points, and present a range rather than a date."
            ),
            LearningCard(
                headline = "Self-organising does not mean unmanaged",
                body = "The team decides HOW to do the work and who picks up what. The Product Owner still decides WHAT is most valuable, and organisational constraints still apply. A project manager who assigns daily tasks to a self-organising team keeps it dependent and slow.",
                examTip = "Coaching the team toward self-selection beats assigning the work, even when assigning is faster today."
            ),
            LearningCard(
                headline = "The Sprint Goal protects the Sprint",
                body = "It gives the team a coherent objective and a basis for saying no to mid-Sprint additions. New requests go to the Product Backlog for ordering. Only in genuinely exceptional cases is a Sprint cancelled, and only the Product Owner can do that.",
                examTip = "Mid-Sprint scope requests almost always belong in the backlog, not the current Sprint."
            ),
            LearningCard(
                headline = "Hybrid is the common real-world answer",
                body = "Most organisations run neither pure approach. Regulatory milestones, hardware lead times, and fixed-price contracts get predictive treatment; uncertain software features get adaptive treatment. The exam favours hybrid whenever a scenario mixes fixed constraints with genuine uncertainty.",
                examTip = "Agile work can still feed earned value by baselining at release level and treating accepted scope as earned value."
            )
        )
    )

    private val businessLesson = LearningModule(
        id = "lesson_business_env",
        title = "Business Environment & Ethics",
        subtitle = "Benefits, governance, and professional conduct",
        linkedQuizModuleId = "business_env",
        cards = listOf(
            LearningCard(
                headline = "Delivering outputs is not delivering value",
                body = "Outputs are what the project produces. Outcomes are the changes those outputs enable. Benefits are the measurable improvements the organisation gains. A project can nail the output and still deliver zero benefit if nobody adopts the result.",
                examTip = "If a scenario says the deliverable shipped but savings never appeared, the gap is benefits realisation, not project failure."
            ),
            LearningCard(
                headline = "Compliance is never a negotiable requirement",
                body = "When a regulation applies, the question is not whether to comply but how to absorb the impact. Assess scope, schedule, cost, and risk, then raise a change request. Deferring compliance to a later release is not a legitimate option the exam will reward.",
                examTip = "Regulations are enterprise environmental factors. You work within them; you do not change them."
            ),
            LearningCard(
                headline = "Disclose conflicts of interest, even trivial-looking ones",
                body = "The PMI Code of Ethics rests on responsibility, respect, fairness, and honesty. A gift from a bidding vendor does not need to actually influence you to be a problem — the appearance of influence is enough. Decline and disclose.",
                examTip = "Answers involving quiet acceptance or non-disclosure are always wrong on ethics questions, whatever the local custom."
            ),
            LearningCard(
                headline = "Report your own mistakes promptly",
                body = "Honesty and responsibility require disclosing errors you caused, including estimating errors that create overruns. Absorbing an overrun quietly from reserve to avoid an awkward conversation is an ethics violation, not discretion.",
                examTip = "On the exam, the uncomfortable transparent option is the correct one."
            ),
            LearningCard(
                headline = "When the business case dies, escalate",
                body = "If market conditions, a competitor, or a strategy shift make the justification obsolete, the continue-or-terminate decision belongs to the sponsor and governance body. The project manager's job is to surface it with analysis, promptly — not to decide alone and not to quietly finish.",
                examTip = "Governance owns continue-or-kill decisions. The PM owns raising them."
            )
        )
    )
}
