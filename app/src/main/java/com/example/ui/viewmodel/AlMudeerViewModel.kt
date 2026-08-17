package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiManagerService
import com.example.data.database.AlMudeerDatabase
import com.example.data.model.BudgetLimitEntity
import com.example.data.model.DebtEntity
import com.example.data.model.DebtType
import com.example.data.model.GoalEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.ProjectStatus
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.repository.AlMudeerRepository
import com.example.data.model.DebtPaymentItem
import com.example.data.model.SubtaskItem
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardSummary(
  val totalActiveTasks: Int = 0,
  val completedTasksCount: Int = 0,
  val totalTasksCount: Int = 0,
  val productivityScore: Int = 0,
  val totalIncome: Double = 0.0,
  val totalExpense: Double = 0.0,
  val netBalance: Double = 0.0,
  val totalOwedToMe: Double = 0.0,
  val totalOwedByMe: Double = 0.0,
  val netDebtBalance: Double = 0.0,
  val activeProjectsCount: Int = 0,
  val totalGoalsCount: Int = 0,
  val achievedGoalsCount: Int = 0
)

class AlMudeerViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: AlMudeerRepository
  private val aiService = GeminiManagerService()

  init {
    val db = AlMudeerDatabase.getDatabase(application)
    repository = AlMudeerRepository(db)
  }

  val tasks: StateFlow<List<TaskEntity>> = repository.allTasks
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val urgentTasks: StateFlow<List<TaskEntity>> = repository.urgentTasks
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val goals: StateFlow<List<GoalEntity>> = repository.allGoals
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val budgetLimits: StateFlow<List<BudgetLimitEntity>> = repository.allBudgetLimits
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val debts: StateFlow<List<DebtEntity>> = repository.allDebts
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val projects: StateFlow<List<ProjectEntity>> = repository.allProjects
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Executive Dashboard Aggregation
  val dashboardSummary: StateFlow<DashboardSummary> = combine(
    tasks,
    goals,
    transactions,
    debts,
    projects
  ) { taskList, goalList, txList, debtList, projectList ->
    val activeTasks = taskList.count { !it.isCompleted }
    val completedTasks = taskList.count { it.isCompleted }
    val totalTasks = taskList.size

    val taskRate = if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0
    val goalRate = if (goalList.isNotEmpty()) {
      goalList.sumOf { it.progressPercent } / goalList.size
    } else 0
    val overallProductivity = if (totalTasks > 0 || goalList.isNotEmpty()) {
      (taskRate * 0.6 + goalRate * 0.4).toInt().coerceIn(0, 100)
    } else 0

    val incomeSum = txList.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val expenseSum = txList.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val balance = incomeSum - expenseSum

    val owedToMe = debtList.filter { it.type == DebtType.OWED_TO_ME && !it.isSettled }
      .sumOf { it.remainingAmount }
    val owedByMe = debtList.filter { it.type == DebtType.OWED_BY_ME && !it.isSettled }
      .sumOf { it.remainingAmount }
    val netDebt = owedToMe - owedByMe

    val activeProjects = projectList.count { it.status == ProjectStatus.IN_PROGRESS || it.status == ProjectStatus.PLANNING }
    val achievedGoals = goalList.count { it.isAchieved || it.progressPercent >= 100 }

    DashboardSummary(
      totalActiveTasks = activeTasks,
      completedTasksCount = completedTasks,
      totalTasksCount = totalTasks,
      productivityScore = overallProductivity,
      totalIncome = incomeSum,
      totalExpense = expenseSum,
      netBalance = balance,
      totalOwedToMe = owedToMe,
      totalOwedByMe = owedByMe,
      netDebtBalance = netDebt,
      activeProjectsCount = activeProjects,
      totalGoalsCount = goalList.size,
      achievedGoalsCount = achievedGoals
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

  // AI Advisor State
  private val _aiResponse = MutableStateFlow("")
  val aiResponse: StateFlow<String> = _aiResponse.asStateFlow()

  private val _isAiLoading = MutableStateFlow(false)
  val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

  fun askAiAdvisor(prompt: String) {
    viewModelScope.launch {
      _isAiLoading.value = true
      _aiResponse.value = ""
      val summary = dashboardSummary.value
      val contextData = """
        - العملة المعتمدة: الدينار الجزائري (د.ج)
        - الأرقام والتواريخ: 123456
        - المهام النشطة: ${summary.totalActiveTasks} مهمة
        - نسبة الإنتاجية: ${summary.productivityScore}%
        - إجمالي الدخل: ${summary.totalIncome} د.ج
        - إجمالي المصاريف: ${summary.totalExpense} د.ج
        - الرصيد الصافي: ${summary.netBalance} د.ج
        - مستحقات لي: ${summary.totalOwedToMe} د.ج
        - ديون عليّ: ${summary.totalOwedByMe} د.ج
        - المشاريع النشطة: ${summary.activeProjectsCount}
        - الأهداف المحققة: ${summary.achievedGoalsCount} من أصل ${summary.totalGoalsCount}
      """.trimIndent()

      val response = aiService.askExecutiveAdvisor(prompt, contextData)
      _aiResponse.value = response
      _isAiLoading.value = false
    }
  }

  fun clearAiResponse() {
    _aiResponse.value = ""
  }

  // Task Actions
  fun addTask(
    title: String,
    description: String = "",
    priority: TaskPriority = TaskPriority.MEDIUM,
    category: String = "عام",
    dueDate: Long = System.currentTimeMillis() + 86400000L,
    dueTime: String = "09:00",
    hasReminder: Boolean = false,
    reminderMinutesBefore: Int = 15,
    requireConfirmation: Boolean = false,
    projectId: Int? = null,
    estimatedDuration: String = "",
    effortLevel: String = "",
    locationContext: String = "",
    assignedTo: String = "",
    recurrence: String = "",
    tags: String = "",
    initialSubtasks: List<SubtaskItem> = emptyList()
  ) {
    viewModelScope.launch {
      val initialSubtasksJson = if (initialSubtasks.isNotEmpty()) {
        val array = JSONArray()
        initialSubtasks.forEach { array.put(it.toJson()) }
        array.toString()
      } else "[]"

      val newTask = TaskEntity(
        title = title.trim(),
        description = description.trim(),
        priority = priority,
        category = category.trim().ifEmpty { "عام" },
        dueDate = dueDate,
        dueTime = dueTime.ifEmpty { "09:00" },
        hasReminder = hasReminder,
        reminderMinutesBefore = reminderMinutesBefore,
        requireConfirmation = requireConfirmation,
        isConfirmed = false,
        projectId = projectId,
        estimatedDuration = estimatedDuration.trim(),
        effortLevel = effortLevel.trim(),
        locationContext = locationContext.trim(),
        assignedTo = assignedTo.trim(),
        recurrence = recurrence.trim(),
        tags = tags.trim(),
        subtasksJson = initialSubtasksJson
      )
      repository.insertTask(newTask)
    }
  }

  fun toggleTaskCompletion(task: TaskEntity) {
    viewModelScope.launch {
      val nextCompleted = !task.isCompleted
      repository.updateTask(
        task.copy(
          isCompleted = nextCompleted,
          isConfirmed = if (nextCompleted) true else task.isConfirmed
        )
      )
    }
  }

  fun confirmTaskCompletion(task: TaskEntity) {
    viewModelScope.launch {
      repository.updateTask(
        task.copy(
          isConfirmed = true,
          isCompleted = true
        )
      )
    }
  }

  fun deleteTask(task: TaskEntity) {
    viewModelScope.launch {
      repository.deleteTask(task)
    }
  }

  fun updateTask(task: TaskEntity) {
    viewModelScope.launch {
      repository.updateTask(task)
    }
  }

  fun addFocusMinutes(task: TaskEntity, additionalMinutes: Int) {
    addTaskFocusMinutes(task, additionalMinutes)
  }

  // Suggestions Handlers
  fun acceptTaskSuggestion(suggestion: com.example.data.model.TaskSuggestion) {
    viewModelScope.launch {
      val now = System.currentTimeMillis()
      val due = now + (suggestion.daysOffset * 86400000L)
      val newTask = TaskEntity(
        title = suggestion.title,
        description = suggestion.description,
        priority = suggestion.priority,
        category = suggestion.category,
        dueDate = due,
        dueTime = suggestion.suggestedTime,
        hasReminder = suggestion.hasReminder,
        reminderMinutesBefore = 15,
        requireConfirmation = suggestion.requireConfirmation,
        isConfirmed = false
      )
      repository.insertTask(newTask)
    }
  }

  fun acceptGoalSuggestion(suggestion: com.example.data.model.GoalSuggestion) {
    viewModelScope.launch {
      val now = System.currentTimeMillis()
      val targetDate = now + (suggestion.durationDays * 86400000L)
      val newGoal = GoalEntity(
        title = suggestion.title,
        description = suggestion.description,
        category = suggestion.category,
        targetDate = targetDate,
        progressPercent = 0,
        targetValue = suggestion.targetValue,
        currentValue = 0.0,
        unit = suggestion.unit,
        isAchieved = false
      )
      repository.insertGoal(newGoal)
    }
  }

  fun acceptBudgetTip(tip: com.example.data.model.BudgetTipSuggestion) {
    viewModelScope.launch {
      tip.suggestedLimit?.let { limit ->
        repository.setBudgetLimit(
          BudgetLimitEntity(category = tip.category, monthlyLimit = limit)
        )
      }
    }
  }

  // Goal Actions
  fun addGoal(
    title: String,
    description: String,
    category: String,
    targetDate: Long,
    targetValue: Double,
    currentValue: Double,
    unit: String
  ) {
    viewModelScope.launch {
      val progress = if (targetValue > 0) ((currentValue / targetValue) * 100).toInt().coerceIn(0, 100) else 0
      val newGoal = GoalEntity(
        title = title.trim(),
        description = description.trim(),
        category = category.trim().ifEmpty { "عام" },
        targetDate = targetDate,
        progressPercent = progress,
        targetValue = targetValue,
        currentValue = currentValue,
        unit = unit.trim().ifEmpty { "%" },
        isAchieved = progress >= 100
      )
      repository.insertGoal(newGoal)
    }
  }

  fun updateGoalProgress(goal: GoalEntity, newCurrentValue: Double) {
    viewModelScope.launch {
      val progress = if (goal.targetValue > 0) ((newCurrentValue / goal.targetValue) * 100).toInt().coerceIn(0, 100) else 0
      repository.updateGoal(
        goal.copy(
          currentValue = newCurrentValue,
          progressPercent = progress,
          isAchieved = progress >= 100
        )
      )
    }
  }

  fun deleteGoal(goal: GoalEntity) {
    viewModelScope.launch {
      repository.deleteGoal(goal)
    }
  }

  fun updateGoal(goal: GoalEntity) {
    viewModelScope.launch {
      repository.updateGoal(goal)
    }
  }

  // Transaction Actions
  fun addTransaction(
    title: String,
    amount: Double,
    type: TransactionType,
    category: String,
    date: Long,
    note: String,
    projectId: Int?,
    timeStr: String = "",
    paymentMethod: String = ""
  ) {
    viewModelScope.launch {
      val newTx = TransactionEntity(
        title = title.trim(),
        amount = amount,
        type = type,
        category = category.trim().ifEmpty { "عام" },
        date = date,
        timeStr = timeStr.trim(),
        paymentMethod = paymentMethod.trim(),
        note = note.trim(),
        projectId = projectId
      )
      repository.insertTransaction(newTx)
    }
  }

  fun deleteTransaction(transaction: TransactionEntity) {
    viewModelScope.launch {
      repository.deleteTransaction(transaction)
    }
  }

  // Budget Limit Actions
  fun setCategoryLimit(category: String, limit: Double) {
    viewModelScope.launch {
      repository.setBudgetLimit(BudgetLimitEntity(category = category, monthlyLimit = limit))
    }
  }

  // Debt Actions
  // Task Subtasks & Focus
  fun updateTaskSubtasks(task: TaskEntity, subtasks: List<SubtaskItem>) {
    viewModelScope.launch {
      repository.updateTask(task.withUpdatedSubtasks(subtasks))
    }
  }

  fun addTaskFocusMinutes(task: TaskEntity, additionalMinutes: Int) {
    viewModelScope.launch {
      val updated = task.copy(focusMinutes = task.focusMinutes + additionalMinutes)
      repository.updateTask(updated)
    }
  }

  fun addDebt(
    personName: String,
    amount: Double,
    paidAmount: Double,
    type: DebtType,
    dueDate: Long,
    phone: String,
    notes: String
  ) {
    viewModelScope.launch {
      val newDebt = DebtEntity(
        personName = personName.trim(),
        amount = amount,
        paidAmount = paidAmount,
        type = type,
        dueDate = dueDate,
        phoneOrContact = phone.trim(),
        notes = notes.trim(),
        isSettled = paidAmount >= amount
      )
      repository.insertDebt(newDebt)
    }
  }

  fun recordDebtPayment(
    debt: DebtEntity,
    paymentAmount: Double,
    note: String = "",
    paymentDate: Long = System.currentTimeMillis()
  ) {
    viewModelScope.launch {
      val updatedDebt = debt.withAddedPayment(paidVal = paymentAmount, note = note, paymentDate = paymentDate)
      repository.updateDebt(updatedDebt)
    }
  }

  fun toggleDebtSettled(debt: DebtEntity) {
    viewModelScope.launch {
      val isNowSettled = !debt.isSettled
      repository.updateDebt(
        debt.copy(
          isSettled = isNowSettled,
          paidAmount = if (isNowSettled) debt.amount else 0.0
        )
      )
    }
  }

  fun deleteDebt(debt: DebtEntity) {
    viewModelScope.launch {
      repository.deleteDebt(debt)
    }
  }

  // Project Actions
  fun addProject(
    title: String,
    description: String,
    status: ProjectStatus,
    progressPercent: Int,
    allocatedBudget: Double,
    startDate: Long,
    targetEndDate: Long,
    client: String
  ) {
    viewModelScope.launch {
      val newProject = ProjectEntity(
        title = title.trim(),
        description = description.trim(),
        status = status,
        progressPercent = progressPercent.coerceIn(0, 100),
        allocatedBudget = allocatedBudget,
        startDate = startDate,
        targetEndDate = targetEndDate,
        clientOrOwner = client.trim()
      )
      repository.insertProject(newProject)
    }
  }

  fun updateProject(project: ProjectEntity) {
    viewModelScope.launch {
      repository.updateProject(project)
    }
  }

  fun deleteProject(project: ProjectEntity) {
    viewModelScope.launch {
      repository.deleteProject(project)
    }
  }

  // Backup and Restore Engine (Item 18)
  fun exportBackupJson(): String {
    val root = JSONObject()
    root.put("version", 1)
    root.put("appName", "الـمُـدِيـر")
    root.put("exportedAt", System.currentTimeMillis())

    // Tasks
    val tasksArr = JSONArray()
    tasks.value.forEach { t ->
      val obj = JSONObject().apply {
        put("id", t.id)
        put("title", t.title)
        put("description", t.description)
        put("isCompleted", t.isCompleted)
        put("priority", t.priority.name)
        put("category", t.category)
        put("dueDate", t.dueDate)
        put("dueTime", t.dueTime)
        put("hasReminder", t.hasReminder)
        put("reminderMinutesBefore", t.reminderMinutesBefore)
        put("requireConfirmation", t.requireConfirmation)
        put("isConfirmed", t.isConfirmed)
        put("confirmationNote", t.confirmationNote)
        put("subtasksJson", t.subtasksJson)
        put("focusMinutes", t.focusMinutes)
        t.projectId?.let { put("projectId", it) }
        t.goalId?.let { put("goalId", it) }
        put("createdAt", t.createdAt)
      }
      tasksArr.put(obj)
    }
    root.put("tasks", tasksArr)

    // Goals
    val goalsArr = JSONArray()
    goals.value.forEach { g ->
      val obj = JSONObject().apply {
        put("id", g.id)
        put("title", g.title)
        put("description", g.description)
        put("category", g.category)
        put("targetDate", g.targetDate)
        put("progressPercent", g.progressPercent)
        put("targetValue", g.targetValue)
        put("currentValue", g.currentValue)
        put("unit", g.unit)
        put("isAchieved", g.isAchieved)
        put("createdAt", g.createdAt)
      }
      goalsArr.put(obj)
    }
    root.put("goals", goalsArr)

    // Transactions
    val txArr = JSONArray()
    transactions.value.forEach { tx ->
      val obj = JSONObject().apply {
        put("id", tx.id)
        put("title", tx.title)
        put("amount", tx.amount)
        put("type", tx.type.name)
        put("category", tx.category)
        put("date", tx.date)
        put("note", tx.note)
        tx.projectId?.let { put("projectId", it) }
      }
      txArr.put(obj)
    }
    root.put("transactions", txArr)

    // Debts
    val debtsArr = JSONArray()
    debts.value.forEach { d ->
      val obj = JSONObject().apply {
        put("id", d.id)
        put("personName", d.personName)
        put("amount", d.amount)
        put("paidAmount", d.paidAmount)
        put("type", d.type.name)
        put("dueDate", d.dueDate)
        put("phoneOrContact", d.phoneOrContact)
        put("notes", d.notes)
        put("isSettled", d.isSettled)
        put("paymentHistoryJson", d.paymentHistoryJson)
        put("createdAt", d.createdAt)
      }
      debtsArr.put(obj)
    }
    root.put("debts", debtsArr)

    // Projects
    val projArr = JSONArray()
    projects.value.forEach { p ->
      val obj = JSONObject().apply {
        put("id", p.id)
        put("title", p.title)
        put("description", p.description)
        put("status", p.status.name)
        put("progressPercent", p.progressPercent)
        put("allocatedBudget", p.allocatedBudget)
        put("startDate", p.startDate)
        put("targetEndDate", p.targetEndDate)
        put("clientOrOwner", p.clientOrOwner)
        put("createdAt", p.createdAt)
      }
      projArr.put(obj)
    }
    root.put("projects", projArr)

    // Budget Limits
    val limitsArr = JSONArray()
    budgetLimits.value.forEach { bl ->
      val obj = JSONObject().apply {
        put("category", bl.category)
        put("monthlyLimit", bl.monthlyLimit)
        put("updatedAt", bl.updatedAt)
      }
      limitsArr.put(obj)
    }
    root.put("budgetLimits", limitsArr)

    return root.toString(2)
  }

  fun restoreFromBackupJson(jsonString: String, onComplete: (Boolean, String) -> Unit) {
    viewModelScope.launch {
      try {
        val root = JSONObject(jsonString)

        // Restore Projects first
        if (root.has("projects")) {
          val arr = root.getJSONArray("projects")
          val list = mutableListOf<ProjectEntity>()
          for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
              ProjectEntity(
                id = o.optInt("id", 0),
                title = o.optString("title", ""),
                description = o.optString("description", ""),
                status = try { ProjectStatus.valueOf(o.optString("status", "IN_PROGRESS")) } catch (e: Exception) { ProjectStatus.IN_PROGRESS },
                progressPercent = o.optInt("progressPercent", 0),
                allocatedBudget = o.optDouble("allocatedBudget", 0.0),
                startDate = o.optLong("startDate", System.currentTimeMillis()),
                targetEndDate = o.optLong("targetEndDate", System.currentTimeMillis() + 86400000L),
                clientOrOwner = o.optString("clientOrOwner", ""),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
              )
            )
          }
          list.forEach { repository.insertProject(it) }
        }

        // Restore Tasks
        if (root.has("tasks")) {
          val arr = root.getJSONArray("tasks")
          val list = mutableListOf<TaskEntity>()
          for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
              TaskEntity(
                id = o.optInt("id", 0),
                title = o.optString("title", ""),
                description = o.optString("description", ""),
                isCompleted = o.optBoolean("isCompleted", false),
                priority = try { TaskPriority.valueOf(o.optString("priority", "MEDIUM")) } catch (e: Exception) { TaskPriority.MEDIUM },
                category = o.optString("category", "عام"),
                dueDate = o.optLong("dueDate", System.currentTimeMillis()),
                dueTime = o.optString("dueTime", "09:00"),
                hasReminder = o.optBoolean("hasReminder", false),
                reminderMinutesBefore = o.optInt("reminderMinutesBefore", 15),
                requireConfirmation = o.optBoolean("requireConfirmation", false),
                isConfirmed = o.optBoolean("isConfirmed", false),
                confirmationNote = o.optString("confirmationNote", ""),
                subtasksJson = o.optString("subtasksJson", "[]"),
                focusMinutes = o.optInt("focusMinutes", 0),
                projectId = if (o.has("projectId")) o.getInt("projectId") else null,
                goalId = if (o.has("goalId")) o.getInt("goalId") else null,
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
              )
            )
          }
          list.forEach { repository.insertTask(it) }
        }

        // Restore Goals
        if (root.has("goals")) {
          val arr = root.getJSONArray("goals")
          val list = mutableListOf<GoalEntity>()
          for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
              GoalEntity(
                id = o.optInt("id", 0),
                title = o.optString("title", ""),
                description = o.optString("description", ""),
                category = o.optString("category", "عام"),
                targetDate = o.optLong("targetDate", System.currentTimeMillis()),
                progressPercent = o.optInt("progressPercent", 0),
                targetValue = o.optDouble("targetValue", 100.0),
                currentValue = o.optDouble("currentValue", 0.0),
                unit = o.optString("unit", "%"),
                isAchieved = o.optBoolean("isAchieved", false),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
              )
            )
          }
          list.forEach { repository.insertGoal(it) }
        }

        // Restore Transactions
        if (root.has("transactions")) {
          val arr = root.getJSONArray("transactions")
          val list = mutableListOf<TransactionEntity>()
          for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
              TransactionEntity(
                id = o.optInt("id", 0),
                title = o.optString("title", ""),
                amount = o.optDouble("amount", 0.0),
                type = try { TransactionType.valueOf(o.optString("type", "EXPENSE")) } catch (e: Exception) { TransactionType.EXPENSE },
                category = o.optString("category", "عام"),
                date = o.optLong("date", System.currentTimeMillis()),
                note = o.optString("note", ""),
                projectId = if (o.has("projectId")) o.getInt("projectId") else null
              )
            )
          }
          list.forEach { repository.insertTransaction(it) }
        }

        // Restore Debts
        if (root.has("debts")) {
          val arr = root.getJSONArray("debts")
          val list = mutableListOf<DebtEntity>()
          for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
              DebtEntity(
                id = o.optInt("id", 0),
                personName = o.optString("personName", ""),
                amount = o.optDouble("amount", 0.0),
                paidAmount = o.optDouble("paidAmount", 0.0),
                type = try { DebtType.valueOf(o.optString("type", "OWED_TO_ME")) } catch (e: Exception) { DebtType.OWED_TO_ME },
                dueDate = o.optLong("dueDate", System.currentTimeMillis()),
                phoneOrContact = o.optString("phoneOrContact", ""),
                notes = o.optString("notes", ""),
                isSettled = o.optBoolean("isSettled", false),
                paymentHistoryJson = o.optString("paymentHistoryJson", "[]"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
              )
            )
          }
          list.forEach { repository.insertDebt(it) }
        }

        // Restore Budget Limits
        if (root.has("budgetLimits")) {
          val arr = root.getJSONArray("budgetLimits")
          val list = mutableListOf<BudgetLimitEntity>()
          for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
              BudgetLimitEntity(
                category = o.optString("category", "عام"),
                monthlyLimit = o.optDouble("monthlyLimit", 50000.0),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
              )
            )
          }
          list.forEach { repository.setBudgetLimit(it) }
        }

        onComplete(true, "تمت استعادة البيانات بنجاح تام!")
      } catch (e: Exception) {
        onComplete(false, "فشل استيراد النسخة الاحتياطية: ${e.localizedMessage}")
      }
    }
  }
}
