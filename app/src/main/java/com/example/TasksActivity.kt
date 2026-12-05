package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class TasksActivity : ComponentActivity() {

    private lateinit var tvTasksContext: TextView
    private lateinit var etTaskTitle: EditText
    private lateinit var etTaskAssignee: EditText
    private lateinit var rgTaskPriority: RadioGroup
    private lateinit var rbPriorityHigh: RadioButton
    private lateinit var rbPriorityMedium: RadioButton
    private lateinit var rbPriorityLow: RadioButton
    private lateinit var tvTasksChecklistCount: TextView
    private lateinit var cbTaskPrimaryDone: CheckBox
    private lateinit var cbTaskUiDone: CheckBox
    private lateinit var cbTaskLogicDone: CheckBox
    private lateinit var cbTaskReviewDone: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tasks)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvTasksContext = findViewById(R.id.tvTasksContext)
        etTaskTitle = findViewById(R.id.etTaskTitle)
        etTaskAssignee = findViewById(R.id.etTaskAssignee)
        rgTaskPriority = findViewById(R.id.rgTaskPriority)
        rbPriorityHigh = findViewById(R.id.rbPriorityHigh)
        rbPriorityMedium = findViewById(R.id.rbPriorityMedium)
        rbPriorityLow = findViewById(R.id.rbPriorityLow)
        tvTasksChecklistCount = findViewById(R.id.tvTasksChecklistCount)
        cbTaskPrimaryDone = findViewById(R.id.cbTaskPrimaryDone)
        cbTaskUiDone = findViewById(R.id.cbTaskUiDone)
        cbTaskLogicDone = findViewById(R.id.cbTaskLogicDone)
        cbTaskReviewDone = findViewById(R.id.cbTaskReviewDone)

        val checkListener = { _: Any?, _: Boolean -> updateTaskCount() }
        cbTaskPrimaryDone.setOnCheckedChangeListener(checkListener)
        cbTaskUiDone.setOnCheckedChangeListener(checkListener)
        cbTaskLogicDone.setOnCheckedChangeListener(checkListener)
        cbTaskReviewDone.setOnCheckedChangeListener(checkListener)

        val btnHome: Button = findViewById(R.id.btnHome)
        val btnNext: Button = findViewById(R.id.btnNext)

        btnHome.setOnClickListener {
            saveTasks()
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }

        btnNext.setOnClickListener {
            saveTasks()
            startActivity(Intent(this, ProgressActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    private fun loadTasks() {
        val prefs = TeamSyncPrefs.getPrefs(this)
        val projectName = prefs.getString(TeamSyncPrefs.KEY_PROJECT_NAME, "").orEmpty()
        val milestone = prefs.getString(TeamSyncPrefs.KEY_MILESTONE_TITLE, "").orEmpty()

        tvTasksContext.text = when {
            projectName.isNotBlank() && milestone.isNotBlank() ->
                "$projectName • Active Milestone: $milestone"
            projectName.isNotBlank() ->
                "Project: $projectName"
            else -> getString(R.string.tasks_subtitle)
        }

        etTaskTitle.setText(prefs.getString(TeamSyncPrefs.KEY_TASK_TITLE, ""))
        etTaskAssignee.setText(prefs.getString(TeamSyncPrefs.KEY_TASK_ASSIGNEE, ""))

        when (prefs.getString(TeamSyncPrefs.KEY_TASK_PRIORITY, getString(R.string.priority_high))) {
            getString(R.string.priority_medium) -> rbPriorityMedium.isChecked = true
            getString(R.string.priority_low) -> rbPriorityLow.isChecked = true
            else -> rbPriorityHigh.isChecked = true
        }

        cbTaskPrimaryDone.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_TASK_PRIMARY_DONE, false)
        cbTaskUiDone.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_TASK_UI_DONE, false)
        cbTaskLogicDone.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_TASK_LOGIC_DONE, false)
        cbTaskReviewDone.isChecked = prefs.getBoolean(TeamSyncPrefs.KEY_TASK_REVIEW_DONE, false)

        updateTaskCount()
    }

    private fun updateTaskCount() {
        val doneCount = listOf(cbTaskPrimaryDone, cbTaskUiDone, cbTaskLogicDone, cbTaskReviewDone)
            .count { it.isChecked }
        tvTasksChecklistCount.text = "Sprint Checklist ($doneCount / 4 completed)"
    }

    private fun saveTasks() {
        val selectedPriority = when (rgTaskPriority.checkedRadioButtonId) {
            R.id.rbPriorityMedium -> getString(R.string.priority_medium)
            R.id.rbPriorityLow -> getString(R.string.priority_low)
            else -> getString(R.string.priority_high)
        }

        TeamSyncPrefs.getPrefs(this).edit()
            .putString(TeamSyncPrefs.KEY_TASK_TITLE, etTaskTitle.text.toString().trim())
            .putString(TeamSyncPrefs.KEY_TASK_ASSIGNEE, etTaskAssignee.text.toString().trim())
            .putString(TeamSyncPrefs.KEY_TASK_PRIORITY, selectedPriority)
            .putBoolean(TeamSyncPrefs.KEY_TASK_PRIMARY_DONE, cbTaskPrimaryDone.isChecked)
            .putBoolean(TeamSyncPrefs.KEY_TASK_UI_DONE, cbTaskUiDone.isChecked)
            .putBoolean(TeamSyncPrefs.KEY_TASK_LOGIC_DONE, cbTaskLogicDone.isChecked)
            .putBoolean(TeamSyncPrefs.KEY_TASK_REVIEW_DONE, cbTaskReviewDone.isChecked)
            .apply()
    }
}
