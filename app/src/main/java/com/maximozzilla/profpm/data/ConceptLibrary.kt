package com.maximozzilla.profpm.data

import java.util.Locale

/**
 * Backs the "i" popup on each answer option.
 *
 * Options in this app are almost always named processes, tools, or terms, so the
 * library is keyed on the normalised option text. That means QuestionBank needs no
 * per-option annotation — add a question and its options resolve automatically.
 *
 * Normalisation strips case, anything after a slash, parenthesised suffixes, and
 * trailing punctuation, so "Control Scope / Monitor Scope" and "Control Costs"
 * both resolve. Anything unmatched falls back to the question explanation.
 */
object ConceptLibrary {

    fun lookup(optionText: String): Concept? {
        val key = normalise(optionText)
        if (key.isEmpty()) return null
        // Exact match only: sentence-style options must not borrow an unrelated note.
        return entries[key]
    }

    private fun normalise(raw: String): String {
        var s = raw.lowercase(Locale.US).trim()
        s = s.substringBefore(" / ")
        s = s.substringBefore(" (")
        s = s.trimEnd('.', ',', ';', ':', '!', '?')
        return s.trim()
    }

    private fun c(vararg keys: String, title: String, body: String): List<Pair<String, Concept>> {
        val concept = Concept(title, body)
        return keys.map { it to concept }
    }

