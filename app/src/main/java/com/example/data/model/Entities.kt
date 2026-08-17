package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class SubtaskItem(
  val id: String = UUID.randomUUID().toString(),
  val title: String,
  val isDone: Boolean = false
) {
  fun toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("title", title)
    put("isDone", isDone)
  }

  companion object {
    fun fromJson(json: JSONObject): SubtaskItem = SubtaskItem(
      id = json.optString("id", UUID.randomUUID().toString()),
      title = json.optString("title", ""),
      isDone = json.optBoolean("isDone", false)
    )
  }
}

data class DebtPaymentItem(
  val id: String = UUID.randomUUID().toString(),
  val amount: Double,
  val date: Long = System.currentTimeMillis(),
  val note: String = ""
) {
  fun toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("amount", amount)
    put("date", date)
    put("note", note)
  }

  companion object {
    fun fromJson(json: JSONObject): DebtPaymentItem = DebtPaymentItem(
      id = json.optString("id", UUID.randomUUID().toString()),
      amount = json.optDouble("amount", 0.0),
      date = json.optLong("date", System.currentTimeMillis()),
      note = json.optString("note", "")
    )
  }
}

@Entity(tableName = "tasks")
data class TaskEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val description: String = "",
  val isCompleted: Boolean = false,
  val priority: TaskPriority = TaskPriority.MEDIUM,
  val category: String = "عام",
  val dueDate: Long = System.currentTimeMillis() + 86400000L,
  val dueTime: String = "09:00", // e.g. "09:00", "14:30"
  val hasReminder: Boolean = false, // الإشعارات والتذكيرات
  val reminderMinutesBefore: Int = 15, // التنبيه قبل 15 دقيقة
  val requireConfirmation: Boolean = false, // تتطلب تأكيد إداري قبل الإنجاز
  val isConfirmed: Boolean = false, // تم التأكيد
  val confirmationNote: String = "", // ملاحظة التأكيد
  val subtasksJson: String = "[]", // المهام الفرعية (Item 2)
  val focusMinutes: Int = 0, // دقائق التركيز بمؤقت بومودورو (Item 3)
  val projectId: Int? = null,
  val goalId: Int? = null,
  val estimatedDuration: String = "", // المدة التقديرية (e.g. "30 دقيقة")
  val effortLevel: String = "", // مستوى الجهد (e.g. "خفيف 🟢", "متوسط 🟡", "عالي 🔴")
  val locationContext: String = "", // مكان التنفيذ (e.g. "المكتب 🏢", "عن بعد 💻", "ميداني 🚗")
  val assignedTo: String = "", // المسؤول / المفوض إليه
  val recurrence: String = "", // التكرار (e.g. "يومياً", "أسبوعياً")
  val tags: String = "", // الوسوم (e.g. "إداري، مالي")
  val createdAt: Long = System.currentTimeMillis()
) {
  fun getSubtasks(): List<SubtaskItem> {
    return try {
      val array = JSONArray(subtasksJson)
      val list = mutableListOf<SubtaskItem>()
      for (i in 0 until array.length()) {
        list.add(SubtaskItem.fromJson(array.getJSONObject(i)))
      }
      list
    } catch (e: Exception) {
      emptyList()
    }
  }

  fun withUpdatedSubtasks(newList: List<SubtaskItem>): TaskEntity {
    val array = JSONArray()
    newList.forEach { array.put(it.toJson()) }
    val allCompleted = newList.isNotEmpty() && newList.all { it.isDone }
    return copy(
      subtasksJson = array.toString(),
      isCompleted = if (newList.isNotEmpty()) allCompleted else isCompleted
    )
  }

  val subtasksCount: Int get() = getSubtasks().size
  val completedSubtasksCount: Int get() = getSubtasks().count { it.isDone }
  val subtasksProgress: Float
    get() {
      val total = subtasksCount
      return if (total > 0) completedSubtasksCount.toFloat() / total.toFloat() else 0f
    }
}

