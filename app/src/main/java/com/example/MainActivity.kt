package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DebtType
import com.example.data.model.ProjectStatus
import com.example.data.model.TaskPriority
import com.example.data.model.TransactionType
import com.example.ui.screens.AddDebtDialog
import com.example.ui.screens.AddGoalDialog
import com.example.ui.screens.AddProjectDialog
import com.example.ui.screens.AddTaskDialog
import com.example.ui.screens.AddTransactionDialog
import com.example.ui.screens.AiAdvisorDialog
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DebtsScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.AlMudeerTheme
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.viewmodel.AlMudeerViewModel

data class NavTabItem(
  val title: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
)

class MainActivity : ComponentActivity() {

  private val viewModel: AlMudeerViewModel by viewModels()

  @OptIn(ExperimentalMaterial3Api::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AlMudeerTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          AlMudeerMainApp(viewModel = viewModel)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlMudeerMainApp(viewModel: AlMudeerViewModel) {
  var selectedTabIndex by remember { mutableIntStateOf(0) }
  var showAiModal by remember { mutableStateOf(false) }

  // Dialog triggers for Dashboard quick actions
  var showQuickAddTask by remember { mutableStateOf(false) }
  var showQuickAddTx by remember { mutableStateOf(false) }
  var showQuickAddGoal by remember { mutableStateOf(false) }
  var showQuickAddDebt by remember { mutableStateOf(false) }
  var showQuickAddProject by remember { mutableStateOf(false) }

  // States
  val dashboardSummary by viewModel.dashboardSummary.collectAsState()
  val urgentTasks by viewModel.urgentTasks.collectAsState()
  val allTasks by viewModel.tasks.collectAsState()
  val allGoals by viewModel.goals.collectAsState()
  val allTransactions by viewModel.transactions.collectAsState()
  val allBudgetLimits by viewModel.budgetLimits.collectAsState()
  val allDebts by viewModel.debts.collectAsState()
  val allProjects by viewModel.projects.collectAsState()
  val aiResponse by viewModel.aiResponse.collectAsState()
  val isAiLoading by viewModel.isAiLoading.collectAsState()

  val navTabs = listOf(
    NavTabItem("الرئيسية", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_tab_dashboard"),
    NavTabItem("المهام", Icons.Filled.Assignment, Icons.Outlined.Assignment, "nav_tab_tasks"),
    NavTabItem("الأهداف", Icons.Filled.Flag, Icons.Outlined.Flag, "nav_tab_goals"),
    NavTabItem("الميزانية", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_tab_budget"),
    NavTabItem("الديون", Icons.Filled.Handshake, Icons.Outlined.Handshake, "nav_tab_debts"),
    NavTabItem("مشروعي", Icons.Filled.TrendingUp, Icons.Outlined.TrendingUp, "nav_tab_projects")
  )

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_almudeer_logo),
              contentDescription = "شعار تطبيق المدير",
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "الـمُـدِيـر",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
          }
        },
        actions = {
          IconButton(
            onClick = { showAiModal = true },
            modifier = Modifier.testTag("topbar_ai_advisor_btn")
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "المستشار التنفيذي الذكي",
              tint = GoldAccent
            )
          }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
          containerColor = NavyDark,
          titleContentColor = Color.White,
          actionIconContentColor = GoldAccent
        )
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
      ) {
        navTabs.forEachIndexed { index, tab ->
          val selected = selectedTabIndex == index
          NavigationBarItem(
            selected = selected,
            onClick = { selectedTabIndex = index },
            icon = {
              Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.title,
                modifier = Modifier.size(22.dp)
              )
            },
            label = {
              Text(
                text = tab.title,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = Color.White,
              selectedTextColor = NavyPrimary,
              indicatorColor = NavyPrimary,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.testTag(tab.testTag)
          )
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      AnimatedContent(
        targetState = selectedTabIndex,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "TabContentTransition"
      ) { tabIndex ->
        when (tabIndex) {
          0 -> DashboardScreen(
            summary = dashboardSummary,
            urgentTasks = urgentTasks,
            onToggleTask = { viewModel.toggleTaskCompletion(it) },
            onNavigateToTab = { selectedTabIndex = it },
            onOpenAiAdvisor = { showAiModal = true },
            onQuickAddTask = { showQuickAddTask = true },
            onQuickAddTransaction = { showQuickAddTx = true },
            onQuickAddGoal = { showQuickAddGoal = true },
            onQuickAddDebt = { showQuickAddDebt = true },
            onQuickAddProject = { showQuickAddProject = true }
          )

          1 -> TasksScreen(
            tasks = allTasks,
            projects = allProjects,
            onToggleTask = { viewModel.toggleTaskCompletion(it) },
            onAddTask = { title, desc, priority, cat, due, dueTime, hasReminder, reminderMinutes, requireConfirmation, projId, dur, eff, loc, assign, rec, tags, subs ->
              viewModel.addTask(
                title = title,
                description = desc,
                priority = priority,
                category = cat,
                dueDate = due,
                dueTime = dueTime,
                hasReminder = hasReminder,
                reminderMinutesBefore = reminderMinutes,
                requireConfirmation = requireConfirmation,
                projectId = projId,
                estimatedDuration = dur,
                effortLevel = eff,
                locationContext = loc,
                assignedTo = assign,
                recurrence = rec,
                tags = tags,
                initialSubtasks = subs
              )
            },
            onDeleteTask = { viewModel.deleteTask(it) },
            onUpdateTask = { viewModel.updateTask(it) },
            onUpdateTaskSubtasks = { task, subs -> viewModel.updateTaskSubtasks(task, subs) },
            onAddFocusMinutes = { task, mins -> viewModel.addFocusMinutes(task, mins) },
            onConfirmTaskCompletion = { viewModel.confirmTaskCompletion(it) },
            onOpenAiAdvisor = { showAiModal = true }
          )

          2 -> GoalsScreen(
            goals = allGoals,
            onAddGoal = { title, desc, cat, targetDate, targetVal, currentVal, unit ->
              viewModel.addGoal(title, desc, cat, targetDate, targetVal, currentVal, unit)
            },
            onUpdateGoalProgress = { goal, newVal ->
              viewModel.updateGoalProgress(goal, newVal)
            },
            onDeleteGoal = { viewModel.deleteGoal(it) },
            onAcceptGoalSuggestion = { viewModel.acceptGoalSuggestion(it) },
            onOpenAiAdvisor = { showAiModal = true }
          )

          3 -> BudgetScreen(
            transactions = allTransactions,
            budgetLimits = allBudgetLimits,
            projects = allProjects,
            onAddTransaction = { title, amount, type, category, date, note, projId, timeStr, paymentMethod ->
              viewModel.addTransaction(title, amount, type, category, date, note, projId, timeStr, paymentMethod)
            },
            onSetBudgetLimit = { cat, limit ->
              viewModel.setCategoryLimit(cat, limit)
            },
            onDeleteTransaction = { viewModel.deleteTransaction(it) },
            onAcceptBudgetTip = { viewModel.acceptBudgetTip(it) },
            onOpenAiAdvisor = { showAiModal = true }
          )

          4 -> DebtsScreen(
            debts = allDebts,
            onAddDebt = { name, amount, paid, type, due, phone, notes ->
              viewModel.addDebt(name, amount, paid, type, due, phone, notes)
            },
            onRecordPayment = { debt, payment, note ->
              viewModel.recordDebtPayment(debt, payment, note)
            },
            onToggleSettled = { viewModel.toggleDebtSettled(it) },
            onDeleteDebt = { viewModel.deleteDebt(it) },
            onOpenAiAdvisor = { showAiModal = true }
          )

          5 -> ProjectsScreen(
            projects = allProjects,
            tasks = allTasks,
            transactions = allTransactions,
            onAddProject = { title, desc, status, progress, budget, start, end, client ->
              viewModel.addProject(title, desc, status, progress, budget, start, end, client)
            },
            onUpdateProject = { viewModel.updateProject(it) },
            onDeleteProject = { viewModel.deleteProject(it) },
            onAddProjectExpense = { projId, title, amount ->
              viewModel.addTransaction(title, amount, TransactionType.EXPENSE, "مشاريع", System.currentTimeMillis(), "مصروف مرتبط بالمشروع", projId)
            },
            onOpenAiAdvisor = { showAiModal = true }
          )
        }
      }
    }
  }

  // AI Advisor Dialog
  if (showAiModal) {
    AiAdvisorDialog(
      onDismiss = { showAiModal = false },
      isLoading = isAiLoading,
      aiResponse = aiResponse,
      onAsk = { prompt -> viewModel.askAiAdvisor(prompt) },
      onClear = { viewModel.clearAiResponse() }
    )
  }

  // Quick Action Dialogs from Dashboard
  if (showQuickAddTask) {
    AddTaskDialog(
      projects = allProjects,
      onDismiss = { showQuickAddTask = false },
      onConfirm = { title, desc, priority, category, dueDate, dueTime, hasReminder, reminderMinutes, requireConfirmation, projectId, dur, eff, loc, assign, rec, tags, subs ->
        viewModel.addTask(
          title = title,
          description = desc,
          priority = priority,
          category = category,
          dueDate = dueDate,
          dueTime = dueTime,
          hasReminder = hasReminder,
          reminderMinutesBefore = reminderMinutes,
          requireConfirmation = requireConfirmation,
          projectId = projectId,
          estimatedDuration = dur,
          effortLevel = eff,
          locationContext = loc,
          assignedTo = assign,
          recurrence = rec,
          tags = tags,
          initialSubtasks = subs
        )
        showQuickAddTask = false
      }
    )
  }

  if (showQuickAddTx) {
    AddTransactionDialog(
      projects = allProjects,
      onDismiss = { showQuickAddTx = false },
      onConfirm = { title, amount, type, category, date, note, projectId, timeStr, paymentMethod ->
        viewModel.addTransaction(title, amount, type, category, date, note, projectId, timeStr, paymentMethod)
        showQuickAddTx = false
      }
    )
  }

  if (showQuickAddGoal) {
    AddGoalDialog(
      onDismiss = { showQuickAddGoal = false },
      onConfirm = { title, desc, cat, targetDate, targetVal, currentVal, unit ->
        viewModel.addGoal(title, desc, cat, targetDate, targetVal, currentVal, unit)
        showQuickAddGoal = false
      }
    )
  }

  if (showQuickAddDebt) {
    AddDebtDialog(
      onDismiss = { showQuickAddDebt = false },
      onConfirm = { name, amount, paid, type, due, phone, notes ->
        viewModel.addDebt(name, amount, paid, type, due, phone, notes)
        showQuickAddDebt = false
      }
    )
  }

  if (showQuickAddProject) {
    AddProjectDialog(
      onDismiss = { showQuickAddProject = false },
      onConfirm = { title, desc, status, progress, budget, start, end, client ->
        viewModel.addProject(title, desc, status, progress, budget, start, end, client)
        showQuickAddProject = false
      }
    )
  }
}
