package com.example

import android.content.Context
import android.content.SharedPreferences

object TeamSyncPrefs {
    const val PREFS_NAME = "TeamSyncPrefs"

    // Screen 1: MainActivity (Sara)
    const val KEY_PROJECT_NAME = "project_name"
    const val KEY_TEAM_LEAD = "team_lead"
    const val KEY_PROJECT_GOAL = "project_goal"
    const val KEY_PROJECT_TRACK = "project_track"

    // Screen 2: MilestonesActivity (Jana)
    const val KEY_MILESTONE_TITLE = "milestone_title"
    const val KEY_MILESTONE_DEADLINE = "milestone_deadline"
    const val KEY_PHASE_PLANNING = "phase_planning"
    const val KEY_PHASE_DESIGN = "phase_design"
    const val KEY_PHASE_DEV = "phase_dev"
    const val KEY_PHASE_TEST = "phase_test"

    // Screen 3: TasksActivity (Aljazi)
    const val KEY_TASK_TITLE = "task_title"
    const val KEY_TASK_ASSIGNEE = "task_assignee"
    const val KEY_TASK_PRIORITY = "task_priority"
    const val KEY_TASK_PRIMARY_DONE = "task_primary_done"
    const val KEY_TASK_UI_DONE = "task_ui_done"
    const val KEY_TASK_LOGIC_DONE = "task_logic_done"
    const val KEY_TASK_REVIEW_DONE = "task_review_done"

    // Screen 4: ProgressActivity (Fajr)
    const val KEY_PROGRESS_PERCENT = "progress_percent"
    const val KEY_ON_TRACK = "on_track"
    const val KEY_PROGRESS_NOTES = "progress_notes"

    // Screen 5: ReportActivity (Rana)
    const val KEY_REPORT_APPROVED = "report_approved"
    const val KEY_REVIEWER_COMMENT = "reviewer_comment"

    fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
