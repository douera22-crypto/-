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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ProjectEntity
import com.example.data.model.ProjectStatus
import com.example.data.model.TaskEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.components.AppHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProjectStatusBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatShortDate
import com.example.ui.theme.CrimsonBg
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary

@Composable
fun ProjectsScreen(
  projects: List<ProjectEntity>,
  tasks: List<TaskEntity>,
  transactions: List<TransactionEntity>,
  onAddProject: (String, String, ProjectStatus, Int, Double, Long, Long, String) -> Unit,
  onUpdateProject: (ProjectEntity) -> Unit,
  onDeleteProject: (ProjectEntity) -> Unit,
  onAddProjectExpense: (Int, String, Double) -> Unit = { _, _, _ -> },
  onOpenAiAdvisor: () -> Unit
) {
  var selectedStatusFilter by remember { mutableStateOf<ProjectStatus?>(null) }
  var showAddDialog by remember { mutableStateOf(false) }
  var projectToEdit by remember { mutableStateOf<ProjectEntity?>(null) }
  var projectToDelete by remember { mutableStateOf<ProjectEntity?>(null) }
  var projectForExpense by remember { mutableStateOf<ProjectEntity?>(null) }

  val filteredProjects = remember(projects, selectedStatusFilter) {
    if (selectedStatusFilter == null) projects
    else projects.filter { it.status == selectedStatusFilter }
  }

  Box(modifier = Modifier.fillMaxSize().testTag("projects_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 120.dp)
    ) {
      item {
        AppHeader(
          title = "مشروعي ومقارنة التكاليف",
          subtitle = "متابعة خطط المشاريع، مقارنة التكلفة الفعلية بالميزانية المرصودة",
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
          item {
            FilterChip(
              selected = selectedStatusFilter == null,
              onClick = { selectedStatusFilter = null },
              label = { Text("الكل (${projects.size})") }
            )
          }
          items(ProjectStatus.values()) { status ->
            val count = projects.count { it.status == status }
            FilterChip(
              selected = selectedStatusFilter == status,
              onClick = { selectedStatusFilter = status },
              label = { Text("${status.labelAr} ($count)") }
            )
          }
        }
      }

      if (filteredProjects.isEmpty()) {
        item {
          EmptyStateCard(
            title = "لا توجد مشاريع مسجلة",
            description = "أضف مشروعك الجديد لربط المهام والمصروفات ومتابعة التكاليف الفعلية مقابل الميزانية.",
            actionLabel = "إنشاء مشروع جديد",
            onActionClick = { showAddDialog = true }
          )
        }
      } else {
        items(filteredProjects, key = { it.id }) { project ->
          val linkedTasks = tasks.filter { it.projectId == project.id }
          val linkedExpenses = transactions.filter { it.projectId == project.id && it.type == TransactionType.EXPENSE }.sumOf { it.amount }

          ProjectCard(
            project = project,
            linkedTasksCount = linkedTasks.size,
            completedTasksCount = linkedTasks.count { it.isCompleted },
            spentBudget = linkedExpenses,
            onAddExpenseClick = { projectForExpense = project },
            onEditClick = { projectToEdit = project },
            onDeleteClick = { projectToDelete = project }
          )
        }
      }
    }

    // FAB Add Project
    FloatingActionButton(
      onClick = { showAddDialog = true },
      containerColor = Color(0xFF0284C7),
      contentColor = Color.White,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 20.dp, bottom = 90.dp)
        .testTag("add_project_fab")
    ) {
      Icon(Icons.Default.Add, contentDescription = "إضافة مشروع")
    }
  }

  if (showAddDialog) {
    AddProjectDialog(
      onDismiss = { showAddDialog = false },
      onConfirm = { title, desc, status, progress, budget, start, end, client ->
        onAddProject(title, desc, status, progress, budget, start, end, client)
        showAddDialog = false
      }
    )
  }

  if (projectToEdit != null) {
    EditProjectDialog(
      project = projectToEdit!!,
      onDismiss = { projectToEdit = null },
      onConfirm = { updated ->
        onUpdateProject(updated)
        projectToEdit = null
      }
    )
  }

  // Quick Add Expense Dialog for Project
  if (projectForExpense != null) {
    AddProjectExpenseDialog(
      project = projectForExpense!!,
      onDismiss = { projectForExpense = null },
      onConfirm = { title, amount ->
        onAddProjectExpense(projectForExpense!!.id, title, amount)
        projectForExpense = null
      }
    )
  }

  if (projectToDelete != null) {
    AlertDialog(
      onDismissRequest = { projectToDelete = null },
      title = { Text("حذف المشروع") },
      text = { Text("هل تريد حذف مشروع '${projectToDelete?.title}'؟") },
      confirmButton = {
        Button(
          onClick = {
            projectToDelete?.let { onDeleteProject(it) }
            projectToDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonDanger)
        ) {
          Text("حذف")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { projectToDelete = null }) {
          Text("إلغاء")
        }
      }
    )
  }
}

