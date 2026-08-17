package com.example.data.model

enum class TaskPriority(val labelAr: String, val level: Int) {
  URGENT("عاجل جداً", 4),
  HIGH("أولوية عالية", 3),
  MEDIUM("أولوية متوسطة", 2),
  LOW("أولوية عادية", 1)
}

enum class TransactionType(val labelAr: String) {
  INCOME("دخل / إيراد"),
  EXPENSE("مصروف / نفقة")
}

enum class DebtType(val labelAr: String, val actionTitle: String) {
  OWED_TO_ME("مستحق لي (لي)", "تحصيل المبلغ"),
  OWED_BY_ME("مستحق عليّ (علي)", "سداد المبلغ")
}

enum class ProjectStatus(val labelAr: String) {
  PLANNING("قيد التخطيط"),
  IN_PROGRESS("قيد التنفيذ"),
  COMPLETED("مكتمل"),
  ON_HOLD("معلق مؤقتاً")
}
