package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : ComponentActivity() {

    private lateinit var etProjectName: EditText
    private lateinit var etTeamLead: EditText
    private lateinit var etProjectGoal: EditText
    private lateinit var rgProjectTrack: RadioGroup
    private lateinit var rbTrackMobile: RadioButton
    private lateinit var rbTrackWeb: RadioButton
    private lateinit var rbTrackAi: RadioButton
    private lateinit var tvSavedPreview: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etProjectName = findViewById(R.id.etProjectName)
        etTeamLead = findViewById(R.id.etTeamLead)
        etProjectGoal = findViewById(R.id.etProjectGoal)
        rgProjectTrack = findViewById(R.id.rgProjectTrack)
        rbTrackMobile = findViewById(R.id.rbTrackMobile)
        rbTrackWeb = findViewById(R.id.rbTrackWeb)
        rbTrackAi = findViewById(R.id.rbTrackAi)
        tvSavedPreview = findViewById(R.id.tvSavedPreview)

        val btnNext: Button = findViewById(R.id.btnNext)
        val btnJumpReport: Button = findViewById(R.id.btnJumpReport)

        btnNext.setOnClickListener {
            saveProjectSetup()
            startActivity(Intent(this, MilestonesActivity::class.java))
        }

        btnJumpReport.setOnClickListener {
            saveProjectSetup()
            startActivity(Intent(this, ReportActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadProjectSetup()
    }

    private fun loadProjectSetup() {
        val prefs = TeamSyncPrefs.getPrefs(this)
        val projectName = prefs.getString(TeamSyncPrefs.KEY_PROJECT_NAME, "") ?: ""
        val teamLead = prefs.getString(TeamSyncPrefs.KEY_TEAM_LEAD, "") ?: ""
        val projectGoal = prefs.getString(TeamSyncPrefs.KEY_PROJECT_GOAL, "") ?: ""
        val track = prefs.getString(TeamSyncPrefs.KEY_PROJECT_TRACK, getString(R.string.track_mobile))

        etProjectName.setText(projectName)
        etTeamLead.setText(teamLead)
        etProjectGoal.setText(projectGoal)

        when (track) {
            getString(R.string.track_web) -> rbTrackWeb.isChecked = true
            getString(R.string.track_ai) -> rbTrackAi.isChecked = true
            else -> rbTrackMobile.isChecked = true
        }

        val milestone = prefs.getString(TeamSyncPrefs.KEY_MILESTONE_TITLE, "Not set yet")
        val progress = prefs.getInt(TeamSyncPrefs.KEY_PROGRESS_PERCENT, 0)
        val approved = prefs.getBoolean(TeamSyncPrefs.KEY_REPORT_APPROVED, false)
        val statusLabel = if (approved) "Approved" else "In Progress"

        tvSavedPreview.text = buildString {
            append("TeamSyncPrefs Status: ")
            append(if (projectName.isBlank()) "New Workspace" else projectName)
            append(" • Milestone: $milestone")
            append(" • Progress: $progress% ($statusLabel)")
        }
    }

    private fun saveProjectSetup() {
        val selectedTrack = when (rgProjectTrack.checkedRadioButtonId) {
            R.id.rbTrackWeb -> getString(R.string.track_web)
            R.id.rbTrackAi -> getString(R.string.track_ai)
            else -> getString(R.string.track_mobile)
        }

        TeamSyncPrefs.getPrefs(this).edit()
            .putString(TeamSyncPrefs.KEY_PROJECT_NAME, etProjectName.text.toString().trim())
            .putString(TeamSyncPrefs.KEY_TEAM_LEAD, etTeamLead.text.toString().trim())
            .putString(TeamSyncPrefs.KEY_PROJECT_GOAL, etProjectGoal.text.toString().trim())
            .putString(TeamSyncPrefs.KEY_PROJECT_TRACK, selectedTrack)
            .apply()
    }
}
