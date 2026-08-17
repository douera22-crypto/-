package com.example.data.model

data class TaskSuggestion(
  val id: String,
  val title: String,
  val description: String,
  val priority: TaskPriority,
  val category: String,
  val suggestedTime: String,
  val daysOffset: Int = 1,
  val requireConfirmation: Boolean = false,
  val hasReminder: Boolean = true,
  val iconEmoji: String = "⚡"
)

data class GoalSuggestion(
  val id: String,
  val title: String,
  val description: String,
  val category: String,
  val targetValue: Double,
  val unit: String,
  val durationDays: Int = 90,
  val iconEmoji: String = "🎯"
)

data class BudgetTipSuggestion(
  val id: String,
  val title: String,
  val advice: String,
  val category: String,
  val actionLabel: String = "تطبيق فوري",
  val suggestedLimit: Double? = null,
  val iconEmoji: String = "💡"
)

object SuggestionsBank {

  val taskSuggestions = listOf(
    TaskSuggestion(
      id = "st_1",
      title = "مراجعة الكشف المالي الأسبوعي وتدقيق الفواتير",
      description = "تدقيق المداخيل والمصاريف للتأكد من سلامة الميزانية",
      priority = TaskPriority.HIGH,
      category = "مالي",
      suggestedTime = "10:00",
      daysOffset = 1,
      requireConfirmation = true,
      hasReminder = true,
      iconEmoji = "📊"
    ),
    TaskSuggestion(
      id = "st_2",
      title = "الاتصال بالمدينين لمتابعة تحصيل الديون المستحقة",
      description = "متابعة العملاء والشركاء لتحصيل المبالغ المتبقية قبل موعدها",
      priority = TaskPriority.URGENT,
      category = "ديون",
      suggestedTime = "11:30",
      daysOffset = 1,
      requireConfirmation = true,
      hasReminder = true,
      iconEmoji = "🤝"
    ),
    TaskSuggestion(
      id = "st_3",
      title = "عقد اجتماع مراجعة تقدم المشروع مع الفريق",
      description = "تقييم المخرجات المنفذة ومعالجة العقبات التشغيلية",
      priority = TaskPriority.HIGH,
      category = "مشروع",
      suggestedTime = "14:00",
      daysOffset = 2,
      requireConfirmation = false,
      hasReminder = true,
      iconEmoji = "🚀"
    ),
    TaskSuggestion(
      id = "st_4",
      title = "تخصيص نسبة 15% من الدخل لصندوق الطوارئ",
      description = "تحويل تلقائي لحساب الادخار لتأمين السيولة",
      priority = TaskPriority.MEDIUM,
      category = "ادخار",
      suggestedTime = "09:00",
      daysOffset = 3,
      requireConfirmation = true,
      hasReminder = true,
      iconEmoji = "💰"
    ),
    TaskSuggestion(
      id = "st_5",
      title = "تحديث خطة العمل وتوزيع المهام للأسبوع القادم",
      description = "ترتيب الأولويات الإدارية وتحديد مواعيد التسليم",
      priority = TaskPriority.MEDIUM,
      category = "إداري",
      suggestedTime = "16:00",
      daysOffset = 4,
      requireConfirmation = false,
      hasReminder = true,
      iconEmoji = "📝"
    ),
    TaskSuggestion(
      id = "st_6",
      title = "مقارنة عروض الموردين لخفض تكاليف التشغيل",
      description = "البحث عن بدائل موثوقة وأسعار تفضيلية للمعدات والخدمات",
      priority = TaskPriority.MEDIUM,
      category = "تشغيل",
      suggestedTime = "13:00",
      daysOffset = 5,
      requireConfirmation = false,
      hasReminder = true,
      iconEmoji = "🔍"
    )
  )

  val goalSuggestions = listOf(
    GoalSuggestion(
      id = "sg_1",
      title = "بناء صندوق طوارئ آمن 300,000 د.ج",
      description = "تغطية مصاريف 3 إلى 6 أشهر لحماية النشاط من التقلبات",
      category = "مالي",
      targetValue = 300000.0,
      unit = "د.ج",
      durationDays = 180,
      iconEmoji = "🛡️"
    ),
    GoalSuggestion(
      id = "sg_2",
      title = "زيادة المبيعات الشهرية إلى 500,000 د.ج",
      description = "استقطاب عملاء جدد وتطوير قنوات التسويق الإلكتروني",
      category = "نمو وأرباح",
      targetValue = 500000.0,
      unit = "د.ج",
      durationDays = 90,
      iconEmoji = "📈"
    ),
    GoalSuggestion(
      id = "sg_3",
      title = "تسوية وتصفية جميع الديون والالتزامات",
      description = "سداد الديون المستحقة بالكامل للوصول إلى استقلال مالي",
      category = "ديون",
      targetValue = 100.0,
      unit = "%",
      durationDays = 120,
      iconEmoji = "✨"
    ),
    GoalSuggestion(
      id = "sg_4",
      title = "إتمام مرحلة إطلاق التطبيق أو المتجر 100%",
      description = "الانتهاء من كافة متطلبات الإطلاق والاختبارات الميدانية",
      category = "مشاريع",
      targetValue = 100.0,
      unit = "%",
      durationDays = 60,
      iconEmoji = "🎯"
    )
  )

  val budgetTipSuggestions = listOf(
    BudgetTipSuggestion(
      id = "sb_1",
      title = "تطبيق قاعدة 50/30/20 المالية",
      advice = "قسم الدخل إلى 50% احتياجات أساسية، 30% رغبات وتطوير، 20% ادخار واستثمار لتأمين مستقبلك المالي.",
      category = "تخطيط",
      iconEmoji = "⚖️"
    ),
    BudgetTipSuggestion(
      id = "sb_2",
      title = "وضع حد شهري للمصاريف التشغيلية (35,000 د.ج)",
      advice = "تحديد سقف صارم لمصاريف التشغيل يمنع تسرب السيولة النقدية غير المبرر.",
      category = "تشغيل",
      suggestedLimit = 35000.0,
      iconEmoji = "🛑"
    ),
    BudgetTipSuggestion(
      id = "sb_3",
      title = "المتابعة الاستباقية للديون المستحقة",
      advice = "التواصل الدوري قبل حلول موعد الاستحقاق بـ 48 ساعة يرفع نسبة التحصيل في الموعد إلى أكثر من 85%.",
      category = "ديون",
      iconEmoji = "📞"
    ),
    BudgetTipSuggestion(
      id = "sb_4",
      title = "مراجعة الاشتراكات والبرمجيات غير المستغلة",
      advice = "إلغاء الأدوات والخدمات غير النشطة يوفر سنوياً ما يصل إلى 15% من الميزانية الرقمية.",
      category = "تقنية",
      iconEmoji = "✂️"
    )
  )
}
