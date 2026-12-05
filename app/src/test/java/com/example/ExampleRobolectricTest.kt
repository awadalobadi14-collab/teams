package com.example

import android.content.Context
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("TeamSync", appName)
    }

    @Test
    fun `five screen flow persists and reads TeamSyncPrefs`() {
        val mainController = Robolectric.buildActivity(MainActivity::class.java).setup()
        val mainActivity = mainController.get()
        mainActivity.findViewById<EditText>(R.id.etProjectName).setText("TeamSync Launch")
        mainActivity.findViewById<EditText>(R.id.etTeamLead).setText("Sara")
        mainActivity.findViewById<Button>(R.id.btnNext).performClick()

        val nextFromMain = shadowOf(mainActivity).nextStartedActivity
        assertEquals(MilestonesActivity::class.java.name, nextFromMain.component?.className)

        val milestonesController = Robolectric.buildActivity(MilestonesActivity::class.java).setup()
        val milestonesActivity = milestonesController.get()
        milestonesActivity.findViewById<EditText>(R.id.etMilestoneTitle).setText("Beta Release")
        milestonesActivity.findViewById<CheckBox>(R.id.cbPhasePlanning).isChecked = true
        milestonesActivity.findViewById<Button>(R.id.btnNext).performClick()

        val nextFromMilestones = shadowOf(milestonesActivity).nextStartedActivity
        assertEquals(TasksActivity::class.java.name, nextFromMilestones.component?.className)

        val tasksController = Robolectric.buildActivity(TasksActivity::class.java).setup()
        val tasksActivity = tasksController.get()
        tasksActivity.findViewById<EditText>(R.id.etTaskTitle).setText("Sync SharedPrefs")
        tasksActivity.findViewById<CheckBox>(R.id.cbTaskPrimaryDone).isChecked = true
        tasksActivity.findViewById<Button>(R.id.btnNext).performClick()

        val nextFromTasks = shadowOf(tasksActivity).nextStartedActivity
        assertEquals(ProgressActivity::class.java.name, nextFromTasks.component?.className)

        val progressController = Robolectric.buildActivity(ProgressActivity::class.java).setup()
        val progressActivity = progressController.get()
        progressActivity.findViewById<SeekBar>(R.id.sbProgress).progress = 85
        progressActivity.findViewById<Button>(R.id.btnNext).performClick()

        val nextFromProgress = shadowOf(progressActivity).nextStartedActivity
        assertEquals(ReportActivity::class.java.name, nextFromProgress.component?.className)

        val reportController = Robolectric.buildActivity(ReportActivity::class.java).setup()
        val reportActivity = reportController.get()
        val projectSummary = reportActivity.findViewById<TextView>(R.id.tvReportProjectSection).text.toString()
        val progressSummary = reportActivity.findViewById<TextView>(R.id.tvReportProgressSection).text.toString()

        assertTrue(projectSummary.contains("TeamSync Launch"))
        assertTrue(progressSummary.contains("85%"))

        reportActivity.findViewById<Button>(R.id.btnNext).performClick()
        val nextFromReport = shadowOf(reportActivity).nextStartedActivity
        assertEquals(MainActivity::class.java.name, nextFromReport.component?.className)
    }
}
