package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.BudgetLimitDao
import com.example.data.dao.DebtDao
import com.example.data.dao.GoalDao
import com.example.data.dao.ProjectDao
import com.example.data.dao.TaskDao
import com.example.data.dao.TransactionDao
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
  entities = [
    TaskEntity::class,
    GoalEntity::class,
    TransactionEntity::class,
    BudgetLimitEntity::class,
    DebtEntity::class,
    ProjectEntity::class
  ],
  version = 2,
  exportSchema = false
)
@TypeConverters(AppConverters::class)
abstract class AlMudeerDatabase : RoomDatabase() {
  abstract fun taskDao(): TaskDao
  abstract fun goalDao(): GoalDao
  abstract fun transactionDao(): TransactionDao
  abstract fun budgetLimitDao(): BudgetLimitDao
  abstract fun debtDao(): DebtDao
  abstract fun projectDao(): ProjectDao

  companion object {
    @Volatile
    private var INSTANCE: AlMudeerDatabase? = null

    fun getDatabase(context: Context): AlMudeerDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AlMudeerDatabase::class.java,
          "al_mudeer_db"
        )
          .fallbackToDestructiveMigration()
          .build()
        INSTANCE = instance
        
        CoroutineScope(Dispatchers.IO).launch {
          try {
            populateInitialDataIfEmpty(instance)
          } catch (e: Exception) {
            e.printStackTrace()
          }
        }
        
