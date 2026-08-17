package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BudgetLimitEntity
import com.example.data.model.DebtEntity
import com.example.data.model.GoalEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
  @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, priority DESC, dueDate ASC")
  fun getAllTasks(): Flow<List<TaskEntity>>

  @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY isCompleted ASC, priority DESC")
  fun getTasksByProject(projectId: Int): Flow<List<TaskEntity>>

  @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY priority DESC, dueDate ASC LIMIT 5")
  fun getUrgentTasks(): Flow<List<TaskEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTask(task: TaskEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTasks(tasks: List<TaskEntity>)

  @Update
  suspend fun updateTask(task: TaskEntity)

  @Delete
  suspend fun deleteTask(task: TaskEntity)

  @Query("DELETE FROM tasks WHERE id = :id")
  suspend fun deleteTaskById(id: Int)

  @Query("SELECT COUNT(*) FROM tasks")
  suspend fun getTaskCount(): Int
}

@Dao
interface GoalDao {
  @Query("SELECT * FROM goals ORDER BY isAchieved ASC, targetDate ASC")
  fun getAllGoals(): Flow<List<GoalEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGoal(goal: GoalEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGoals(goals: List<GoalEntity>)

  @Update
  suspend fun updateGoal(goal: GoalEntity)

  @Delete
  suspend fun deleteGoal(goal: GoalEntity)

  @Query("DELETE FROM goals WHERE id = :id")
  suspend fun deleteGoalById(id: Int)

  @Query("SELECT COUNT(*) FROM goals")
  suspend fun getGoalCount(): Int
}

@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions ORDER BY date DESC")
  fun getAllTransactions(): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions WHERE projectId = :projectId ORDER BY date DESC")
  fun getTransactionsByProject(projectId: Int): Flow<List<TransactionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(transaction: TransactionEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransactions(transactions: List<TransactionEntity>)

  @Update
  suspend fun updateTransaction(transaction: TransactionEntity)

  @Delete
  suspend fun deleteTransaction(transaction: TransactionEntity)

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteTransactionById(id: Int)

  @Query("SELECT COUNT(*) FROM transactions")
  suspend fun getTransactionCount(): Int
}

@Dao
interface BudgetLimitDao {
  @Query("SELECT * FROM budget_limits")
  fun getAllLimits(): Flow<List<BudgetLimitEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdateLimit(limit: BudgetLimitEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLimits(limits: List<BudgetLimitEntity>)

  @Query("SELECT COUNT(*) FROM budget_limits")
  suspend fun getLimitCount(): Int
}

@Dao
interface DebtDao {
  @Query("SELECT * FROM debts ORDER BY isSettled ASC, dueDate ASC")
  fun getAllDebts(): Flow<List<DebtEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDebt(debt: DebtEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDebts(debts: List<DebtEntity>)

  @Update
  suspend fun updateDebt(debt: DebtEntity)

  @Delete
  suspend fun deleteDebt(debt: DebtEntity)

  @Query("DELETE FROM debts WHERE id = :id")
  suspend fun deleteDebtById(id: Int)

  @Query("SELECT COUNT(*) FROM debts")
  suspend fun getDebtCount(): Int
}

@Dao
interface ProjectDao {
  @Query("SELECT * FROM projects ORDER BY status ASC, targetEndDate ASC")
  fun getAllProjects(): Flow<List<ProjectEntity>>

  @Query("SELECT * FROM projects WHERE id = :id")
  suspend fun getProjectById(id: Int): ProjectEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProject(project: ProjectEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProjects(projects: List<ProjectEntity>)

  @Update
  suspend fun updateProject(project: ProjectEntity)

  @Delete
  suspend fun deleteProject(project: ProjectEntity)

  @Query("DELETE FROM projects WHERE id = :id")
  suspend fun deleteProjectById(id: Int)

  @Query("SELECT COUNT(*) FROM projects")
  suspend fun getProjectCount(): Int
}
