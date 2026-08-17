package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ProjectEntity
import com.example.data.model.SubtaskItem
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.ui.components.AppHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PriorityBadge
import com.example.ui.components.TaskConfirmationBadge
import com.example.ui.components.TaskReminderBadge
import com.example.ui.components.TaskTimeBadge
import com.example.ui.components.formatShortDate
import com.example.ui.components.isDateOverdue
import com.example.ui.theme.CrimsonBg
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.util.NotificationHelper
import kotlinx.coroutines.delay

enum class TaskFilter(val title: String) {
  ALL("الكل"),
  PENDING("قيد التنفيذ"),
  TODAY("اليوم"),
  URGENT("عاجل جداً"),
  COMPLETED("المكتملة")
}

@Composable
fun TasksScreen(
  tasks: List<TaskEntity>,
  projects: List<ProjectEntity>,
  onToggleTask: (TaskEntity) -> Unit,
  onAddTask: (
    title: String,
    description: String,
    priority: TaskPriority,
    category: String,
    dueDate: Long,
    dueTime: String,
    hasReminder: Boolean,
    reminderMinutes: Int,
    requireConfirmation: Boolean,
    projectId: Int?,
    estimatedDuration: String,
    effortLevel: String,
    locationContext: String,
    assignedTo: String,
    recurrence: String,
    tags: String,
    initialSubtasks: List<SubtaskItem>
  ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
  onDeleteTask: (TaskEntity) -> Unit,
  onUpdateTask: (TaskEntity) -> Unit,
  onUpdateTaskSubtasks: (TaskEntity, List<SubtaskItem>) -> Unit = { _, _ -> },
  onAddFocusMinutes: (TaskEntity, Int) -> Unit = { _, _ -> },
  onConfirmTaskCompletion: (TaskEntity) -> Unit = {},
  onOpenAiAdvisor: () -> Unit
) {
  val context = LocalContext.current
  var selectedFilter by remember { mutableStateOf(TaskFilter.ALL) }
  var searchQuery by remember { mutableStateOf("") }
  var showAddDialog by remember { mutableStateOf(false) }
  var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }
  var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }
  var taskToConfirm by remember { mutableStateOf<TaskEntity?>(null) }
  var taskForPomodoro by remember { mutableStateOf<TaskEntity?>(null) }

  val filteredTasks = remember(tasks, selectedFilter, searchQuery) {
    val now = System.currentTimeMillis()
    tasks.filter { task ->
      val matchesSearch = searchQuery.isBlank() ||
        task.title.contains(searchQuery, ignoreCase = true) ||
        task.category.contains(searchQuery, ignoreCase = true) ||
        task.description.contains(searchQuery, ignoreCase = true) ||
        task.assignedTo.contains(searchQuery, ignoreCase = true) ||
        task.locationContext.contains(searchQuery, ignoreCase = true) ||
        task.tags.contains(searchQuery, ignoreCase = true)

      val matchesFilter = when (selectedFilter) {
        TaskFilter.ALL -> true
        TaskFilter.PENDING -> !task.isCompleted
        TaskFilter.COMPLETED -> task.isCompleted
        TaskFilter.URGENT -> task.priority == TaskPriority.URGENT && !task.isCompleted
        TaskFilter.TODAY -> {
          val diff = Math.abs(task.dueDate - now)
          diff <= 86400000L && !task.isCompleted
        }
      }
      matchesSearch && matchesFilter
    }
  }

  Box(modifier = Modifier.fillMaxSize().testTag("tasks_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 120.dp)
    ) {
      item {
        AppHeader(
          title = "إدارة المهام والتركيز التنفيذي",
          subtitle = "تنظيم المهام التنفيذية، أزرار التأكيد والمتابعة، والمؤقتات",
          onAiClick = onOpenAiAdvisor
        )
      }

      // Search & Filters bar
      item {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("بحث في المهام، المسؤول، المكان، الوسوم...") },
            leadingIcon = {
              Icon(Icons.Default.Search, contentDescription = "بحث")
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Default.Clear, contentDescription = "مسح")
                }
              }
            },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("task_search_input")
          )

          Spacer(modifier = Modifier.height(10.dp))

          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            items(TaskFilter.values()) { filter ->
              FilterChip(
                selected = selectedFilter == filter,
                onClick = { selectedFilter = filter },
                label = { Text(filter.title) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NavyPrimary,
                  selectedLabelColor = Color.White
                )
              )
            }
          }
        }
      }

      // Tasks count status
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "المهام المعروضة: ${filteredTasks.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          val completedCount = tasks.count { it.isCompleted }
          Text(
            text = "المكتمل: $completedCount من ${tasks.size}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = EmeraldSuccess
          )
        }
      }

      if (filteredTasks.isEmpty()) {
        item {
          EmptyStateCard(
            title = "لا توجد مهام مطابقة",
            description = "لم يتم العثور على أي مهام في هذا التصنيف. يمكنك إنشاء مهمة تنفيذية جديدة بكل سهولة.",
            actionLabel = "إضافة مهمة جديدة",
            onActionClick = { showAddDialog = true }
          )
        }
      } else {
        items(filteredTasks, key = { it.id }) { task ->
          val linkedProject = projects.firstOrNull { it.id == task.projectId }
          ExpandableTaskCard(
            task = task,
            projectName = linkedProject?.title,
            onToggle = {
              if (task.requireConfirmation && !task.isConfirmed && !task.isCompleted) {
                taskToConfirm = task
              } else {
                onToggleTask(task)
              }
            },
            onConfirmCompletedClick = {
              if (task.requireConfirmation && !task.isConfirmed && !task.isCompleted) {
                taskToConfirm = task
              } else {
                onToggleTask(task)
              }
            },
            onConfirmClick = {
              taskToConfirm = task
            },
            onStartPomodoro = {
              taskForPomodoro = task
            },
            onUpdateSubtasks = { updatedList ->
              onUpdateTaskSubtasks(task, updatedList)
            },
            onSendNotificationTest = {
              NotificationHelper.sendTaskReminderNotification(
                context = context,
                taskId = task.id,
                title = task.title,
                timeText = task.dueTime,
                requireConfirmation = task.requireConfirmation
              )
              Toast.makeText(context, "🔔 تم إرسال إشعار التذكير بالمهمة!", Toast.LENGTH_SHORT).show()
            },
            onEdit = { taskToEdit = task },
            onDelete = { taskToDelete = task }
          )
        }
      }
    }

    // Floating Action Button
    FloatingActionButton(
      onClick = { showAddDialog = true },
      containerColor = NavyPrimary,
      contentColor = Color.White,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 20.dp, bottom = 90.dp)
        .testTag("add_task_fab")
    ) {
      Icon(Icons.Default.Add, contentDescription = "إضافة مهمة")
    }
  }

  // Add Task Dialog with Rich Optional Properties
  if (showAddDialog) {
    AddTaskDialog(
      projects = projects,
      onDismiss = { showAddDialog = false },
      onConfirm = { title, desc, priority, category, dueDate, dueTime, hasReminder, reminderMinutes, requireConfirmation, projectId, estimatedDuration, effortLevel, locationContext, assignedTo, recurrence, tags, subtasks ->
        onAddTask(
          title,
          desc,
          priority,
          category,
          dueDate,
          dueTime,
          hasReminder,
          reminderMinutes,
          requireConfirmation,
          projectId,
          estimatedDuration,
          effortLevel,
          locationContext,
          assignedTo,
          recurrence,
          tags,
          subtasks
        )
        showAddDialog = false
      }
    )
  }

  // Edit Task Dialog
  if (taskToEdit != null) {
    EditTaskDialog(
      task = taskToEdit!!,
      projects = projects,
      onDismiss = { taskToEdit = null },
      onConfirm = { updatedTask ->
        onUpdateTask(updatedTask)
        taskToEdit = null
      }
    )
  }

  // Pomodoro Focus Timer Dialog
  if (taskForPomodoro != null) {
    PomodoroTimerDialog(
      task = taskForPomodoro!!,
      onDismiss = { taskForPomodoro = null },
      onSaveFocusMinutes = { minutesSpent ->
        onAddFocusMinutes(taskForPomodoro!!, minutesSpent)
        Toast.makeText(context, "🎯 رائع! تم تسجيل $minutesSpent دقيقة تركيز في المهمة", Toast.LENGTH_LONG).show()
        taskForPomodoro = null
      }
    )
  }

  // Task Confirmation Dialog (تأكيد إنجاز المهمة الإدارية)
  if (taskToConfirm != null) {
    AlertDialog(
      onDismissRequest = { taskToConfirm = null },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Security, contentDescription = null, tint = NavyPrimary)
          Spacer(modifier = Modifier.width(8.dp))
          Text("تأكيد إنجاز المهمة الإدارية", fontWeight = FontWeight.Bold)
        }
      },
      text = {
        Column {
          Text(
            text = "هذه المهمة تتطلب تأكيداً إدارياً رسمياً لتوثيق إنجازها واعتمادها:",
            style = MaterialTheme.typography.bodyMedium
          )
          Spacer(modifier = Modifier.height(10.dp))
          Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = taskToConfirm?.title.orEmpty(),
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )
              if (!taskToConfirm?.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = taskToConfirm?.description.orEmpty(),
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF64748B)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "🕒 الوقت: ${taskToConfirm?.dueTime} | 📅 ${formatShortDate(taskToConfirm?.dueDate ?: 0L)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF334155)
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            taskToConfirm?.let { onConfirmTaskCompletion(it) }
            Toast.makeText(context, "تم تأكيد إنجاز المهمة بنجاح 🛡️", Toast.LENGTH_SHORT).show()
            taskToConfirm = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
        ) {
          Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("تأكيد واعتماد الإنجاز")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { taskToConfirm = null }) {
          Text("إلغاء")
        }
      }
    )
  }

  // Delete Confirmation Dialog
  if (taskToDelete != null) {
    AlertDialog(
      onDismissRequest = { taskToDelete = null },
      title = { Text("حذف المهمة") },
      text = { Text("هل أنت متأكد من رغبتك في حذف المهمة '${taskToDelete?.title}'؟") },
      confirmButton = {
        Button(
          onClick = {
            taskToDelete?.let { onDeleteTask(it) }
            taskToDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonDanger)
        ) {
          Text("حذف")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { taskToDelete = null }) {
          Text("إلغاء")
        }
      }
    )
  }
}