@Entity(tableName = "goals")
data class GoalEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val description: String = "",
  val category: String = "عام",
  val targetDate: Long = System.currentTimeMillis() + (30L * 86400000L),
  val progressPercent: Int = 0,
  val targetValue: Double = 100.0,
  val currentValue: Double = 0.0,
  val unit: String = "%",
  val isAchieved: Boolean = false,
  val createdAt: Long = System.currentTimeMillis()
) {
  val remainingDays: Long
    get() {
      val diff = targetDate - System.currentTimeMillis()
      return (diff / 86400000L).coerceAtLeast(0L)
    }

  val remainingHours: Long
    get() {
      val diff = targetDate - System.currentTimeMillis()
      if (diff <= 0) return 0L
      return ((diff % 86400000L) / 3600000L).coerceAtLeast(0L)
    }

  val remainingMinutes: Long
    get() {
      val diff = targetDate - System.currentTimeMillis()
      if (diff <= 0) return 0L
      return ((diff % 3600000L) / 60000L).coerceAtLeast(0L)
    }

  val isExpired: Boolean get() = targetDate < System.currentTimeMillis() && !isAchieved
}

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val amount: Double,
  val type: TransactionType,
  val category: String = "عام",
  val date: Long = System.currentTimeMillis(),
  val timeStr: String = "", // وقت المعاملة (e.g. "14:30")
  val paymentMethod: String = "", // وسيلة الدفع أو الحساب (e.g. "نقداً 💵", "بريدي موب 📱", "حساب بنكي 🏛️")
  val note: String = "",
  val projectId: Int? = null
)

@Entity(tableName = "budget_limits")
data class BudgetLimitEntity(
  @PrimaryKey val category: String,
  val monthlyLimit: Double,
  val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "debts")
data class DebtEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val personName: String,
  val amount: Double,
  val paidAmount: Double = 0.0,
  val type: DebtType,
  val dueDate: Long = System.currentTimeMillis() + (14L * 86400000L),
  val phoneOrContact: String = "",
  val notes: String = "",
  val isSettled: Boolean = false,
  val paymentHistoryJson: String = "[]", // سجل الدفعات التفصيلي (Item 12)
  val createdAt: Long = System.currentTimeMillis()
) {
  val remainingAmount: Double
    get() = (amount - paidAmount).coerceAtLeast(0.0)

  val paymentProgress: Float
    get() = if (amount > 0) ((paidAmount / amount).coerceIn(0.0, 1.0)).toFloat() else 0f

  val daysDifference: Long
    get() = ((System.currentTimeMillis() - dueDate) / 86400000L)

  val isOverdue: Boolean
    get() = !isSettled && dueDate < System.currentTimeMillis()

  // الديون المتعثرة: متأخرة بأكثر من 30 يوماً (Item 13)
  val isDefaulted: Boolean
    get() = !isSettled && daysDifference > 30L

  val overdueDaysCount: Long
    get() = if (isOverdue) daysDifference.coerceAtLeast(0L) else 0L

  fun getPaymentHistory(): List<DebtPaymentItem> {
    return try {
      val array = JSONArray(paymentHistoryJson)
      val list = mutableListOf<DebtPaymentItem>()
      for (i in 0 until array.length()) {
        list.add(DebtPaymentItem.fromJson(array.getJSONObject(i)))
      }
      list.sortedByDescending { it.date }
    } catch (e: Exception) {
      emptyList()
    }
  }

  fun withAddedPayment(paidVal: Double, note: String, paymentDate: Long = System.currentTimeMillis()): DebtEntity {
    val currentHistory = getPaymentHistory().toMutableList()
    val newPayment = DebtPaymentItem(
      amount = paidVal,
      date = paymentDate,
      note = note
    )
    currentHistory.add(0, newPayment)
    val array = JSONArray()
    currentHistory.forEach { array.put(it.toJson()) }
    val newTotalPaid = paidAmount + paidVal
    return copy(
      paidAmount = newTotalPaid,
      paymentHistoryJson = array.toString(),
      isSettled = newTotalPaid >= amount
    )
  }
}

@Entity(tableName = "projects")
data class ProjectEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val description: String = "",
  val status: ProjectStatus = ProjectStatus.IN_PROGRESS,
  val progressPercent: Int = 0,
  val allocatedBudget: Double = 0.0,
  val startDate: Long = System.currentTimeMillis(),
  val targetEndDate: Long = System.currentTimeMillis() + (60L * 86400000L),
  val clientOrOwner: String = "",
  val createdAt: Long = System.currentTimeMillis()
)
