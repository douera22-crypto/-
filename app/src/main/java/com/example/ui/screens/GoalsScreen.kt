package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalEntity
import com.example.data.model.GoalSuggestion
import com.example.data.model.SuggestionsBank
import com.example.ui.components.AppHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatNumber
import com.example.ui.components.formatShortDate
import com.example.ui.theme.CrimsonBg
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldBg
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary

@Composable
fun GoalsScreen(
  goals: List<GoalEntity>,
  onAddGoal: (String, String, String, Long, Double, Double, String) -> Unit,
  onUpdateGoalProgress: (GoalEntity, Double) -> Unit,
  onDeleteGoal: (GoalEntity) -> Unit,
  onAcceptGoalSuggestion: (GoalSuggestion) -> Unit = {},
  onOpenAiAdvisor: () -> Unit
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  var selectedCategory by remember { mutableStateOf("الكل") }
  var showAddDialog by remember { mutableStateOf(false) }
  var goalToDelete by remember { mutableStateOf<GoalEntity?>(null) }
  var goalToUpdateProgress by remember { mutableStateOf<GoalEntity?>(null) }

  val categories = listOf("الكل", "مالي", "مهني", "شخصي", "تطوير ذات", "مشروع")

  val filteredGoals = remember(goals, selectedCategory) {
    if (selectedCategory == "الكل") goals
    else goals.filter { it.category == selectedCategory }
  }

  Box(modifier = Modifier.fillMaxSize().testTag("goals_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 120.dp)
    ) {
      item {
        AppHeader(
          title = "الأهداف والعداد التنازلي",
          subtitle = "تتبع مسار الأهداف، العداد التنازلي التفاعلي ونسب الإنجاز",
          onAiClick = onOpenAiAdvisor
        )
      }

      // Filter chips
      item {
        LazyRow(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(categories) { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = GoldAccent,
                selectedLabelColor = Color.White
              )
            )
          }
        }
      }

      // Summary Header
      item {
        val totalCount = goals.size
        val achievedCount = goals.count { it.isAchieved || it.progressPercent >= 100 }
        val avgProgress = if (totalCount > 0) goals.sumOf { it.progressPercent } / totalCount else 0

        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "معدل تحقيق الأهداف",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = "$avgProgress% إنجاز كلي",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = GoldAccent
              )
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = EmeraldBg
            ) {
              Text(
                text = "تم تحقيق $achievedCount من $totalCount",
                color = EmeraldSuccess,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }
        }
      }

      if (filteredGoals.isEmpty()) {
        item {
          EmptyStateCard(
            title = "لا توجد أهداف في هذا التصنيف",
            description = "حدد أهدافك المالية، المهنية، والتطويرية لبدء قياس تقدمك والعد التنازلي.",
            actionLabel = "إضافة هدف جديد",
            onActionClick = { showAddDialog = true }
          )
        }
      } else {
        items(filteredGoals, key = { it.id }) { goal ->
          GoalCard(
            goal = goal,
            onQuickStep = { delta ->
              val newVal = (goal.currentValue + delta).coerceIn(0.0, goal.targetValue)
              onUpdateGoalProgress(goal, newVal)
            },
            onUpdateClick = { goalToUpdateProgress = goal },
            onDeleteClick = { goalToDelete = goal }
          )
        }
      }
    }

    // FAB Add Goal
    FloatingActionButton(
      onClick = { showAddDialog = true },
      containerColor = GoldAccent,
      contentColor = Color.White,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 20.dp, bottom = 90.dp)
        .testTag("add_goal_fab")
    ) {
      Icon(Icons.Default.Add, contentDescription = "إضافة هدف")
    }
  }

  if (showAddDialog) {
    AddGoalDialog(
      onDismiss = { showAddDialog = false },
      onConfirm = { title, desc, cat, targetDate, targetVal, currentVal, unit ->
        onAddGoal(title, desc, cat, targetDate, targetVal, currentVal, unit)
        showAddDialog = false
      }
    )
  }

  if (goalToUpdateProgress != null) {
    UpdateGoalProgressDialog(
      goal = goalToUpdateProgress!!,
      onDismiss = { goalToUpdateProgress = null },
      onConfirm = { newVal ->
        onUpdateGoalProgress(goalToUpdateProgress!!, newVal)
        goalToUpdateProgress = null
      }
    )
  }

  if (goalToDelete != null) {
    AlertDialog(
      onDismissRequest = { goalToDelete = null },
      title = { Text("حذف الهدف") },
      text = { Text("هل أنت متأكد من حذف الهدف '${goalToDelete?.title}'؟") },
      confirmButton = {
        Button(
          onClick = {
            goalToDelete?.let { onDeleteGoal(it) }
            goalToDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonDanger)
        ) {
          Text("حذف")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { goalToDelete = null }) {
          Text("إلغاء")
        }
      }
    )
  }
}