/**
 * In-place Expandable Task Card with Confirmation Action Buttons & Full Details
 */
@Composable
fun ExpandableTaskCard(
  task: TaskEntity,
  projectName: String?,
  onToggle: () -> Unit,
  onConfirmCompletedClick: () -> Unit,
  onConfirmClick: () -> Unit,
  onStartPomodoro: () -> Unit,
  onUpdateSubtasks: (List<SubtaskItem>) -> Unit,
  onSendNotificationTest: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  var isExpanded by remember { mutableStateOf(false) }
  val isOverdue = !task.isCompleted && isDateOverdue(task.dueDate)
  var newSubtaskText by remember { mutableStateOf("") }
  val subtasks = remember(task.subtasksJson) { task.getSubtasks() }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 5.dp)
      .animateContentSize(animationSpec = tween(durationMillis = 280))
      .testTag("task_card_${task.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (task.isCompleted) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 1.5.dp),
    border = if (isExpanded) androidx.compose.foundation.BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.3f)) else null
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { isExpanded = !isExpanded }
        .padding(14.dp)
    ) {
      // Top Row: Checkbox, Title, and Priority Badge
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Checkbox(
          checked = task.isCompleted,
          onCheckedChange = { onToggle() },
          colors = CheckboxDefaults.colors(
            checkedColor = EmeraldSuccess,
            uncheckedColor = MaterialTheme.colorScheme.outline
          ),
          modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = task.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (task.isCompleted) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            maxLines = if (isExpanded) 4 else 2,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        PriorityBadge(priority = task.priority)

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(
          onClick = { isExpanded = !isExpanded },
          modifier = Modifier.size(26.dp)
        ) {
          Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (isExpanded) "طي" else "توسيع",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Compact Info Row (Always Visible in Collapsed State): Creation Date, Due Date, Category, and "تمت المهمة" Button
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f)
        ) {
          // Date of Addition / Creation
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xFFF1F5F9)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                tint = Color(0xFF64748B),
                modifier = Modifier.size(11.dp)
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "أضيفت: ${formatShortDate(task.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B),
                fontSize = 10.sp
              )
            }
          }

          // Category Badge
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Text(
              text = task.category,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              fontSize = 10.sp
            )
          }

          if (isOverdue) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = CrimsonBg
            ) {
              Text(
                text = "متأخرة",
                style = MaterialTheme.typography.labelSmall,
                color = CrimsonDanger,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                fontSize = 10.sp
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Prominent Confirmation / Action Button
        if (task.isCompleted) {
          Button(
            onClick = onToggle,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFFDCFCE7),
              contentColor = Color(0xFF166534)
            ),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.height(30.dp)
          ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "مكتملة ✓", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }
        } else if (task.requireConfirmation && !task.isConfirmed) {
          Button(
            onClick = onConfirmClick,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFFEDE9FE),
              contentColor = Color(0xFF6D28D9)
            ),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.height(30.dp)
          ) {
            Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "تأكيد المهمة", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }
        } else {
          Button(
            onClick = onConfirmCompletedClick,
            colors = ButtonDefaults.buttonColors(
              containerColor = EmeraldSuccess,
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.height(30.dp).testTag("task_complete_button_${task.id}")
          ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "تمت المهمة", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }
        }
      }

      // ================= EXPANDED DETAILS IN-PLACE =================
      AnimatedVisibility(
        visible = isExpanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
        ) {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 6.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
          )

          // Description
          if (task.description.isNotBlank()) {
            Text(
              text = "📝 التفاصيل والملاحظات:",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = NavyDark
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = task.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
          }

          // Grid of Rich Optional Executive Attributes
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(Color(0xFFF8FAFC))
              .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            // Due Date & Time
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "موعد الاستحقاق:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              }
              Text(
                text = "${formatShortDate(task.dueDate)} - الساعة ${task.dueTime}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isOverdue) CrimsonDanger else Color(0xFF1E293B)
              )
            }

            // Duration & Effort Level
            if (task.estimatedDuration.isNotBlank() || task.effortLevel.isNotBlank()) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                if (task.estimatedDuration.isNotBlank()) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "المدة التقديرية: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    Text(text = task.estimatedDuration, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  }
                }
                if (task.effortLevel.isNotBlank()) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "الجهد: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    Text(text = task.effortLevel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }

            // Location Context & Assigned To
            if (task.locationContext.isNotBlank() || task.assignedTo.isNotBlank()) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                if (task.locationContext.isNotBlank()) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "المكان: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    Text(text = task.locationContext, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  }
                }
                if (task.assignedTo.isNotBlank()) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "المسؤول: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    Text(text = task.assignedTo, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }

            // Recurrence & Tags
            if (task.recurrence.isNotBlank() || task.tags.isNotBlank()) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                if (task.recurrence.isNotBlank()) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Repeat, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "التكرار: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    Text(text = task.recurrence, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  }
                }
                if (task.tags.isNotBlank()) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🏷️ ", fontSize = 11.sp)
                    Text(text = "الوسوم: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    Text(text = task.tags, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }

            // Linked Project
            if (projectName != null) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.BusinessCenter, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "المشروع: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                Text(text = projectName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Subtasks Checklist Widget
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF1F5F9),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = "📋", fontSize = 14.sp)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (subtasks.isEmpty()) "قائمة المهام الفرعية (إضافة خطوات)" else "خطوات الإنجاز (${task.completedSubtasksCount}/${task.subtasksCount})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF334155)
                  )
                }

                if (subtasks.isNotEmpty()) {
                  Text(
                    text = "${(task.subtasksProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldSuccess
                  )
                }
              }

              if (subtasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                  progress = { task.subtasksProgress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                  color = EmeraldSuccess,
                  trackColor = Color(0xFFCBD5E1)
                )
              }

              Spacer(modifier = Modifier.height(8.dp))

              subtasks.forEachIndexed { index, subtask ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Checkbox(
                    checked = subtask.isDone,
                    onCheckedChange = { isChecked ->
                      val updated = subtasks.toMutableList()
                      updated[index] = subtask.copy(isDone = isChecked)
                      onUpdateSubtasks(updated)
                    },
                    colors = CheckboxDefaults.colors(checkedColor = EmeraldSuccess),
                    modifier = Modifier.size(24.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = subtask.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (subtask.isDone) Color(0xFF94A3B8) else Color(0xFF1E293B),
                    textDecoration = if (subtask.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    modifier = Modifier.weight(1f)
                  )
                  IconButton(
                    onClick = {
                      val updated = subtasks.toMutableList()
                      updated.removeAt(index)
                      onUpdateSubtasks(updated)
                    },
                    modifier = Modifier.size(22.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.Close,
                      contentDescription = "حذف الخطوة",
                      tint = Color(0xFF94A3B8),
                      modifier = Modifier.size(14.dp)
                    )
                  }
                }
              }

              // Add quick subtask input
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                OutlinedTextField(
                  value = newSubtaskText,
                  onValueChange = { newSubtaskText = it },
                  placeholder = { Text("+ إضافة خطوة فرعية جديدة...", fontSize = 11.sp) },
                  singleLine = true,
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                  onClick = {
                    if (newSubtaskText.isNotBlank()) {
                      val updated = subtasks.toMutableList()
                      updated.add(SubtaskItem(title = newSubtaskText.trim(), isDone = false))
                      onUpdateSubtasks(updated)
                      newSubtaskText = ""
                    }
                  },
                  enabled = newSubtaskText.isNotBlank(),
                  modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (newSubtaskText.isNotBlank()) NavyPrimary else Color(0xFFE2E8F0))
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "إضافة",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Bottom Action Bar inside Expanded Card
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Pomodoro Focus Launcher
            OutlinedButton(
              onClick = onStartPomodoro,
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
              modifier = Modifier.height(32.dp)
            ) {
              Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (task.focusMinutes > 0) "تركيز (${task.focusMinutes}د)" else "مؤقت التركيز",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF2563EB),
                fontWeight = FontWeight.Bold
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              // Notification Trigger
              IconButton(
                onClick = onSendNotificationTest,
                modifier = Modifier.size(32.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.NotificationsActive,
                  contentDescription = "تنبيه تجريبي",
                  tint = GoldAccent,
                  modifier = Modifier.size(18.dp)
                )
              }

              // Edit Button
              IconButton(
                onClick = onEdit,
                modifier = Modifier.size(32.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Edit,
                  contentDescription = "تعديل",
                  tint = NavyPrimary,
                  modifier = Modifier.size(18.dp)
                )
              }

              // Delete Button
              IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Delete,
                  contentDescription = "حذف",
                  tint = CrimsonDanger,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun PomodoroTimerDialog(
  task: TaskEntity,
  onDismiss: () -> Unit,
  onSaveFocusMinutes: (Int) -> Unit
) {
  var selectedTotalMinutes by remember { mutableIntStateOf(25) }
  var secondsLeft by remember { mutableIntStateOf(25 * 60) }
  var isRunning by remember { mutableStateOf(false) }
  var totalElapsedSeconds by remember { mutableIntStateOf(0) }

  // Countdown timer engine
  LaunchedEffect(isRunning, secondsLeft) {
    if (isRunning && secondsLeft > 0) {
      delay(1000L)
      secondsLeft -= 1
      totalElapsedSeconds += 1
    } else if (secondsLeft == 0 && isRunning) {
      isRunning = false
    }
  }

  val minutesDisplay = secondsLeft / 60
  val secondsDisplay = secondsLeft % 60
  val progress = if (selectedTotalMinutes > 0) {
    1f - (secondsLeft.toFloat() / (selectedTotalMinutes * 60f))
  } else 0f

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Timer, contentDescription = null, tint = NavyPrimary)
        Spacer(modifier = Modifier.width(8.dp))
        Text("مؤقت بومودورو للتركيز التنفيذي", fontWeight = FontWeight.Bold, fontSize = 16.sp)
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = task.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = NavyDark,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Circular Timer Gauge
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.size(150.dp)
        ) {
          CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(140.dp),
            strokeWidth = 10.dp,
            color = if (isRunning) EmeraldSuccess else NavyPrimary,
            trackColor = Color(0xFFE2E8F0)
          )

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = String.format("%02d:%02d", minutesDisplay, secondsDisplay),
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = if (isRunning) EmeraldSuccess else NavyDark
            )
            Text(
              text = if (isRunning) "جلسة نشطة ⚡" else if (secondsLeft == 0) "اكتملت الجلسة! 🎉" else "جاهز للبدء",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preset Duration Chips
        Text(text = "اختر مدة الجلسة:", style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(15, 25, 45, 60).forEach { mins ->
            FilterChip(
              selected = selectedTotalMinutes == mins,
              onClick = {
                if (!isRunning) {
                  selectedTotalMinutes = mins
                  secondsLeft = mins * 60
                }
              },
              label = { Text("${mins}د") },
              enabled = !isRunning
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Control Buttons (Play / Pause / Reset)
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Button(
            onClick = { isRunning = !isRunning },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isRunning) Color(0xFFD97706) else NavyPrimary
            ),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(
              imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isRunning) "إيقاف مؤقت" else "بدء التركيز")
          }

          OutlinedButton(
            onClick = {
              isRunning = false
              secondsLeft = selectedTotalMinutes * 60
            },
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "إعادة ضبط", modifier = Modifier.size(18.dp))
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val minutesSpent = (totalElapsedSeconds / 60).coerceAtLeast(if (secondsLeft == 0) selectedTotalMinutes else 1)
          onSaveFocusMinutes(minutesSpent)
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
      ) {
        Text("حفظ دقائق التركيز (${(totalElapsedSeconds / 60).coerceAtLeast(1)}د)")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إغلاق")
      }
    }
  )
}

