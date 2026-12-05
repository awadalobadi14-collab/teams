package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProgressActivity : ComponentActivity() {

    private lateinit var tvProgressContext: TextView
    private lateinit var tvSyncedMetrics: TextView
    private lateinit var tvProgressPercentValue: TextView
    private lateinit var pbOverallProgress: ProgressBar
    private lateinit var sbProgress: SeekBar
    private lateinit var swOnTrack: Switch
    private lateinit var etProgressNotes: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_progress)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvProgressContext = findViewById(R.id.tvProgressContext)
        tvSyncedMetrics = findViewById(R.id.tvSyncedMetrics)
        tvProgressPercentValue = findViewById(R.id.tvProgressPercentValue)
        pbOverallProgress = findViewById(R.id.pbOverallProgress)
        sbProgress = findViewById(R.id.sbProgress)
        swOnTrack = findViewById(R.id.swOnTrack)
        etProgressNotes = findViewById(R.id.etProgressNotes)

        sbProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                pbOverallProgress.progress = progress
                tvProgressPercentValue.text = "$progress%"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        val btnBack: Button = findViewById(R.id.btnBack)
        val btnNext: Button = findViewById(R.id.btnNext)

        btnBack.setOnClickListener {
            saveProgress()
            finish()
        }

        btnNext.setOnClickListener {
            saveProgress()
            startActivity(Intent(this, ReportActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadProgress()
    }

    private fun loadProgress() {
        val prefs = TeamSyncPrefs.getPrefs(this)
        val projectName = prefs.getString(TeamSyncPrefs.KEY_PROJECT_NAME, "").orEmpty()
        if (projectName.isNotBlank()) {
            tvProgressContext.text = "Tracking progress for $projectName"
        } else {
            tvProgressContext.text = getString(R.string.progress_subtitle)
        }

        val phasesDone = listOf(
            TeamSyncPrefs.KEY_PHASE_PLANNING,
            TeamSyncPrefs.KEY_PHASE_DESIGN,
            TeamSyncPrefs.KEY_PHASE_DEV,
            TeamSyncPrefs.KEY_PHASE_TEST
        ).count { prefs.getBoolean(it, false) }

        val tasksDone = listOf(
            TeamSyncPrefs.KEY_TASK_PRIMARY_DONE,
            TeamSyncPrefs.KEY_TASK_UI_DONE,
            TeamSyncPrefs.KEY_TASK_LOGIC_DONE,
            TeamSyncPrefs.KEY_TASK_REVIEW_DONE
        ).count { prefs.getBoolean(it, false) }

        val computedDefault = ((phasesDone + tasksDone) * 100) / 8
        val savedPercent = if (prefs.contains(TeamSyncPrefs.KEY_PROGRESS_PERCENT)) {
            prefs.getInt(TeamSyncPrefs.KEY_PROGRESS_PERCENT, computedDefault)
        } else {
            computedDefault
        }

        tvSyncedMetrics.text =
            "Synced from Milestones & Tasks: $phasesDone/4 phases done • $tasksDone/4 tasks done (Suggested: $computedDefault%)"

        sbProgress.progress = savedPercent
        pbOverallProgress.progress = savedPercent
        tvProgressPercentValue.text = "$savedPercent%"
        swOnTrack.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_ON_TRACK, true)
        etProgressNotes.setText(prefs.getString(TeamSyncPrefs.KEY_PROGRESS_NOTES, ""))
    }

    private fun saveProgress() {
        TeamSyncPrefs.getPrefs(this).edit()
            .putInt(TeamSyncPrefs.KEY_PROGRESS_PERCENT, sbProgress.progress)
            .putBoolean(TeamSyncPrefs.KEY_ON_TRACK, swOnTrack.isChecked)
            .putString(TeamSyncPrefs.KEY_PROGRESS_NOTES, etProgressNotes.text.toString().trim())
            .apply()
    }
}