@Composable
fun GoalCard(
  goal: GoalEntity,
  onQuickStep: (Double) -> Unit,
  onUpdateClick: () -> Unit,
  onDeleteClick: () -> Unit
) {
  val isAchieved = goal.isAchieved || goal.progressPercent >= 100
  val progressFraction = (goal.progressPercent / 100f).coerceIn(0f, 1f)
  var isExpanded by remember { mutableStateOf(false) }

  // Countdown calculations (Item 16)
  val now = System.currentTimeMillis()
  val diffMillis = goal.targetDate - now
  val isExpired = diffMillis < 0 && !isAchieved
  val remainingDays = (diffMillis / (1000 * 60 * 60 * 24)).coerceAtLeast(0)
  val remainingHours = ((diffMillis / (1000 * 60 * 60)) % 24).coerceAtLeast(0)
  val isUrgentDeadline = remainingDays <= 7 && !isAchieved && !isExpired

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .animateContentSize()
      .clickable { isExpanded = !isExpanded }
      .testTag("goal_card_${goal.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surfaceVariant
        ) {
          Text(
            text = goal.category,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (isAchieved) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = EmeraldBg
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = EmeraldSuccess,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "مكتمل بنجاح 🎉",
                  color = EmeraldSuccess,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          } else {
            Text(
              text = "📅 المستهدف: ${formatShortDate(goal.targetDate)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Text(
            text = if (isExpanded) "▲ طي" else "▼ تفاصيل",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF64748B),
            fontSize = 11.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = goal.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )

      if (goal.description.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = goal.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = if (isExpanded) 10 else 2,
          overflow = TextOverflow.Ellipsis
        )
      }

      // Live Countdown Widget (Item 16)
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isAchieved) EmeraldBg else if (isExpired) CrimsonBg else if (isUrgentDeadline) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (isAchieved) Icons.Default.CheckCircle else Icons.Default.HourglassBottom,
              contentDescription = null,
              tint = if (isAchieved) EmeraldSuccess else if (isExpired) CrimsonDanger else if (isUrgentDeadline) Color(0xFFB45309) else NavyPrimary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isAchieved) {
                "تم إنجاز الهدف كاملاً!"
              } else if (isExpired) {
                "انتهى الموعد المحدد للهدف"
              } else {
                "العداد التنازلي: $remainingDays يوم و $remainingHours ساعة"
              },
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (isAchieved) EmeraldSuccess else if (isExpired) CrimsonDanger else if (isUrgentDeadline) Color(0xFFB45309) else NavyPrimary
            )
          }

          if (!isAchieved && !isExpired && isUrgentDeadline) {
            Surface(
              shape = RoundedCornerShape(4.dp),
              color = Color(0xFFFEE2E2)
            ) {
              Text(
                text = "موعد وشيك ⚠️",
                color = CrimsonDanger,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Progress bar
      LinearProgressIndicator(
        progress = { progressFraction },
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = if (isAchieved) EmeraldSuccess else GoldAccent,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "${formatNumber(goal.currentValue)} / ${formatNumber(goal.targetValue)} ${goal.unit} (${goal.progressPercent}%)",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = if (isAchieved) EmeraldSuccess else GoldAccent
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          // Interactive Quick Stepper Buttons (+ / -)
          if (!isAchieved) {
            val stepVal = (goal.targetValue * 0.1).coerceAtLeast(1.0)
            IconButton(
              onClick = { onQuickStep(-stepVal) },
              enabled = goal.currentValue > 0,
              modifier = Modifier.size(28.dp)
            ) {
              Icon(Icons.Default.Remove, contentDescription = "إنقاص", modifier = Modifier.size(16.dp))
            }

            IconButton(
              onClick = { onQuickStep(stepVal) },
              modifier = Modifier.size(28.dp)
            ) {
              Icon(Icons.Default.Add, contentDescription = "زيادة", tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
            }
          }

          Button(
            onClick = onUpdateClick,
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.height(32.dp)
          ) {
            Text("تعديل", style = MaterialTheme.typography.labelSmall)
          }

          IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.size(32.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Delete,
              contentDescription = "حذف",
              tint = CrimsonDanger,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }

      // In-Place Expanded Breakdown
      if (isExpanded) {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC)
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "🎯 تفاصيل إضافية عن الهدف:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
            val remainingValue = (goal.targetValue - goal.currentValue).coerceAtLeast(0.0)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "المتبقي لتحقيق الهدف:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = "${formatNumber(remainingValue)} ${goal.unit}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = GoldAccent)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "تاريخ البداية / التسجيل:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = formatShortDate(goal.createdAt), style = MaterialTheme.typography.bodySmall, color = NavyDark)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "الموعد النهائي للهدف:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = formatShortDate(goal.targetDate), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (isExpired) CrimsonDanger else NavyDark)
            }
          }
        }
      }
    }
  }
}