/**
 * Add Task Full-Screen Page with Rich Optional Properties
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
  projects: List<ProjectEntity>,
  onDismiss: () -> Unit,
  onConfirm: (
    title: String,
    description: String,
    priority: TaskPriority,
    category: String,
    dueDate: Long,
    dueTime: String,
    hasReminder: Boolean,
    reminderMinutes: Int,
    requireConfirmation: Boolean,
    projectId: Int?,
    estimatedDuration: String,
    effortLevel: String,
    locationContext: String,
    assignedTo: String,
    recurrence: String,
    tags: String,
    subtasks: List<SubtaskItem>
  ) -> Unit
) {
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("عام") }
  var priority by remember { mutableStateOf(TaskPriority.HIGH) }
  var dueTime by remember { mutableStateOf("09:00") }
  var hasReminder by remember { mutableStateOf(true) }
  var reminderMinutes by remember { mutableStateOf(15) }
  var requireConfirmation by remember { mutableStateOf(false) }
  var selectedProjectId by remember { mutableStateOf<Int?>(null) }
  var daysFromNow by remember { mutableStateOf(1) }

  // Rich Optional Properties
  var estimatedDuration by remember { mutableStateOf("") }
  var effortLevel by remember { mutableStateOf("") }
  var locationContext by remember { mutableStateOf("") }
  var assignedTo by remember { mutableStateOf("") }
  var recurrence by remember { mutableStateOf("") }
  var tags by remember { mutableStateOf("") }

  // Subtasks list in Add Screen
  val subtaskList = remember { androidx.compose.runtime.mutableStateListOf<SubtaskItem>() }
  var newSubtaskInput by remember { mutableStateOf("") }

  val presetCategories = listOf("عام", "إدارة", "مالي", "تسويق", "تقنية", "اجتماعات", "مشاريع", "شخصي")
  val presetTimes = listOf("09:00", "11:30", "14:00", "16:30", "18:00", "20:00")
  val presetDurations = listOf("15 دقيقة", "30 دقيقة", "45 دقيقة", "1 ساعة", "ساعتان", "4 ساعات")
  val presetEfforts = listOf("خفيف 🟢", "متوسط 🟡", "مكثف 🔴")
  val presetLocations = listOf("المكتب 🏢", "عن بعد 💻", "ميداني 🚗", "المنزل 🏠")
  val presetRecurrences = listOf("بدون تكرار", "يومياً", "أسبوعياً", "شهرياً")

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        TopAppBar(
          title = {
            Text("إضافة مهمة جديدة", fontWeight = FontWeight.Bold, fontSize = 18.sp)
          },
          navigationIcon = {
            IconButton(onClick = onDismiss) {
              Icon(Icons.Default.Close, contentDescription = "إلغاء")
            }
          },
          actions = {
            Button(
              onClick = {
                if (title.isNotBlank()) {
                  val due = System.currentTimeMillis() + (daysFromNow * 86400000L)
                  onConfirm(
                    title,
                    description,
                    priority,
                    category,
                    due,
                    dueTime,
                    hasReminder,
                    reminderMinutes,
                    requireConfirmation,
                    selectedProjectId,
                    estimatedDuration,
                    effortLevel,
                    locationContext,
                    assignedTo,
                    recurrence,
                    tags,
                    subtaskList.toList()
                  )
                }
              },
              enabled = title.isNotBlank(),
              colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.padding(end = 8.dp).testTag("submit_add_task_btn")
            ) {
              Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("حفظ المهمة")
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        )
      }
    ) { innerPadding ->
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Section 1: Title & Details
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("1. بيانات المهمة الأساسية *", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)

              OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان المهمة *") },
                placeholder = { Text("مثال: مراجعة الميزانية التشغيلية للشهر القادم") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_task_title_input")
              )

              OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("التفاصيل والملاحظات التنفيذية") },
                placeholder = { Text("أهداف المهمة، المتطلبات، والملاحظات...") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }

        // Section 2: Priority & Category
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("2. الأولوية والتصنيف", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)

              Text(text = "مستوى الأولوية:", style = MaterialTheme.typography.labelSmall)
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                TaskPriority.values().forEach { p ->
                  FilterChip(
                    selected = priority == p,
                    onClick = { priority = p },
                    label = { Text(p.labelAr, fontSize = 12.sp) }
                  )
                }
              }

              Text(text = "التصنيف:", style = MaterialTheme.typography.labelSmall)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(presetCategories) { cat ->
                  FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat, fontSize = 12.sp) }
                  )
                }
              }
            }
          }
        }

        // Section 3: Due Date & Time
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("3. الموعد والوقت المستهدف", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = dueTime,
                  onValueChange = { dueTime = it },
                  label = { Text("الوقت المحدد") },
                  singleLine = true,
                  modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                  value = if (daysFromNow == 0) "اليوم" else if (daysFromNow == 1) "غداً" else "بعد $daysFromNow أيام",
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("الموعد") },
                  modifier = Modifier.weight(1f)
                )
              }

              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(0 to "اليوم 📅", 1 to "غداً 🗓️", 2 to "بعد يومين", 3 to "بعد 3 أيام", 7 to "بعد أسبوع")) { (d, label) ->
                  FilterChip(
                    selected = daysFromNow == d,
                    onClick = { daysFromNow = d },
                    label = { Text(label, fontSize = 11.sp) }
                  )
                }
              }

              Text(text = "أوقات مقترحة:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(presetTimes) { time ->
                  FilterChip(
                    selected = dueTime == time,
                    onClick = { dueTime = time },
                    label = { Text(time, fontSize = 11.sp) }
                  )
                }
              }
            }
          }
        }

        // Section 4: Subtasks Breakdown
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("4. المهام الفرعية وخطوات التنفيذ (اختياري)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                OutlinedTextField(
                  value = newSubtaskInput,
                  onValueChange = { newSubtaskInput = it },
                  placeholder = { Text("إضافة خطوة فرعية...") },
                  singleLine = true,
                  modifier = Modifier.weight(1f)
                )

                IconButton(
                  onClick = {
                    if (newSubtaskInput.isNotBlank()) {
                      subtaskList.add(SubtaskItem(title = newSubtaskInput.trim()))
                      newSubtaskInput = ""
                    }
                  },
                  modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavyPrimary)
                ) {
                  Icon(Icons.Default.Add, contentDescription = "إضافة خطوة", tint = Color.White)
                }
              }

              if (subtaskList.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  subtaskList.forEachIndexed { index, subtask ->
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = Color(0xFFF8FAFC),
                      modifier = Modifier.fillMaxWidth()
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                      ) {
                        Text(text = "• ${subtask.title}", style = MaterialTheme.typography.bodySmall, color = NavyDark)
                        IconButton(
                          onClick = { subtaskList.removeAt(index) },
                          modifier = Modifier.size(24.dp)
                        ) {
                          Icon(Icons.Default.Close, contentDescription = "حذف", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Section 5: Rich Executive Options (Duration, Effort, Location, Assignee, Tags, Recurrence)
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("5. خصائص تنفيذية تفصيلية (المدة، الجهد، المكان، التفويض...)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)

              // Estimated Duration
              Text(text = "⏱️ المدة التقديرية:", style = MaterialTheme.typography.labelSmall)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(presetDurations) { dur ->
                  FilterChip(
                    selected = estimatedDuration == dur,
                    onClick = { estimatedDuration = if (estimatedDuration == dur) "" else dur },
                    label = { Text(dur, fontSize = 11.sp) }
                  )
                }
              }

              // Effort Level
              Text(text = "⚡ مستوى الجهد:", style = MaterialTheme.typography.labelSmall)
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                presetEfforts.forEach { eff ->
                  FilterChip(
                    selected = effortLevel == eff,
                    onClick = { effortLevel = if (effortLevel == eff) "" else eff },
                    label = { Text(eff, fontSize = 11.sp) }
                  )
                }
              }

              // Location Context
              Text(text = "📍 مكان التنفيذ:", style = MaterialTheme.typography.labelSmall)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(presetLocations) { loc ->
                  FilterChip(
                    selected = locationContext == loc,
                    onClick = { locationContext = if (locationContext == loc) "" else loc },
                    label = { Text(loc, fontSize = 11.sp) }
                  )
                }
              }

              // Assigned Person & Tags
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = assignedTo,
                  onValueChange = { assignedTo = it },
                  label = { Text("المسؤول / المفوض") },
                  placeholder = { Text("أحمد، سارة...") },
                  singleLine = true,
                  modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                  value = tags,
                  onValueChange = { tags = it },
                  label = { Text("الوسوم") },
                  placeholder = { Text("مالي، عاجل") },
                  singleLine = true,
                  modifier = Modifier.weight(1f)
                )
              }

              // Recurrence selector
              Text(text = "🔄 التكرار:", style = MaterialTheme.typography.labelSmall)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(presetRecurrences) { rec ->
                  FilterChip(
                    selected = recurrence == rec,
                    onClick = { recurrence = if (recurrence == rec) "" else rec },
                    label = { Text(rec, fontSize = 11.sp) }
                  )
                }
              }
            }
          }
        }

        // Section 6: Reminders, Confirmation and Projects
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("6. التنبيهات وإجراءات التأكيد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = "🔔 تفعيل إشعار وتنبيه المهمة", style = MaterialTheme.typography.bodySmall)
                Switch(
                  checked = hasReminder,
                  onCheckedChange = { hasReminder = it },
                  colors = SwitchDefaults.colors(checkedThumbColor = NavyPrimary)
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = "🛡️ طلب تأكيد إداري عند الإنجاز", style = MaterialTheme.typography.bodySmall)
                Switch(
                  checked = requireConfirmation,
                  onCheckedChange = { requireConfirmation = it },
                  colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF7C3AED))
                )
              }

              if (projects.isNotEmpty()) {
                Text(text = "🚀 ربط بمشروع محدد:", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  item {
                    FilterChip(
                      selected = selectedProjectId == null,
                      onClick = { selectedProjectId = null },
                      label = { Text("بدون مشروع") }
                    )
                  }
                  items(projects) { p ->
                    FilterChip(
                      selected = selectedProjectId == p.id,
                      onClick = { selectedProjectId = p.id },
                      label = { Text(p.title, maxLines = 1) }
                    )
                  }
                }
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(40.dp))
        }
      }
    }
  }
}

/**
 * Edit Task Dialog with Rich Properties Support
 */
