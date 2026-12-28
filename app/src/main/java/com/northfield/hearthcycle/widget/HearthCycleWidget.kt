package com.northfield.hearthcycle.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.hearthcycle.MainActivity
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.data.repository.HomeRepository
import com.northfield.hearthcycle.domain.engine.LifecycleScheduler
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import java.time.LocalDate

class HearthCycleWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val repo = HomeRepository(context)
        repo.ensureSeeded()
        val upcoming = LifecycleScheduler.nextUpcomingTasks(repo.getAllTasksSnapshot(), limit = 3)
        val todayEpoch = LocalDate.now().toEpochDay()

        provideContent {
            GlanceTheme {
                WidgetBody(
                    context = context,
                    tasks = upcoming,
                    todayEpoch = todayEpoch,
                )
            }
        }
    }

    @Composable
    private fun WidgetBody(
        context: Context,
        tasks: List<MaintenanceTask>,
        todayEpoch: Long,
    ) {
        Column(
            modifier =
                GlanceModifier
                    .fillMaxSize()
                    .background(GlanceTheme.colors.surface)
                    .padding(14.dp)
                    .clickable(actionStartActivity<MainActivity>()),
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.app_name),
                    style =
                        TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = context.getString(R.string.nav_almanac),
                    style =
                        TextStyle(
                            color = GlanceTheme.colors.secondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                )
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            if (tasks.isEmpty()) {
                Text(
                    text = context.getString(R.string.widget_empty),
                    style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 13.sp),
                )
            } else {
                tasks.forEach { task ->
                    val diff = LifecycleScheduler.daysUntilDue(task.nextDueEpochDay, todayEpoch)
                    val dueText =
                        when {
                            diff < 0L -> context.getString(R.string.task_overdue_days, (-diff).toInt())
                            diff == 0L -> context.getString(R.string.task_due_today)
                            else -> context.getString(R.string.task_due_in_days, diff.toInt())
                        }
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "• ${task.title}",
                            style =
                                TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight(),
                        )
                        Text(
                            text = dueText,
                            style =
                                TextStyle(
                                    color = GlanceTheme.colors.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                        )
                    }
                }
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context.applicationContext)
                val ids = manager.getGlanceIds(HearthCycleWidget::class.java)
                val widget = HearthCycleWidget()
                ids.forEach { glanceId ->
                    widget.update(context.applicationContext, glanceId)
                }
            }
        }
    }
}

class HearthCycleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HearthCycleWidget()
}
