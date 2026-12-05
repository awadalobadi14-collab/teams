package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ReportActivity : ComponentActivity() {

    private lateinit var tvReportProjectSection: TextView
    private lateinit var tvReportMilestoneSection: TextView
    private lateinit var tvReportTaskSection: TextView
    private lateinit var tvReportProgressSection: TextView
    private lateinit var pbReportOverall: ProgressBar
    private lateinit var cbReportApproved: CheckBox
    private lateinit var etReviewerComment: EditText
    private lateinit var tvReportStatusBanner: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_report)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvReportProjectSection = findViewById(R.id.tvReportProjectSection)
        tvReportMilestoneSection = findViewById(R.id.tvReportMilestoneSection)
        tvReportTaskSection = findViewById(R.id.tvReportTaskSection)
        tvReportProgressSection = findViewById(R.id.tvReportProgressSection)
        pbReportOverall = findViewById(R.id.pbReportOverall)
        cbReportApproved = findViewById(R.id.cbReportApproved)
        etReviewerComment = findViewById(R.id.etReviewerComment)
        tvReportStatusBanner = findViewById(R.id.tvReportStatusBanner)

        cbReportApproved.setOnCheckedChangeListener { _, isChecked ->
            updateStatusBanner(isChecked)
        }

        val btnReset: Button = findViewById(R.id.btnReset)
        val btnNext: Button = findViewById(R.id.btnNext)

        btnReset.setOnClickListener {
            TeamSyncPrefs.getPrefs(this).edit().clear().apply()
            loadFullReport()
            Toast.makeText(this, "TeamSyncPrefs cleared", Toast.LENGTH_SHORT).show()
        }

        btnNext.setOnClickListener {
            saveReportSignOff()
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadFullReport()
    }

    private fun loadFullReport() {
        val prefs = TeamSyncPrefs.getPrefs(this)

        val projectName = prefs.getString(TeamSyncPrefs.KEY_PROJECT_NAME, "").orEmpty()
            .ifBlank { "Untitled Project" }
        val teamLead = prefs.getString(TeamSyncPrefs.KEY_TEAM_LEAD, "").orEmpty()
            .ifBlank { "Sara" }
        val track = prefs.getString(TeamSyncPrefs.KEY_PROJECT_TRACK, getString(R.string.track_mobile))
        val goal = prefs.getString(TeamSyncPrefs.KEY_PROJECT_GOAL, "").orEmpty()
            .ifBlank { "No project objective entered yet." }

        tvReportProjectSection.text =
            "1. Project Setup (Sara)\nName: $projectName\nCoordinator: $teamLead • Track: $track\nGoal: $goal"

        val milestoneTitle = prefs.getString(TeamSyncPrefs.KEY_MILESTONE_TITLE, "").orEmpty()
            .ifBlank { "No milestone set" }
        val deadline = prefs.getString(TeamSyncPrefs.KEY_MILESTONE_DEADLINE, "").orEmpty()
            .ifBlank { "TBD" }
        val phasesDone = listOf(
            TeamSyncPrefs.KEY_PHASE_PLANNING,
            TeamSyncPrefs.KEY_PHASE_DESIGN,
            TeamSyncPrefs.KEY_PHASE_DEV,
            TeamSyncPrefs.KEY_PHASE_TEST
        ).count { prefs.getBoolean(it, false) }

        tvReportMilestoneSection.text =
            "2. Milestones (Jana)\nActive Milestone: $milestoneTitle\nDeadline: $deadline • Phases: $phasesDone / 4 completed"

        val taskTitle = prefs.getString(TeamSyncPrefs.KEY_TASK_TITLE, "").orEmpty()
            .ifBlank { "No primary task entered" }
        val assignee = prefs.getString(TeamSyncPrefs.KEY_TASK_ASSIGNEE, "").orEmpty()
            .ifBlank { "Unassigned" }
        val priority = prefs.getString(TeamSyncPrefs.KEY_TASK_PRIORITY, getString(R.string.priority_high))
        val tasksDone = listOf(
            TeamSyncPrefs.KEY_TASK_PRIMARY_DONE,
            TeamSyncPrefs.KEY_TASK_UI_DONE,
            TeamSyncPrefs.KEY_TASK_LOGIC_DONE,
            TeamSyncPrefs.KEY_TASK_REVIEW_DONE
        ).count { prefs.getBoolean(it, false) }

        tvReportTaskSection.text =
            "3. Tasks (Aljazi)\nPrimary Task: $taskTitle\nAssignee: $assignee • Priority: $priority • Checklist: $tasksDone / 4"

        val progressPercent = prefs.getInt(TeamSyncPrefs.KEY_PROGRESS_PERCENT, 0)
        val onTrack = prefs.getBoolean(TeamSyncPrefs.KEY_ON_TRACK, true)
        val notes = prefs.getString(TeamSyncPrefs.KEY_PROGRESS_NOTES, "").orEmpty()
            .ifBlank { "No additional notes." }

        tvReportProgressSection.text =
            "4. Progress (Fajr)\nCompletion: $progressPercent% • Schedule: ${if (onTrack) "On Track" else "At Risk"}\nNotes: $notes"
        pbReportOverall.progress = progressPercent

        val approved = prefs.getBoolean(TeamSyncPrefs.KEY_REPORT_APPROVED, false)
        cbReportApproved.isChecked = approved
        etReviewerComment.setText(prefs.getString(TeamSyncPrefs.KEY_REVIEWER_COMMENT, ""))
        updateStatusBanner(approved)
    }

    private fun updateStatusBanner(approved: Boolean) {
        tvReportStatusBanner.text = if (approved) {
            "Report Status: APPROVED by Rana — synced to TeamSyncPrefs."
        } else {
            "Report Status: PENDING REVIEW — check approval box before returning home."
        }
    }

    private fun saveReportSignOff() {
        TeamSyncPrefs.getPrefs(this).edit()
            .putBoolean(TeamSyncPrefs.KEY_REPORT_APPROVED, cbReportApproved.isChecked)
            .putString(TeamSyncPrefs.KEY_REVIEWER_COMMENT, etReviewerComment.text.toString().trim())
            .apply()
    }
}