@Composable
fun EditTaskDialog(
  task: TaskEntity,
  projects: List<ProjectEntity>,
  onDismiss: () -> Unit,
  onConfirm: (TaskEntity) -> Unit
) {
  var title by remember { mutableStateOf(task.title) }
  var description by remember { mutableStateOf(task.description) }
  var category by remember { mutableStateOf(task.category) }
  var priority by remember { mutableStateOf(task.priority) }
  var dueTime by remember { mutableStateOf(task.dueTime) }
  var hasReminder by remember { mutableStateOf(task.hasReminder) }
  var requireConfirmation by remember { mutableStateOf(task.requireConfirmation) }
  var selectedProjectId by remember { mutableStateOf(task.projectId) }
  var estimatedDuration by remember { mutableStateOf(task.estimatedDuration) }
  var effortLevel by remember { mutableStateOf(task.effortLevel) }
  var locationContext by remember { mutableStateOf(task.locationContext) }
  var assignedTo by remember { mutableStateOf(task.assignedTo) }
  var recurrence by remember { mutableStateOf(task.recurrence) }
  var tags by remember { mutableStateOf(task.tags) }

  val presetCategories = listOf("عام", "إدارة", "مالي", "تسويق", "تقنية", "اجتماعات", "مشاريع", "شخصي")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("تعديل تفاصيل المهمة", fontWeight = FontWeight.Bold) },
    text = {
      LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        item {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("عنوان المهمة") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }

        item {
          OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("التفاصيل") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
          )
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = category,
              onValueChange = { category = it },
              label = { Text("التصنيف") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
              value = dueTime,
              onValueChange = { dueTime = it },
              label = { Text("الوقت") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = estimatedDuration,
              onValueChange = { estimatedDuration = it },
              label = { Text("المدة التقديرية") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
              value = locationContext,
              onValueChange = { locationContext = it },
              label = { Text("المكان") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = assignedTo,
              onValueChange = { assignedTo = it },
              label = { Text("المسؤول") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
              value = tags,
              onValueChange = { tags = it },
              label = { Text("الوسوم") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(text = "🔔 تفعيل الإشعار والتذكير", style = MaterialTheme.typography.bodySmall)
            Switch(checked = hasReminder, onCheckedChange = { hasReminder = it })
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(text = "🛡️ تتطلب تأكيد إداري", style = MaterialTheme.typography.bodySmall)
            Switch(checked = requireConfirmation, onCheckedChange = { requireConfirmation = it })
          }
        }

        item {
          Text(text = "الأولوية:", style = MaterialTheme.typography.labelMedium)
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            TaskPriority.values().forEach { p ->
              FilterChip(
                selected = priority == p,
                onClick = { priority = p },
                label = { Text(p.labelAr, fontSize = 11.sp) }
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onConfirm(
              task.copy(
                title = title.trim(),
                description = description.trim(),
                category = category.trim(),
                priority = priority,
                dueTime = dueTime.trim(),
                hasReminder = hasReminder,
                requireConfirmation = requireConfirmation,
                projectId = selectedProjectId,
                estimatedDuration = estimatedDuration.trim(),
                effortLevel = effortLevel.trim(),
                locationContext = locationContext.trim(),
                assignedTo = assignedTo.trim(),
                recurrence = recurrence.trim(),
                tags = tags.trim()
              )
            )
          }
        },
        enabled = title.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
      ) {
        Text("حفظ التعديلات")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    }
  )
}