        instance
      }
    }

    private suspend fun populateInitialDataIfEmpty(db: AlMudeerDatabase) {
      if (db.taskDao().getTaskCount() > 0 || db.projectDao().getProjectCount() > 0) {
        return
      }
      val now = System.currentTimeMillis()
      val day = 86400000L

      // Initial Projects
      val p1 = ProjectEntity(
        id = 1,
        title = "إطلاق المتجر الإلكتروني",
        description = "تطوير وإطلاق منصة البيع المباشر وتكامل الدفع والشحن",
        status = ProjectStatus.IN_PROGRESS,
        progressPercent = 65,
        allocatedBudget = 250000.0,
        startDate = now - (15 * day),
        targetEndDate = now + (30 * day),
        clientOrOwner = "مشروع خاص"
      )
      val p2 = ProjectEntity(
        id = 2,
        title = "تجديد وتجهيز المكتب",
        description = "شراء المعدات وتجهيز شبكة العمل واستقبال العملاء",
        status = ProjectStatus.PLANNING,
        progressPercent = 20,
        allocatedBudget = 120000.0,
        startDate = now - (2 * day),
        targetEndDate = now + (45 * day),
        clientOrOwner = "الإدارة"
      )
      db.projectDao().insertProjects(listOf(p1, p2))

      // Initial Tasks
      val tasks = listOf(
        TaskEntity(
          title = "مراجعة عروض أسعار بوابات الدفع الإلكتروني",
          description = "المقارنة بين بوابات الدفع واختيار الأنسب لتقليل العمولات",
          isCompleted = false,
          priority = TaskPriority.URGENT,
          category = "مشروع",
          dueDate = now + (1 * day),
          dueTime = "10:30",
          hasReminder = true,
          reminderMinutesBefore = 15,
          requireConfirmation = true,
          isConfirmed = false,
          projectId = 1
        ),
        TaskEntity(
          title = "إعداد التقرير المالي الشهري للإدارة",
          description = "حصر الإيرادات والمصروفات والديون المحصلة بالدينار الجزائري",
          isCompleted = false,
          priority = TaskPriority.HIGH,
          category = "مالي",
          dueDate = now + (2 * day),
          dueTime = "12:00",
          hasReminder = true,
          reminderMinutesBefore = 30,
          requireConfirmation = true,
          isConfirmed = false
        ),
        TaskEntity(
          title = "متابعة تحصيل الدفعة الأولى من العميل رفيق",
          description = "الاتصال وتأكيد استلام الفاتورة الرسمية",
          isCompleted = false,
          priority = TaskPriority.HIGH,
          category = "ديون",
          dueDate = now + (3 * day),
          dueTime = "14:00",
          hasReminder = true,
          reminderMinutesBefore = 15,
          requireConfirmation = false,
          isConfirmed = false
        ),
        TaskEntity(
          title = "تحديد ميزانية التسويق لحملة الشهر القادم",
          description = "توزيع الميزانية على منصات التواصل الإعلانية",
          isCompleted = true,
          priority = TaskPriority.MEDIUM,
          category = "مالي",
          dueDate = now - (1 * day),
          dueTime = "16:00",
          hasReminder = false,
          requireConfirmation = false,
          isConfirmed = true
        )
      )
      db.taskDao().insertTasks(tasks)

      // Initial Goals
      val goals = listOf(
        GoalEntity(
          title = "ادخار صندوق الطوارئ 500,000 د.ج",
          description = "تخصيص جزء من الدخل الشهري في حساب ادخاري آمن",
          category = "مالي",
          targetDate = now + (180 * day),
          progressPercent = 60,
          targetValue = 500000.0,
          currentValue = 300000.0,
          unit = "د.ج",
          isAchieved = false
        ),
        GoalEntity(
          title = "إنهاء 3 مشاريع ريادية هذا العام",
          description = "إنجاز المشاريع المخطط لها وفق الجدول الزمني",
          category = "مهني",
          targetDate = now + (120 * day),
          progressPercent = 33,
          targetValue = 3.0,
          currentValue = 1.0,
          unit = "مشروع",
          isAchieved = false
        ),
        GoalEntity(
          title = "قراءة 12 كتاباً في القيادة والإدارة المالية",
          description = "بمعدل كتاب واحد شهرياً لاكتساب مهارات إدارية متقدمة",
          category = "تطوير ذات",
          targetDate = now + (200 * day),
          progressPercent = 50,
          targetValue = 12.0,
          currentValue = 6.0,
          unit = "كتاب",
          isAchieved = false
        )
      )
      db.goalDao().insertGoals(goals)

      // Initial Transactions
      val transactions = listOf(
        TransactionEntity(
          title = "إيراد مبيعات واستشارات تطوير الأعمال",
          amount = 185000.0,
          type = TransactionType.INCOME,
          category = "أرباح ومبيعات",
          date = now - (2 * day),
          note = "دفعة خدمات استشارية"
        ),
        TransactionEntity(
          title = "تراخيص برمجيات واستضافة سحابية",
          amount = 14500.0,
          type = TransactionType.EXPENSE,
          category = "تقنية",
          date = now - (3 * day),
          note = "اشتراك سنوي"
        ),
        TransactionEntity(
          title = "إعلانات وحملات تسويقية",
          amount = 28000.0,
          type = TransactionType.EXPENSE,
          category = "تسويق",
          date = now - (5 * day),
          note = "حملة إطلاق المتجر"
        ),
        TransactionEntity(
          title = "فواتير ومصاريف تشغيلية",
          amount = 12000.0,
          type = TransactionType.EXPENSE,
          category = "تشغيل",
          date = now - (6 * day),
          note = "كهرباء واتصالات"
        )
      )
      db.transactionDao().insertTransactions(transactions)

      // Initial Debts
      val debts = listOf(
        DebtEntity(
          personName = "العميل رفيق بن علي",
          amount = 75000.0,
          paidAmount = 35000.0,
          type = DebtType.OWED_TO_ME,
          dueDate = now + (7 * day),
          phoneOrContact = "0550123456",
          notes = "مستحقات استشارة تطوير الأعمال",
          isSettled = false
        ),
        DebtEntity(
          personName = "مؤسسة التوريدات التقنية",
          amount = 45000.0,
          paidAmount = 45000.0,
          type = DebtType.OWED_BY_ME,
          dueDate = now - (2 * day),
          phoneOrContact = "021234567",
          notes = "تم السداد بالكامل عبر التحويل البنكي",
          isSettled = true
        ),
        DebtEntity(
          personName = "شركة التجهيزات والمكتب",
          amount = 60000.0,
          paidAmount = 25000.0,
          type = DebtType.OWED_BY_ME,
          dueDate = now + (14 * day),
          phoneOrContact = "0770987654",
          notes = "القسط الثاني لأجهزة المكتب",
          isSettled = false
        )
      )
      db.debtDao().insertDebts(debts)

      // Initial Budget Limits
      val limits = listOf(
        BudgetLimitEntity(category = "تسويق", monthlyLimit = 50000.0),
        BudgetLimitEntity(category = "تقنية", monthlyLimit = 30000.0),
        BudgetLimitEntity(category = "تشغيل", monthlyLimit = 40000.0),
        BudgetLimitEntity(category = "شخصي", monthlyLimit = 60000.0)
      )
      db.budgetLimitDao().insertLimits(limits)
    }
  }
}
