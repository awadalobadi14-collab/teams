package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun teamSyncPrefsKeysAreDistinct() {
        val keys = listOf(
            TeamSyncPrefs.KEY_PROJECT_NAME,
            TeamSyncPrefs.KEY_TEAM_LEAD,
            TeamSyncPrefs.KEY_PROJECT_GOAL,
            TeamSyncPrefs.KEY_PROJECT_TRACK,
            TeamSyncPrefs.KEY_MILESTONE_TITLE,
            TeamSyncPrefs.KEY_MILESTONE_DEADLINE,
            TeamSyncPrefs.KEY_PHASE_PLANNING,
            TeamSyncPrefs.KEY_PHASE_DESIGN,
            TeamSyncPrefs.KEY_PHASE_DEV,
            TeamSyncPrefs.KEY_PHASE_TEST,
            TeamSyncPrefs.KEY_TASK_TITLE,
            TeamSyncPrefs.KEY_TASK_ASSIGNEE,
            TeamSyncPrefs.KEY_TASK_PRIORITY,
            TeamSyncPrefs.KEY_TASK_PRIMARY_DONE,
            TeamSyncPrefs.KEY_TASK_UI_DONE,
            TeamSyncPrefs.KEY_TASK_LOGIC_DONE,
            TeamSyncPrefs.KEY_TASK_REVIEW_DONE,
            TeamSyncPrefs.KEY_PROGRESS_PERCENT,
            TeamSyncPrefs.KEY_ON_TRACK,
            TeamSyncPrefs.KEY_PROGRESS_NOTES,
            TeamSyncPrefs.KEY_REPORT_APPROVED,
            TeamSyncPrefs.KEY_REVIEWER_COMMENT
        )
        assertEquals("TeamSyncPrefs", TeamSyncPrefs.PREFS_NAME)
        assertEquals(keys.size, keys.toSet().size)
        assertTrue(keys.all { it.isNotBlank() })
    }
}
