package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TaskEntity
import com.example.ui.components.AppHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricStatCard
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.TaskConfirmationBadge
import com.example.ui.components.TaskTimeBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatShortDate
import com.example.ui.theme.CrimsonBg
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldBg
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.viewmodel.DashboardSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
  summary: DashboardSummary,
  urgentTasks: List<TaskEntity>,
  onToggleTask: (TaskEntity) -> Unit,
  onNavigateToTab: (Int) -> Unit,
  onOpenAiAdvisor: () -> Unit,
  onQuickAddTask: () -> Unit,
  onQuickAddTransaction: () -> Unit,
  onQuickAddGoal: () -> Unit,
  onQuickAddDebt: () -> Unit,
  onQuickAddProject: () -> Unit
) {
  val todayFormatted = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")).format(Date())

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("dashboard_screen"),
    contentPadding = PaddingValues(bottom = 100.dp)
  ) {
    item {
      AppHeader(
        title = "لوحة تحكم المدير التنفيذي",
        subtitle = "نظرة تنفيذية شاملة على المهام والمشاريع والمالية بالدينار الجزائري",
        onAiClick = onOpenAiAdvisor
      )
    }

    // Daily Executive Briefing Card (Item 20)
    item {
      DailyExecutiveBriefingCard(
        dateStr = todayFormatted,
        summary = summary,
        urgentTasksCount = urgentTasks.size,
        onOpenAiAdvisor = onOpenAiAdvisor,
        onNavigateToTasks = { onNavigateToTab(1) },
        onNavigateToBudget = { onNavigateToTab(3) }
      )
    }

    // Productivity Banner
    item {
      ExecutiveProductivityBanner(
        productivityScore = summary.productivityScore,
        activeTasks = summary.totalActiveTasks,
        completedTasks = summary.completedTasksCount,
        activeProjects = summary.activeProjectsCount,
        achievedGoals = summary.achievedGoalsCount,
        onAiClick = onOpenAiAdvisor
      )
    }

    // Key Stats Grid
    item {
      SectionHeader(
        title = "المؤشرات الإدارية الرئيسية",
        actionText = "المزيد",
        onActionClick = { onNavigateToTab(3) }
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          MetricStatCard(
            title = "صافي الميزانية",
            value = formatCurrency(summary.netBalance),
            subtitle = if (summary.netBalance >= 0) "فائض مالي" else "عجز مالي",
            icon = Icons.Default.AccountBalanceWallet,
            iconBgColor = if (summary.netBalance >= 0) EmeraldBg else Color(0xFFFEE2E2),
            iconTint = if (summary.netBalance >= 0) EmeraldSuccess else CrimsonLight,
            modifier = Modifier
              .weight(1f)
              .clickable { onNavigateToTab(3) }
          )

          MetricStatCard(
            title = "المهام المعلقة",
            value = "${summary.totalActiveTasks} مهمة",
            subtitle = "منجز ${summary.completedTasksCount}",
            icon = Icons.Default.Assignment,
            iconBgColor = Color(0xFFEFF6FF),
            iconTint = NavyLight,
            modifier = Modifier
              .weight(1f)
              .clickable { onNavigateToTab(1) }
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          MetricStatCard(
            title = "صافي الديون",
            value = formatCurrency(summary.netDebtBalance),
            subtitle = if (summary.netDebtBalance >= 0) "مستحق لك" else "التزامات عليك",
            icon = Icons.Default.Handshake,
            iconBgColor = Color(0xFFFEF3C7),
            iconTint = GoldAccent,
            modifier = Modifier
              .weight(1f)
              .clickable { onNavigateToTab(4) }
          )

          MetricStatCard(
            title = "المشاريع النشطة",
            value = "${summary.activeProjectsCount} مشاريع",
            subtitle = "${summary.achievedGoalsCount} أهداف منجزة",
            icon = Icons.Default.TrendingUp,
            iconBgColor = Color(0xFFF3E8FF),
            iconTint = Color(0xFF9333EA),
            modifier = Modifier
              .weight(1f)
              .clickable { onNavigateToTab(5) }
          )
        }
      }
    }

    // Quick Actions
    item {
      Spacer(modifier = Modifier.height(14.dp))
      SectionHeader(title = "الإجراءات السريعة")

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        QuickActionButton(
          label = "مهمة",
          icon = Icons.Default.Assignment,
          color = NavyPrimary,
          onClick = onQuickAddTask,
          modifier = Modifier.weight(1f)
        )
        QuickActionButton(
          label = "معاملة",
          icon = Icons.Default.AccountBalanceWallet,
          color = EmeraldSuccess,
          onClick = onQuickAddTransaction,
          modifier = Modifier.weight(1f)
        )
        QuickActionButton(
          label = "هدف",
          icon = Icons.Default.Flag,
          color = GoldAccent,
          onClick = onQuickAddGoal,
          modifier = Modifier.weight(1f)
        )
        QuickActionButton(
          label = "دين",
          icon = Icons.Default.Handshake,
          color = Color(0xFF8B5CF6),
          onClick = onQuickAddDebt,
          modifier = Modifier.weight(1f)
        )
        QuickActionButton(
          label = "مشروع",
          icon = Icons.Default.TrendingUp,
          color = Color(0xFF0284C7),
          onClick = onQuickAddProject,
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Urgent Tasks section
    item {
      Spacer(modifier = Modifier.height(14.dp))
      SectionHeader(
        title = "المهام العاجلة والأولويات",
        actionText = "عرض كل المهام",
        onActionClick = { onNavigateToTab(1) }
      )
    }

    if (urgentTasks.isEmpty()) {
      item {
        EmptyStateCard(
          title = "لا توجد مهام عاجلة حالياً",
          description = "ممتاز! جدول أعمالك منظم. يمكنك إضافة مهام جديدة في أي وقت.",
          actionLabel = "إضافة مهمة جديدة",
          onActionClick = onQuickAddTask
        )
      }
    } else {
      items(urgentTasks) { task ->
        UrgentTaskItem(
          task = task,
          onToggle = { onToggleTask(task) }
        )
      }
    }

    // Financial Highlights Card
    item {
      Spacer(modifier = Modifier.height(14.dp))
      SectionHeader(
        title = "ملخص الميزانية والسيولة",
        actionText = "تفاصيل الميزانية",
        onActionClick = { onNavigateToTab(3) }
      )

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "إجمالي الإيرادات",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = formatCurrency(summary.totalIncome),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldSuccess
              )
            }

            Box(
              modifier = Modifier
                .width(1.dp)
                .height(36.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            )

            Column {
              Text(
                text = "إجمالي المصروفات",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = formatCurrency(summary.totalExpense),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CrimsonLight
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          val totalFlow = summary.totalIncome + summary.totalExpense
          val incomeRatio = if (totalFlow > 0) (summary.totalIncome / totalFlow).toFloat() else 0.5f

          LinearProgressIndicator(
            progress = { incomeRatio },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = EmeraldSuccess,
            trackColor = CrimsonLight.copy(alpha = 0.4f),
          )

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "نسبة الإيرادات: ${(incomeRatio * 100).toInt()}%",
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldSuccess
            )
            Text(
              text = "نسبة المصروفات: ${(100 - (incomeRatio * 100).toInt())}%",
              style = MaterialTheme.typography.labelSmall,
              color = CrimsonLight
            )
          }
        }
      }
    }
  }
}

