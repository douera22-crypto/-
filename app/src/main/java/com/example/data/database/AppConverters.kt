package com.example.data.database

import androidx.room.TypeConverter
import com.example.data.model.DebtType
import com.example.data.model.ProjectStatus
import com.example.data.model.TaskPriority
import com.example.data.model.TransactionType

class AppConverters {
  @TypeConverter
  fun fromTaskPriority(priority: TaskPriority?): String? = priority?.name

  @TypeConverter
  fun toTaskPriority(value: String?): TaskPriority =
    value?.let { runCatching { TaskPriority.valueOf(it) }.getOrDefault(TaskPriority.MEDIUM) }
      ?: TaskPriority.MEDIUM

  @TypeConverter
  fun fromTransactionType(type: TransactionType?): String? = type?.name

  @TypeConverter
  fun toTransactionType(value: String?): TransactionType =
    value?.let { runCatching { TransactionType.valueOf(it) }.getOrDefault(TransactionType.EXPENSE) }
      ?: TransactionType.EXPENSE

  @TypeConverter
  fun fromDebtType(type: DebtType?): String? = type?.name

  @TypeConverter
  fun toDebtType(value: String?): DebtType =
    value?.let { runCatching { DebtType.valueOf(it) }.getOrDefault(DebtType.OWED_TO_ME) }
      ?: DebtType.OWED_TO_ME

  @TypeConverter
  fun fromProjectStatus(status: ProjectStatus?): String? = status?.name

  @TypeConverter
  fun toProjectStatus(value: String?): ProjectStatus =
    value?.let { runCatching { ProjectStatus.valueOf(it) }.getOrDefault(ProjectStatus.IN_PROGRESS) }
      ?: ProjectStatus.IN_PROGRESS
}