@Composable
fun ProjectCard(
  project: ProjectEntity,
  linkedTasksCount: Int,
  completedTasksCount: Int,
  spentBudget: Double,
  onAddExpenseClick: () -> Unit,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit
) {
  var isExpanded by remember { mutableStateOf(false) }
  val progressFraction = (project.progressPercent / 100f).coerceIn(0f, 1f)
  val allocatedBudget = project.allocatedBudget
  val remainingBudget = allocatedBudget - spentBudget
  val budgetBurnRate = if (allocatedBudget > 0) (spentBudget / allocatedBudget).toFloat() else 0f
  val isOverBudget = spentBudget > allocatedBudget && allocatedBudget > 0

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .animateContentSize()
      .clickable { isExpanded = !isExpanded }
      .testTag("project_card_${project.id}"),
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
        ProjectStatusBadge(status = project.status)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "📅 حتى: ${formatShortDate(project.targetEndDate)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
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
        text = project.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )

      if (project.description.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = project.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = if (isExpanded) 10 else 2,
          overflow = TextOverflow.Ellipsis
        )
      }

      if (project.clientOrOwner.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "👤 المالك/الجهة: ${project.clientOrOwner}",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF2563EB)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Execution Progress
      Text(
        text = "نسبة التنفيذ الإجمالي (${project.progressPercent}%) • المهام: $completedTasksCount/$linkedTasksCount",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(4.dp))
      LinearProgressIndicator(
        progress = { progressFraction },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = if (project.status == ProjectStatus.COMPLETED) EmeraldSuccess else Color(0xFF0284C7),
        trackColor = MaterialTheme.colorScheme.surfaceVariant
      )

      // Project Cost vs Budget Comparison Widget (Item 15)
      Spacer(modifier = Modifier.height(12.dp))
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Paid,
                contentDescription = null,
                tint = if (isOverBudget) CrimsonDanger else Color(0xFF0284C7),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "مقارنة التكلفة الفعلية والميزانية",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
              )
            }

            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (isOverBudget) Color(0xFFFEE2E2) else if (budgetBurnRate > 0.8f) Color(0xFFFEF3C7) else EmeraldBg
            ) {
              Text(
                text = if (isOverBudget) "⚠️ تجاوز الميزانية!" else "${(budgetBurnRate * 100).toInt()}% مستهلك",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isOverBudget) CrimsonDanger else if (budgetBurnRate > 0.8f) Color(0xFFB45309) else EmeraldSuccess,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Budget breakdown row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text(text = "الميزانية المرصودة", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              Text(text = formatCurrency(allocatedBudget), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(text = "المصروف الفعلي", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              Text(text = formatCurrency(spentBudget), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (isOverBudget) CrimsonDanger else Color(0xFF0284C7))
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(text = if (isOverBudget) "مقدار العجز" else "المتبقي", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              Text(text = formatCurrency(Math.abs(remainingBudget)), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (isOverBudget) CrimsonDanger else EmeraldSuccess)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          LinearProgressIndicator(
            progress = { budgetBurnRate.coerceIn(0f, 1f) },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = if (isOverBudget) CrimsonDanger else if (budgetBurnRate > 0.8f) Color(0xFFF59E0B) else EmeraldSuccess,
            trackColor = Color(0xFFE2E8F0)
          )
        }
      }

      // In-Place Expanded Information
      if (isExpanded) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC)
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "📌 تفاصيل إضافية عن المشروع:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "تاريخ البدء:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = formatShortDate(project.startDate), style = MaterialTheme.typography.bodySmall, color = NavyDark)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "تاريخ الانتهاء المخطط:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = formatShortDate(project.targetEndDate), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = NavyDark)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Quick add expense button
        Button(
          onClick = onAddExpenseClick,
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFEFF6FF),
            contentColor = Color(0xFF2563EB)
          ),
          shape = RoundedCornerShape(8.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          modifier = Modifier.height(32.dp)
        ) {
          Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "تسجيل مصروف", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onEditClick,
            modifier = Modifier.size(32.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Edit,
              contentDescription = "تعديل",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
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
    }
  }
}

