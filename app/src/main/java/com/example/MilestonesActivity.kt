package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MilestonesActivity : ComponentActivity() {

    private lateinit var tvProjectContext: TextView
    private lateinit var etMilestoneTitle: EditText
    private lateinit var etMilestoneDeadline: EditText
    private lateinit var tvPhasesHeader: TextView
    private lateinit var pbMilestones: ProgressBar
    private lateinit var cbPhasePlanning: CheckBox
    private lateinit var cbPhaseDesign: CheckBox
    private lateinit var cbPhaseDev: CheckBox
    private lateinit var cbPhaseTest: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_milestones)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvProjectContext = findViewById(R.id.tvProjectContext)
        etMilestoneTitle = findViewById(R.id.etMilestoneTitle)
        etMilestoneDeadline = findViewById(R.id.etMilestoneDeadline)
        tvPhasesHeader = findViewById(R.id.tvPhasesHeader)
        pbMilestones = findViewById(R.id.pbMilestones)
        cbPhasePlanning = findViewById(R.id.cbPhasePlanning)
        cbPhaseDesign = findViewById(R.id.cbPhaseDesign)
        cbPhaseDev = findViewById(R.id.cbPhaseDev)
        cbPhaseTest = findViewById(R.id.cbPhaseTest)

        val checkListener = { _: Any?, _: Boolean -> updatePhaseProgress() }
        cbPhasePlanning.setOnCheckedChangeListener(checkListener)
        cbPhaseDesign.setOnCheckedChangeListener(checkListener)
        cbPhaseDev.setOnCheckedChangeListener(checkListener)
        cbPhaseTest.setOnCheckedChangeListener(checkListener)

        val btnBack: Button = findViewById(R.id.btnBack)
        val btnNext: Button = findViewById(R.id.btnNext)

        btnBack.setOnClickListener {
            saveMilestones()
            finish()
        }

        btnNext.setOnClickListener {
            saveMilestones()
            startActivity(Intent(this, TasksActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadMilestones()
    }

    private fun loadMilestones() {
        val prefs = TeamSyncPrefs.getPrefs(this)
        val projectName = prefs.getString(TeamSyncPrefs.KEY_PROJECT_NAME, "").orEmpty()
        val teamLead = prefs.getString(TeamSyncPrefs.KEY_TEAM_LEAD, "").orEmpty()
        tvProjectContext.text = if (projectName.isNotBlank()) {
            "Project: $projectName" + if (teamLead.isNotBlank()) " • Coordinator: $teamLead" else ""
        } else {
            getString(R.string.milestones_subtitle)
        }

        etMilestoneTitle.setText(prefs.getString(TeamSyncPrefs.KEY_MILESTONE_TITLE, ""))
        etMilestoneDeadline.setText(prefs.getString(TeamSyncPrefs.KEY_MILESTONE_DEADLINE, ""))
        cbPhasePlanning.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_PHASE_PLANNING, false)
        cbPhaseDesign.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_PHASE_DESIGN, false)
        cbPhaseDev.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_PHASE_DEV, false)
        cbPhaseTest.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_PHASE_TEST, false)

        updatePhaseProgress()
    }

    private fun updatePhaseProgress() {
        val completed = listOf(cbPhasePlanning, cbPhaseDesign, cbPhaseDev, cbPhaseTest)
            .count { it.isChecked }
        pbMilestones.progress = completed
        tvPhasesHeader.text = "Roadmap Phases ($completed / 4 completed)"
    }

    private fun saveMilestones() {
        TeamSyncPrefs.getPrefs(this).edit()
            .putString(TeamSyncPrefs.KEY_MILESTONE_TITLE, etMilestoneTitle.text.toString().trim())
            .putString(TeamSyncPrefs.KEY_MILESTONE_DEADLINE, etMilestoneDeadline.text.toString().trim())
            .putBoolean(TeamSyncPrefs.KEY_PHASE_PLANNING, cbPhasePlanning.isChecked)
            .putBoolean(TeamSyncPrefs.KEY_PHASE_DESIGN, cbPhaseDesign.isChecked)
            .putBoolean(TeamSyncPrefs.KEY_PHASE_DEV, cbPhaseDev.isChecked)
            .putBoolean(TeamSyncPrefs.KEY_PHASE_TEST, cbPhaseTest.isChecked)
            .apply()
    }
}