    private val entries: Map<String, Concept> = listOf(
        // ---- Integration -------------------------------------------------
        c("project charter", "charter", title = "Project Charter",
            body = "The document that formally authorises the project and gives the project manager authority to use organisational resources. Issued by the sponsor, not the PM. Without it, there is no project."),
        c("project management plan", title = "Project Management Plan",
            body = "The approved, integrated plan describing how the project is executed, monitored, and closed. It holds all subsidiary plans and the three baselines. It is a planning output, never an initiating one."),
        c("assumption log", title = "Assumption Log",
            body = "Records assumptions and constraints from initiation onward. Assumptions that turn out to be false are one of the most common sources of project risk, which is why the log stays live all the way to closure."),
        c("direct and manage project work", title = "Direct and Manage Project Work",
            body = "The core executing process: performing the planned work and implementing approved change requests. Produces deliverables, work performance data, and issue log updates."),
        c("manage project knowledge", title = "Manage Project Knowledge",
            body = "Executing process covering both explicit knowledge (documents) and tacit knowledge (experience, know-how). Its whole purpose is that learning survives the project."),
        c("monitor and control project work", title = "Monitor and Control Project Work",
            body = "Tracks, reviews, and reports overall progress against the plan. Converts raw work performance data into work performance information and reports."),
        c("perform integrated change control", "assess changes", title = "Perform Integrated Change Control",
            body = "Every change request goes through here, no matter who raised it. Impacts on scope, schedule, cost, quality, resources, and risk are assessed together before approval or rejection."),
        c("close project or phase", "close project", "closing", title = "Close Project or Phase",
            body = "Finalises all activities: formal transfer of the product, procurement closure, archiving records, releasing resources, and capturing lessons learned. Performed even when a project is cancelled."),

        // ---- Scope -------------------------------------------------------
        c("plan scope management", title = "Plan Scope Management",
            body = "Produces the scope management plan and requirements management plan — the documented rules for how scope will be defined, validated, and controlled later."),
        c("collect requirements", title = "Collect Requirements",
            body = "Determines, documents, and manages stakeholder needs. Outputs the requirements documentation and the requirements traceability matrix, which links each requirement back to a business objective."),
        c("define scope", title = "Define Scope",
            body = "Turns requirements into a detailed project scope statement, including explicit exclusions. What you write here is what disputes get settled against later."),
        c("create wbs", "work package creation", title = "Create WBS",
            body = "Decomposes deliverables into work packages. The WBS covers 100% of the work — anything not in it is not in the project. Note it decomposes deliverables, not activities."),
        c("wbs dictionary", title = "WBS Dictionary",
            body = "The detail behind each WBS component: description of work, assumptions, responsible party, milestones, and acceptance criteria. Part of the scope baseline."),
        c("validate scope", title = "Validate Scope",
            body = "Formal customer acceptance of completed deliverables. Comes after Control Quality: quality checks correctness internally, then the customer signs off."),
        c("control scope", "monitor scope", title = "Control Scope",
            body = "Monitors scope status and manages changes to the scope baseline. Its main job is preventing scope creep — uncontrolled additions that never went through change control."),

        // ---- Schedule ----------------------------------------------------
        c("plan schedule management", title = "Plan Schedule Management",
            body = "Sets the policies and procedures for developing and controlling the schedule: units of measure, level of accuracy, control thresholds, and rules of performance measurement."),
        c("define activities", title = "Define Activities",
            body = "Breaks work packages down into the specific activities required to produce them. This is where the WBS becomes actionable work."),
        c("sequence activities", title = "Sequence Activities",
            body = "Identifies relationships between activities and produces the project schedule network diagram. Dependencies can be mandatory, discretionary, external, or internal."),
        c("estimate activity durations", title = "Estimate Activity Durations",
            body = "Estimates the work periods needed to complete each activity. Techniques include analogous, parametric, and three-point (PERT) estimating."),
        c("develop schedule", title = "Develop Schedule",
            body = "Analyses sequences, durations, resources, and constraints to build the schedule model. Produces the schedule baseline and identifies the critical path."),
        c("control schedule", "monitor schedule", title = "Control Schedule",
            body = "Monitors status to update the schedule and manage baseline changes. Uses schedule variance and the schedule performance index to quantify drift."),
        c("lead", title = "Lead",
            body = "An acceleration: the successor activity is allowed to start before the predecessor finishes. Writing documentation two days before coding ends is a two-day lead."),
        c("lag", title = "Lag",
            body = "Imposed waiting time between activities. Concrete curing or a mandatory approval window is a lag — nothing is being worked on, but time must pass."),
        c("crashing", title = "Crashing",
            body = "Compresses the schedule by adding resources to critical path activities. Always increases cost, and often adds coordination overhead. Usually tried before fast tracking on low-risk work."),
        c("fast tracking", title = "Fast Tracking",
            body = "Compresses the schedule by running sequential activities in parallel. Costs nothing directly but adds risk and rework, because later work starts on unfinished inputs."),
        c("resource leveling", "resource levelling", title = "Resource Levelling",
            body = "Adjusts start and finish dates so resource demand does not exceed supply. It often lengthens the critical path, which is exactly why it is not a compression technique."),
        c("gantt chart", title = "Gantt Chart",
            body = "A bar chart showing activities against a timeline. Excellent for communicating a predictive schedule, but it shows planned time, not remaining work or flow."),

        // ---- Cost and earned value ----------------------------------------
        c("plan cost management", "plan financial management", title = "Plan Cost Management",
            body = "Establishes how costs will be estimated, budgeted, managed, and controlled, including control thresholds and the earned value rules to be applied."),
        c("estimate costs", title = "Estimate Costs",
            body = "Approximates the monetary resources needed for each activity. Estimates get more precise as the project progresses — rough order of magnitude early, definitive later."),
        c("determine budget", "budget", title = "Determine Budget",
            body = "Aggregates activity costs into the cost baseline, then adds management reserve to reach the total project budget. Contingency reserve sits inside the baseline; management reserve sits outside it."),
        c("control costs", "monitor finances", title = "Control Costs",
            body = "Monitors spend against the cost baseline and manages baseline changes. Cost variance and the cost performance index are the primary measures."),
        c("funding limit reconciliation", title = "Funding Limit Reconciliation",
            body = "Compares planned expenditure against funding limits so spending is smoothed to match when money actually becomes available. It can force activities to be rescheduled."),
        c("0.87", "0.90", "1.11", "1.16", title = "Cost Performance Index (CPI)",
            body = "CPI = EV divided by AC. Below 1.0 means you are getting less value than you are paying for; above 1.0 means you are under budget for the work done. It is the single best indicator of cost efficiency."),

        // ---- Quality -----------------------------------------------------
        c("plan quality management", title = "Plan Quality Management",
            body = "Identifies quality requirements and standards and documents how compliance will be demonstrated. Quality is planned in, not inspected in."),
        c("manage quality", "quality assurance", title = "Manage Quality",
            body = "Executing process that audits the processes themselves and turns the quality plan into activities. Concerned with whether you are working the right way, not whether one deliverable is correct."),
        c("control quality", title = "Control Quality",
            body = "Monitoring process that inspects deliverables for correctness against requirements. Produces verified deliverables, which then go to Validate Scope for customer acceptance."),
        c("fishbone diagram", title = "Fishbone (Ishikawa) Diagram",
            body = "A cause-and-effect diagram used in root cause analysis. It groups possible causes into categories so a team can trace a defect back past its symptoms."),

        // ---- Resources ---------------------------------------------------
        c("plan resource management", title = "Plan Resource Management",
            body = "Defines how physical and team resources will be estimated, acquired, managed, and released. Produces the resource management plan and team charter."),
        c("estimate activity resources", title = "Estimate Activity Resources",
            body = "Estimates the types and quantities of team resources, material, equipment, and supplies needed. Closely tied to duration estimating — the two inform each other."),
        c("acquire resources", title = "Acquire Resources",
            body = "Obtains team members, facilities, equipment, and materials. In a functional or weak matrix organisation this means negotiating with functional managers who control the people."),
        c("develop team", "lead the team", title = "Develop Team",
            body = "Improves competencies, interaction, and team environment. Tuckman's stages — forming, storming, norming, performing, adjourning — describe the progression this process supports."),
        c("manage team", title = "Manage Team",
            body = "Tracks performance, provides feedback, resolves issues, and manages conflict. This is where conflict resolution techniques such as collaborate, compromise, and withdraw are applied."),
        c("control resources", "monitor resourcing", title = "Control Resources",
            body = "Ensures physical resources are available as planned and monitors utilisation. Note it covers equipment and materials — people are handled under Manage Team."),
        c("resource histogram", title = "Resource Histogram",
            body = "A bar chart showing resource hours needed per time period. Useful for spotting over-allocation, which is what triggers resource levelling."),
        c("responsibility assignment matrix", "ram", title = "Responsibility Assignment Matrix",
            body = "Maps work packages to people. A RACI chart is the common form: Responsible, Accountable, Consulted, Informed. Exactly one person should be Accountable per item."),

        // ---- Communications and stakeholders --------------------------------
        c("identify stakeholders", title = "Identify Stakeholders",
            body = "Identifies everyone who affects or is affected by the project and documents their interests, influence, and impact. Repeated throughout — new stakeholders keep appearing."),
        c("plan stakeholder engagement", title = "Plan Stakeholder Engagement",
            body = "Develops strategies to engage stakeholders based on needs and influence. Uses the stakeholder engagement assessment matrix to compare current versus desired engagement."),
        c("manage stakeholder engagement", title = "Manage Stakeholder Engagement",
            body = "Executing process: actively communicating and working with stakeholders, negotiating, and addressing issues before they become resistance."),
        c("monitor stakeholder engagement", title = "Monitor Stakeholder Engagement",
            body = "Monitors relationships and adjusts strategies. Falling engagement is an early warning of adoption problems later."),
        c("power/interest grid", "power interest grid", title = "Power/Interest Grid",
            body = "Classifies stakeholders by authority (power) against concern (interest). High power plus high interest means manage closely; low power plus low interest means monitor only."),
        c("plan communications management", title = "Plan Communications Management",
            body = "Develops the communications approach based on stakeholder information needs. Remember the channel formula: n(n-1)/2 grows fast as the team grows."),
        c("manage communications", title = "Manage Communications",
            body = "Executing process handling collection, creation, distribution, storage, retrieval, and disposition of project information."),
        c("monitor communications", "report performance", title = "Monitor Communications",
            body = "Confirms that information needs are actually being met. If stakeholders are surprised by something, this process has failed regardless of how much was sent."),

        // ---- Risk --------------------------------------------------------
        c("plan risk management", title = "Plan Risk Management",
            body = "Defines how risk activities will be conducted: methodology, roles, budgets, timing, risk categories (RBS), and definitions of probability and impact."),
        c("identify risks", title = "Identify Risks",
            body = "Identifies individual risks and sources of overall project risk, and records them in the risk register. Iterative — risks keep emerging throughout the project."),
        c("perform qualitative risk analysis", title = "Perform Qualitative Risk Analysis",
            body = "Prioritises risks subjectively using probability and impact. Fast, cheap, and done on every project. Produces a shortlist worth analysing further."),
        c("perform quantitative risk analysis", title = "Perform Quantitative Risk Analysis",
            body = "Numerically analyses the combined effect of risks on objectives, using simulation, decision trees, or EMV. Optional, and usually reserved for large or high-risk projects."),
        c("plan risk responses", title = "Plan Risk Responses",
            body = "Selects strategies and agrees actions. Threat strategies: escalate, avoid, transfer, mitigate, accept. Opportunity strategies: escalate, exploit, share, enhance, accept."),
        c("implement risk responses", title = "Implement Risk Responses",
            body = "Executing process that actually carries out the agreed responses. A common failure is planning excellent responses and never implementing them."),
        c("monitor risks", title = "Monitor Risks",
            body = "Tracks identified risks, evaluates response effectiveness, identifies new risks, and closes risks that are no longer relevant."),
        c("avoid", title = "Avoid (Threat Strategy)",
            body = "Eliminates the threat entirely by removing the cause — changing scope, extending the schedule, or dropping a risky approach. The only strategy that reduces probability to zero."),
        c("transfer", title = "Transfer (Threat Strategy)",
            body = "Shifts the impact and ownership of a threat to a third party via contracts, warranties, or insurance. The risk still exists; you have only moved who bears it."),
        c("mitigate", title = "Mitigate (Threat Strategy)",
            body = "Reduces probability or impact to an acceptable level. Early prototyping, redundancy, and additional testing are typical mitigations."),
        c("accept", "passive acceptance", "active acceptance", title = "Accept (Threat Strategy)",
            body = "Acknowledges the risk without proactive action. Passive acceptance does nothing until it occurs; active acceptance sets aside a contingency reserve."),
        c("escalate", title = "Escalate",
            body = "Used when a risk is outside the project's scope or the PM's authority. Ownership moves to the programme or portfolio level, and the risk leaves the project risk register."),
        c("exploit", title = "Exploit (Opportunity Strategy)",
            body = "The opportunity equivalent of avoid: take action to make sure the opportunity definitely happens, such as assigning your best people to secure an early finish."),

        // ---- Procurement -------------------------------------------------
        c("procurement management plan", title = "Procurement Management Plan",
            body = "Describes how procurement will be managed: contract types, metrics, prequalified sellers, and how procurements coordinate with the schedule."),
        c("make-or-buy decisions", "make or buy decisions", title = "Make-or-Buy Decisions",
            body = "The documented sourcing conclusion for each deliverable — produce internally or purchase. Considers cost, capability, capacity, and risk, not just price."),
        c("source selection criteria", title = "Source Selection Criteria",
            body = "The stated basis for evaluating seller proposals: technical capability, cost, past performance, capacity. Defined before proposals arrive, to keep evaluation defensible."),
        c("independent cost estimates", title = "Independent Cost Estimates",
            body = "A benchmark estimate prepared by the buyer, or on the buyer's behalf, to sanity-check seller pricing. A large gap signals either an unclear statement of work or an unrealistic bid."),
        c("procurement closure documentation", title = "Closed Procurements",
            body = "Formal written notice that contract obligations have been satisfied. Contracts are legal instruments, so closure is always formal and always documented."),

        // ---- Project documents --------------------------------------------
        c("issue log", title = "Issue Log",
            body = "Records problems that have already occurred and need resolution, with an owner and target date. Risks are potential; issues are actual. Do not confuse the two."),
        c("risk register", title = "Risk Register",
            body = "The live record of identified risks with owners, analysis, and planned responses. Created in Identify Risks and updated by nearly every later process."),
        c("lessons learned repository", "lessons learned register", title = "Lessons Learned Register vs Repository",
            body = "The register is a project document, updated throughout the project. The repository is an organisational process asset holding lessons from all past projects. The register feeds the repository at closure."),
        c("change log", title = "Change Log",
            body = "Records all change requests and their disposition — approved, rejected, or deferred. Rejections matter as much as approvals, because they are the audit trail against later disputes."),
        c("stakeholder register", title = "Stakeholder Register",
            body = "Lists stakeholders with identification, assessment, and classification information. Sensitive enough that access is often restricted, since it records influence and attitude."),
        c("business documents", "business case", title = "Business Case / Business Documents",
            body = "The business case justifies the investment and defines success in business terms. Together with the benefits management plan it forms the Business Documents — inputs to the charter, not outputs of it."),
        c("benefits management plan", title = "Benefits Management Plan",
            body = "Defines how and when benefits will be delivered, how they are measured, and who owns them after handover. Benefits often arrive months after the project closes."),
        c("enterprise environmental factors", title = "Enterprise Environmental Factors (EEF)",
            body = "Conditions outside the team's control: regulations, market conditions, organisational culture, existing systems. You work within them; you do not change them."),
        c("organizational process assets", "organisational process assets", title = "Organisational Process Assets (OPA)",
            body = "Internal assets the organisation owns and you can reuse: templates, procedures, historical records, lessons learned. The key distinction from EEFs is that OPAs are yours to use and update."),

        // ---- Agile -------------------------------------------------------
        c("product owner", title = "Product Owner",
            body = "Accountable for maximising product value and for ordering the Product Backlog. One person, not a committee, and the sole decision-maker on backlog priority."),
        c("scrum master", title = "Scrum Master",
            body = "Accountable for the effectiveness of the Scrum Team — coaching, removing impediments, and upholding the framework. A servant leader, not a task assigner."),
        c("developers", title = "Developers",
            body = "The people creating the increment. They self-select work and are collectively accountable for a usable increment each Sprint, whatever their individual specialisms."),
        c("sprint retrospective", title = "Sprint Retrospective",
            body = "The last event of the Sprint. Inspects people, interactions, processes, and tools and produces concrete improvements for the next Sprint. Distinct from Sprint Review, which inspects the product."),
        c("sprint review", title = "Sprint Review",
            body = "Inspects the increment with stakeholders and adapts the Product Backlog. A working session, not a demo performance."),
        c("sprint planning", title = "Sprint Planning",
            body = "Opens the Sprint. Covers why (the Sprint Goal), what (backlog items selected), and how (the plan to deliver them)."),
        c("daily scrum", title = "Daily Scrum",
            body = "A 15-minute event for the Developers to inspect progress toward the Sprint Goal and adapt their plan. Not a status report to management, and detailed problem-solving is taken offline."),
        c("kanban board", title = "Kanban Board",
            body = "Visualises workflow and applies work-in-progress limits. Limiting WIP is the mechanism that exposes bottlenecks — without limits it is just a task board."),
        c("burndown chart", title = "Burndown Chart",
            body = "Plots remaining work against time. A burn-up chart instead shows completed work against total scope, which makes scope changes visible — burndown hides them."),
        c("velocity chart", title = "Velocity",
            body = "Story points completed per Sprint, used to forecast a range. Team-specific: comparing velocity across teams is meaningless and encourages point inflation."),
        c("definition of done", title = "Definition of Done",
            body = "The team-wide quality standard every increment must meet before it counts as complete. Acceptance criteria are specific to one story; the Definition of Done applies to all of them."),
        c("definition of ready", title = "Definition of Ready",
            body = "An optional agreement on when a backlog item is clear enough to be pulled into a Sprint. Helpful against vague stories, but it can become a gate that slows flow if overused."),
        c("hybrid", title = "Hybrid Lifecycle",
            body = "Combines predictive and adaptive approaches in one project — typically predictive for fixed, well-understood components such as regulatory work, adaptive for uncertain feature work."),

        // ---- Business environment -----------------------------------------
        c("functional", title = "Functional Organisation",
            body = "Department managers control resources and budget; the PM has little or no formal authority and may be titled a coordinator or expediter. Hardest structure for a PM to work in."),
        c("projectized", "projectised", title = "Projectised Organisation",
            body = "The PM has high to almost total authority and controls the budget. Teams are co-located and dedicated, but people have no functional home when the project ends."),
        c("strong matrix", "balanced matrix", "weak matrix", title = "Matrix Organisations",
            body = "Authority is shared between functional and project managers. Weak matrix favours the functional manager, strong favours the PM, balanced splits it — and balanced often produces the most conflict.")
    ).flatten().toMap()
}