/**
 * Daily Executive Briefing Card (Feature 20)
 */
@Composable
fun DailyExecutiveBriefingCard(
  dateStr: String,
  summary: DashboardSummary,
  urgentTasksCount: Int,
  onOpenAiAdvisor: () -> Unit,
  onNavigateToTasks: () -> Unit,
  onNavigateToBudget: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .testTag("executive_briefing_card"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(NavyPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Lightbulb,
              contentDescription = null,
              tint = NavyPrimary,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "الإحاطة اليومية للمدير التنفيذي",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = NavyDark
            )
            Text(
              text = dateStr,
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFFEFF6FF)
        ) {
          Text(
            text = "موجز اليوم",
            color = NavyPrimary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Briefing Points Grid
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Point 1: Tasks
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.White,
          modifier = Modifier.weight(1f).clickable { onNavigateToTasks() }
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(text = "🚨 مهام اليوم", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "$urgentTasksCount عاجلة",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = if (urgentTasksCount > 0) CrimsonDanger else EmeraldSuccess
            )
          }
        }

        // Point 2: Net Cash
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.White,
          modifier = Modifier.weight(1f).clickable { onNavigateToBudget() }
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(text = "💰 صافي السيولة", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = formatCurrency(summary.netBalance),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = if (summary.netBalance >= 0) EmeraldSuccess else CrimsonDanger,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        // Point 3: Projects
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.White,
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(text = "📊 المشاريع", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${summary.activeProjectsCount} نشطة",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0284C7)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Smart Executive Tip
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFEFF6FF),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = NavyPrimary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (urgentTasksCount > 0) {
                "ركز على إنهاء المهام العاجلة أولاً باستخدام تقنية بومودورو لرفع الإنتاجية."
              } else if (summary.netDebtBalance < 0) {
                "راجع جدول سداد الديون والمستحقات لتفادي تراكم الفوائد أو التعثر."
              } else {
                "يومك متوازن ومثالي! راجع تقدم الأهداف والمشاريع الاستراتيجية."
              },
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF1E3A8A),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
          }

          Spacer(modifier = Modifier.width(6.dp))

          Button(
            onClick = onOpenAiAdvisor,
            colors = ButtonDefaults.buttonColors(
              containerColor = NavyPrimary,
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            modifier = Modifier.height(28.dp)
          ) {
            Text(text = "استشارة AI", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
          }
        }
      }
    }
  }
}