@Composable
fun AddProjectExpenseDialog(
  project: ProjectEntity,
  onDismiss: () -> Unit,
  onConfirm: (String, Double) -> Unit
) {
  var title by remember { mutableStateOf("") }
  var amountStr by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("تسجيل مصروف لمشروع: ${project.title}", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("بيان المصروف (مشتريات، أتعاب...) *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = amountStr,
          onValueChange = { amountStr = it },
          label = { Text("المبلغ (د.ج) *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val amount = amountStr.toDoubleOrNull() ?: 0.0
          if (title.isNotBlank() && amount > 0) {
            onConfirm(title.trim(), amount)
          }
        },
        enabled = title.isNotBlank() && (amountStr.toDoubleOrNull() ?: 0.0) > 0,
        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
      ) {
        Text("حفظ المصروف")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    }
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProjectDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, String, ProjectStatus, Int, Double, Long, Long, String) -> Unit
) {
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var status by remember { mutableStateOf(ProjectStatus.IN_PROGRESS) }
  var budgetStr by remember { mutableStateOf("100000") }
  var client by remember { mutableStateOf("") }
  var progressStr by remember { mutableStateOf("0") }
  var durationMonths by remember { mutableStateOf(2) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        TopAppBar(
          title = {
            Text("إنشاء خطة مشروع جديد", fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
                  val budget = budgetStr.toDoubleOrNull() ?: 0.0
                  val progress = progressStr.toIntOrNull() ?: 0
                  val now = System.currentTimeMillis()
                  val end = now + (durationMonths * 30L * 86400000L)
                  onConfirm(title, description, status, progress, budget, now, end, client)
                }
              },
              enabled = title.isNotBlank(),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.padding(end = 8.dp).testTag("submit_add_project_btn")
            ) {
              Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("حفظ المشروع")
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
                text = "1. معلومات وهوية المشروع *",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("اسم المشروع *") },
                placeholder = { Text("مثال: تطوير تطبيق، تشطيب مقر...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_project_title_input")
              )

              OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("نطاق ووصف أهداف المشروع") },
                placeholder = { Text("تفاصيل ما سيتم تنفيذه ومخرجات المشروع...") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = client,
                onValueChange = { client = it },
                label = { Text("المالك / الجهة المستفيدة / العميل") },
                placeholder = { Text("مثال: شركة النور، ذاتي، عميل أ...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }

        // Section 2: Budget and Progress
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "2. الميزانية التقديرية ونسبة البدء",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = budgetStr,
                  onValueChange = { budgetStr = it },
                  label = { Text("الميزانية المرصودة (د.ج)") },
                  singleLine = true,
                  modifier = Modifier.weight(1.2f)
                )

                OutlinedTextField(
                  value = progressStr,
                  onValueChange = { progressStr = it },
                  label = { Text("نسبة الإنجاز %") },
                  singleLine = true,
                  modifier = Modifier.weight(0.8f)
                )
              }
            }
          }
        }

        // Section 3: Status and Timeline
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "3. حالة المشروع والجدول الزمني",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              Text(text = "الحالة الأولية للمشروع:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ProjectStatus.entries) { s ->
                  FilterChip(
                    selected = status == s,
                    onClick = { status = s },
                    label = { Text(s.labelAr) }
                  )
                }
              }

              Text(text = "المدة التقديرية لإكمال المشروع:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(1 to "شهر واحد", 2 to "شهران", 3 to "3 أشهر", 6 to "6 أشهر", 12 to "سنة واحدة")) { (m, label) ->
                  FilterChip(
                    selected = durationMonths == m,
                    onClick = { durationMonths = m },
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
fun EditProjectDialog(
  project: ProjectEntity,
  onDismiss: () -> Unit,
  onConfirm: (ProjectEntity) -> Unit
) {
  var title by remember { mutableStateOf(project.title) }
  var description by remember { mutableStateOf(project.description) }
  var status by remember { mutableStateOf(project.status) }
  var budgetStr by remember { mutableStateOf(project.allocatedBudget.toLong().toString()) }
  var client by remember { mutableStateOf(project.clientOrOwner) }
  var progressStr by remember { mutableStateOf(project.progressPercent.toString()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("تعديل المشروع", fontWeight = FontWeight.Bold) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("اسم المشروع") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("الوصف") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = client,
          onValueChange = { client = it },
          label = { Text("المالك / الجهة المستفيدة") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = budgetStr,
            onValueChange = { budgetStr = it },
            label = { Text("الميزانية (د.ج)") },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )

          OutlinedTextField(
            value = progressStr,
            onValueChange = { progressStr = it },
            label = { Text("الإنجاز %") },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )
        }

        Text(text = "حالة المشروع:", style = MaterialTheme.typography.labelMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(ProjectStatus.values()) { st ->
            FilterChip(
              selected = status == st,
              onClick = { status = st },
              label = { Text(st.labelAr) }
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            val budget = budgetStr.toDoubleOrNull() ?: project.allocatedBudget
            val progress = progressStr.toIntOrNull() ?: project.progressPercent
            onConfirm(
              project.copy(
                title = title.trim(),
                description = description.trim(),
                status = status,
                allocatedBudget = budget,
                progressPercent = progress.coerceIn(0, 100),
                clientOrOwner = client.trim()
              )
            )
          }
        },
        enabled = title.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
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
