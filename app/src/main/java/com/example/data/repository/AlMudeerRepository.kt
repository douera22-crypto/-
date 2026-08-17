package com.example.data.repository

import com.example.data.database.AlMudeerDatabase
import com.example.data.model.BudgetLimitEntity
import com.example.data.model.DebtEntity
import com.example.data.model.GoalEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

class AlMudeerRepository(private val database: AlMudeerDatabase) {

  // Tasks
  val allTasks: Flow<List<TaskEntity>> = database.taskDao().getAllTasks()
  val urgentTasks: Flow<List<TaskEntity>> = database.taskDao().getUrgentTasks()
  fun getTasksByProject(projectId: Int): Flow<List<TaskEntity>> = database.taskDao().getTasksByProject(projectId)
  suspend fun insertTask(task: TaskEntity): Long = database.taskDao().insertTask(task)
  suspend fun updateTask(task: TaskEntity) = database.taskDao().updateTask(task)
  suspend fun deleteTask(task: TaskEntity) = database.taskDao().deleteTask(task)
  suspend fun deleteTaskById(id: Int) = database.taskDao().deleteTaskById(id)

  // Goals
  val allGoals: Flow<List<GoalEntity>> = database.goalDao().getAllGoals()
  suspend fun insertGoal(goal: GoalEntity): Long = database.goalDao().insertGoal(goal)
  suspend fun updateGoal(goal: GoalEntity) = database.goalDao().updateGoal(goal)
  suspend fun deleteGoal(goal: GoalEntity) = database.goalDao().deleteGoal(goal)
  suspend fun deleteGoalById(id: Int) = database.goalDao().deleteGoalById(id)

  // Transactions / Budget
  val allTransactions: Flow<List<TransactionEntity>> = database.transactionDao().getAllTransactions()
  val allBudgetLimits: Flow<List<BudgetLimitEntity>> = database.budgetLimitDao().getAllLimits()
  fun getTransactionsByProject(projectId: Int): Flow<List<TransactionEntity>> = database.transactionDao().getTransactionsByProject(projectId)
  suspend fun insertTransaction(transaction: TransactionEntity): Long = database.transactionDao().insertTransaction(transaction)
  suspend fun updateTransaction(transaction: TransactionEntity) = database.transactionDao().updateTransaction(transaction)
  suspend fun deleteTransaction(transaction: TransactionEntity) = database.transactionDao().deleteTransaction(transaction)
  suspend fun deleteTransactionById(id: Int) = database.transactionDao().deleteTransactionById(id)
  suspend fun setBudgetLimit(limit: BudgetLimitEntity) = database.budgetLimitDao().insertOrUpdateLimit(limit)

  // Debts
  val allDebts: Flow<List<DebtEntity>> = database.debtDao().getAllDebts()
  suspend fun insertDebt(debt: DebtEntity): Long = database.debtDao().insertDebt(debt)
  suspend fun updateDebt(debt: DebtEntity) = database.debtDao().updateDebt(debt)
  suspend fun deleteDebt(debt: DebtEntity) = database.debtDao().deleteDebt(debt)
  suspend fun deleteDebtById(id: Int) = database.debtDao().deleteDebtById(id)

  // Projects
  val allProjects: Flow<List<ProjectEntity>> = database.projectDao().getAllProjects()
  suspend fun getProjectById(id: Int): ProjectEntity? = database.projectDao().getProjectById(id)
  suspend fun insertProject(project: ProjectEntity): Long = database.projectDao().insertProject(project)
  suspend fun updateProject(project: ProjectEntity) = database.projectDao().updateProject(project)
  suspend fun deleteProject(project: ProjectEntity) = database.projectDao().deleteProject(project)
  suspend fun deleteProjectById(id: Int) = database.projectDao().deleteProjectById(id)
}