@Composable
fun ExecutiveProductivityBanner(
  productivityScore: Int,
  activeTasks: Int,
  completedTasks: Int,
  activeProjects: Int,
  achievedGoals: Int,
  onAiClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(
      containerColor = NavyDark
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(NavyDark, Color(0xFF1E293B), Color(0xFF1E3A8A))
          )
        )
        .padding(20.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = GoldAccent.copy(alpha = 0.2f)
          ) {
            Text(
              text = "مؤشر الكفاءة التنفيذية",
              color = GoldLight,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = when {
              productivityScore >= 80 -> "أداء استثنائي وإنجاز ممتاز!"
              productivityScore >= 50 -> "مسار إنجاز متوازن ومستقر"
              else -> "جاهز لبدء تنظيم خطتك اليومية"
            },
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "تم إنجاز $completedTasks مهام و $achievedGoals أهداف بنجاح",
            color = Color(0xFF94A3B8),
            style = MaterialTheme.typography.bodySmall
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Circular score badge
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.1f))
            .clickable { onAiClick() },
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "$productivityScore%",
              color = GoldLight,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "الإنجاز",
              color = Color.White.copy(alpha = 0.8f),
              style = MaterialTheme.typography.labelSmall,
              fontSize = 9.sp
            )
          }
        }
      }
    }
  }
}

@Composable
fun QuickActionButton(
  label: String,
  icon: ImageVector,
  color: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable { onClick() },
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 10.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = color,
          modifier = Modifier.size(18.dp)
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun UrgentTaskItem(
  task: TaskEntity,
  onToggle: () -> Unit
) {
  var isExpanded by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 4.dp)
      .animateContentSize()
      .clickable { isExpanded = !isExpanded }
      .testTag("urgent_task_${task.id}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 1.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Checkbox(
          checked = task.isCompleted,
          onCheckedChange = { onToggle() },
          colors = CheckboxDefaults.colors(
            checkedColor = EmeraldSuccess,
            uncheckedColor = MaterialTheme.colorScheme.outline
          )
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = task.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            maxLines = if (isExpanded) 10 else 2,
            overflow = TextOverflow.Ellipsis
          )

          Spacer(modifier = Modifier.height(4.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            PriorityBadge(priority = task.priority)

            TaskTimeBadge(timeStr = task.dueTime)

            if (task.requireConfirmation) {
              TaskConfirmationBadge(isConfirmed = task.isConfirmed)
            }

            Text(
              text = "📅 ${formatShortDate(task.dueDate)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
              text = if (isExpanded) "▲ طي" else "▼ تفاصيل",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B),
              fontSize = 11.sp
            )
          }
        }
      }

      if (isExpanded) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (task.description.isNotBlank()) {
              Text(
                text = "📝 الوصف والتفاصيل:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )
              Text(
                text = task.description,
                style = MaterialTheme.typography.bodySmall,
                color = NavyDark
              )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "تاريخ الإضافة:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = formatShortDate(task.createdAt), style = MaterialTheme.typography.bodySmall, color = NavyDark)
            }

            if (task.estimatedDuration.isNotBlank()) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "المدة التقديرية:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                Text(text = task.estimatedDuration, style = MaterialTheme.typography.bodySmall, color = NavyDark)
              }
            }

            if (task.locationContext.isNotBlank()) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "الموقع:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                Text(text = "📍 ${task.locationContext}", style = MaterialTheme.typography.bodySmall, color = NavyDark)
              }
            }
          }
        }
      }
    }
  }
}