/**
 * Full-Screen Add Goal Page
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, String, String, Long, Double, Double, String) -> Unit
) {
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("مالي") }
  var targetValueStr by remember { mutableStateOf("100") }
  var currentValueStr by remember { mutableStateOf("0") }
  var unit by remember { mutableStateOf("د.ج") }
  var monthsAhead by remember { mutableStateOf(3) }

  val categories = listOf("مالي", "مهني", "شخصي", "تطوير ذات", "مشروع", "صحي")
  val units = listOf("د.ج", "كتاب", "مشروع", "ساعة", "دورة", "عميل", "%")

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        TopAppBar(
          title = {
            Text("إضافة هدف استراتيجي جديد", fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
                  val targetVal = targetValueStr.toDoubleOrNull() ?: 100.0
                  val currentVal = currentValueStr.toDoubleOrNull() ?: 0.0
                  val targetDate = System.currentTimeMillis() + (monthsAhead * 30L * 86400000L)
                  onConfirm(title, description, category, targetDate, targetVal, currentVal, unit)
                }
              },
              enabled = title.isNotBlank(),
              colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.padding(end = 8.dp).testTag("submit_add_goal_btn")
            ) {
              Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("حفظ الهدف")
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
        // Section 1: Basic Info
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "1. تفاصيل الهدف وعنوانه *",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان الهدف *") },
                placeholder = { Text("مثال: ادخار 500,000 د.ج، قراءة 12 كتاب...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_goal_title_input")
              )

              OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("خطة وتفاصيل الهدف وخطوات التنفيذ") },
                placeholder = { Text("اشرح لماذا هذا الهدف مهم وكيف ستصل إليه...") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }

        // Section 2: Category
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "2. تصنيف الهدف",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                  FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) }
                  )
                }
              }
            }
          }
        }

        // Section 3: Target Values and Units
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "3. القيمة المستهدفة والوحدة",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = targetValueStr,
                  onValueChange = { targetValueStr = it },
                  label = { Text("القيمة المستهدفة *") },
                  singleLine = true,
                  modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                  value = currentValueStr,
                  onValueChange = { currentValueStr = it },
                  label = { Text("المنجز حالياً") },
                  singleLine = true,
                  modifier = Modifier.weight(1f)
                )
              }

              Text(text = "وحدة القياس:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(units) { u ->
                  FilterChip(
                    selected = unit == u,
                    onClick = { unit = u },
                    label = { Text(u) }
                  )
                }
              }
            }
          }
        }

        // Section 4: Timeline
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "4. الفترة الزمنية وموعد الإنجاز",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              OutlinedTextField(
                value = "بعد $monthsAhead أشهر (${formatShortDate(System.currentTimeMillis() + monthsAhead * 30L * 86400000L)})",
                onValueChange = {},
                readOnly = true,
                label = { Text("الموعد النهائي لتحقيق الهدف") },
                modifier = Modifier.fillMaxWidth()
              )

              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(1 to "شهر", 3 to "3 أشهر", 6 to "6 أشهر", 12 to "سنة واحدة", 24 to "سنتان")) { (m, label) ->
                  FilterChip(
                    selected = monthsAhead == m,
                    onClick = { monthsAhead = m },
                    label = { Text(label, fontSize = 12.sp) }
                  )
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

@Composable
fun UpdateGoalProgressDialog(
  goal: GoalEntity,
  onDismiss: () -> Unit,
  onConfirm: (Double) -> Unit
) {
  var currentValueStr by remember { mutableStateOf(goal.currentValue.toString()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("تحديث نسبة إنجاز الهدف") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = goal.title, fontWeight = FontWeight.Bold)
        Text(text = "القيمة المستهدفة: ${formatNumber(goal.targetValue)} ${goal.unit}")

        OutlinedTextField(
          value = currentValueStr,
          onValueChange = { currentValueStr = it },
          label = { Text("القيمة الحالية الجديدة (${goal.unit})") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val newVal = currentValueStr.toDoubleOrNull() ?: goal.currentValue
          onConfirm(newVal)
        },
        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
      ) {
        Text("تحديث")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    }
  )
}
