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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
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
import com.example.data.model.BudgetLimitEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.components.AppHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatShortDate
import com.example.ui.theme.AmberBg
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonBg
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary

@Composable
fun BudgetScreen(
  transactions: List<TransactionEntity>,
  budgetLimits: List<BudgetLimitEntity>,
  projects: List<ProjectEntity>,
  onAddTransaction: (String, Double, TransactionType, String, Long, String, Int?, String, String) -> Unit,
  onSetBudgetLimit: (String, Double) -> Unit,
  onDeleteTransaction: (TransactionEntity) -> Unit,
  onAcceptBudgetTip: (com.example.data.model.BudgetTipSuggestion) -> Unit = {},
  onOpenAiAdvisor: () -> Unit
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  var selectedTypeFilter by remember { mutableStateOf<TransactionType?>(null) }
  var showAddDialog by remember { mutableStateOf(false) }
  var showLimitDialog by remember { mutableStateOf(false) }
  var txToDelete by remember { mutableStateOf<TransactionEntity?>(null) }

  val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
  val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
  val netBalance = totalIncome - totalExpense

  val filteredTransactions = remember(transactions, selectedTypeFilter) {
    if (selectedTypeFilter == null) transactions
    else transactions.filter { it.type == selectedTypeFilter }
  }

  // Category expense breakdown for budget limits
  val expenseByCategory = remember(transactions) {
    transactions.filter { it.type == TransactionType.EXPENSE }
      .groupBy { it.category }
      .mapValues { entry -> entry.value.sumOf { it.amount } }
  }

  Box(modifier = Modifier.fillMaxSize().testTag("budget_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 120.dp)
    ) {
      item {
        AppHeader(
          title = "إدارة الميزانية والسيولة المالية",
          subtitle = "تتبع الإيرادات، ضبط المصروفات بالدينار الجزائري، ومراقبة سقف الإنفاق",
          onAiClick = onOpenAiAdvisor
        )
      }

      // Balance Card
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Text(
              text = "صافي الرصيد والسيولة الحالية",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = formatCurrency(netBalance),
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = if (netBalance >= 0) EmeraldSuccess else CrimsonLight
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              // Income
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(EmeraldBg),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = "دخل",
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = "إجمالي الإيرادات",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = formatCurrency(totalIncome),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldSuccess
                  )
                }
              }

              // Expense
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CrimsonBg),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "مصروف",
                    tint = CrimsonDanger,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = "إجمالي المصروفات",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = formatCurrency(totalExpense),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CrimsonLight
                  )
                }
              }
            }
          }
        }
      }

      // Budget Limits Section
      item {
        Spacer(modifier = Modifier.height(10.dp))
        SectionHeader(
          title = "سقف ميزانية التصنيفات (شهري)",
          actionText = "+ تحديد سقف",
          onActionClick = { showLimitDialog = true }
        )
      }

      if (budgetLimits.isNotEmpty()) {
        item {
          LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(budgetLimits) { limit ->
              val spent = expenseByCategory[limit.category] ?: 0.0
              val fraction = (spent / limit.monthlyLimit).toFloat().coerceIn(0f, 1f)
              val isOver = spent > limit.monthlyLimit

              Card(
                modifier = Modifier.width(200.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                  containerColor = if (isOver) CrimsonBg.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = limit.category,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold
                    )
                    if (isOver) {
                      Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "تجاوز السقف",
                        tint = CrimsonDanger,
                        modifier = Modifier.size(16.dp)
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(6.dp))

                  LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(6.dp)
                      .clip(RoundedCornerShape(3.dp)),
                    color = if (isOver) CrimsonDanger else NavyPrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                  )

                  Spacer(modifier = Modifier.height(6.dp))

                  Text(
                    text = "${formatCurrency(spent)} / ${formatCurrency(limit.monthlyLimit)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = if (isOver) CrimsonDanger else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }

      // Transactions Section
      item {
        Spacer(modifier = Modifier.height(14.dp))
        SectionHeader(title = "سجل العمليات والمعاملات")

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = selectedTypeFilter == null,
            onClick = { selectedTypeFilter = null },
            label = { Text("الكل") }
          )
          FilterChip(
            selected = selectedTypeFilter == TransactionType.INCOME,
            onClick = { selectedTypeFilter = TransactionType.INCOME },
            label = { Text("إيرادات فقط") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = EmeraldSuccess,
              selectedLabelColor = Color.White
            )
          )
          FilterChip(
            selected = selectedTypeFilter == TransactionType.EXPENSE,
            onClick = { selectedTypeFilter = TransactionType.EXPENSE },
            label = { Text("مصروفات فقط") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = CrimsonLight,
              selectedLabelColor = Color.White
            )
          )
        }
      }

      if (filteredTransactions.isEmpty()) {
        item {
          EmptyStateCard(
            title = "لا توجد معاملات مسجلة",
            description = "سجل الإيرادات والمصروفات لمتابعة التدفق المالي بدقة.",
            actionLabel = "تسجيل معاملة مالية",
            onActionClick = { showAddDialog = true }
          )
        }
      } else {
        items(filteredTransactions, key = { it.id }) { tx ->
          val linkedProject = projects.firstOrNull { it.id == tx.projectId }
          TransactionCard(
            transaction = tx,
            projectName = linkedProject?.title,
            onDeleteClick = { txToDelete = tx }
          )
        }
      }
    }

    // FAB Add Transaction
    FloatingActionButton(
      onClick = { showAddDialog = true },
      containerColor = EmeraldSuccess,
      contentColor = Color.White,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 20.dp, bottom = 90.dp)
        .testTag("add_transaction_fab")
    ) {
      Icon(Icons.Default.Add, contentDescription = "تسجيل معاملة")
    }
  }

  if (showAddDialog) {
    AddTransactionDialog(
      projects = projects,
      onDismiss = { showAddDialog = false },
      onConfirm = { title, amount, type, category, date, note, projectId, timeStr, paymentMethod ->
        onAddTransaction(title, amount, type, category, date, note, projectId, timeStr, paymentMethod)
        showAddDialog = false
      }
    )
  }

  if (showLimitDialog) {
    SetBudgetLimitDialog(
      onDismiss = { showLimitDialog = false },
      onConfirm = { cat, limit ->
        onSetBudgetLimit(cat, limit)
        showLimitDialog = false
      }
    )
  }

  if (txToDelete != null) {
    AlertDialog(
      onDismissRequest = { txToDelete = null },
      title = { Text("حذف المعاملة") },
      text = { Text("هل تريد حذف المعاملة '${txToDelete?.title}' بقيمة ${formatCurrency(txToDelete?.amount ?: 0.0)}؟") },
      confirmButton = {
        Button(
          onClick = {
            txToDelete?.let { onDeleteTransaction(it) }
            txToDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonDanger)
        ) {
          Text("حذف")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { txToDelete = null }) {
          Text("إلغاء")
        }
      }
    )
  }
}

@Composable
fun TransactionCard(
  transaction: TransactionEntity,
  projectName: String?,
  onDeleteClick: () -> Unit
) {
  val isIncome = transaction.type == TransactionType.INCOME
  var isExpanded by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 4.dp)
      .animateContentSize()
      .clickable { isExpanded = !isExpanded }
      .testTag("tx_card_${transaction.id}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 1.dp)
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (isIncome) EmeraldBg else CrimsonBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
            contentDescription = null,
            tint = if (isIncome) EmeraldSuccess else CrimsonDanger,
            modifier = Modifier.size(22.dp)
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = transaction.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (isExpanded) Int.MAX_VALUE else 1,
            overflow = TextOverflow.Ellipsis
          )

          Spacer(modifier = Modifier.height(2.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (isIncome) EmeraldBg else CrimsonBg
            ) {
              Text(
                text = transaction.category,
                style = MaterialTheme.typography.labelSmall,
                color = if (isIncome) EmeraldSuccess else CrimsonDanger,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }

            Text(
              text = formatShortDate(transaction.date),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (transaction.timeStr.isNotBlank()) {
              Text(
                text = "• ⏰ ${transaction.timeStr}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "${if (isIncome) "+" else "-"}${formatCurrency(transaction.amount)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (isIncome) EmeraldSuccess else CrimsonLight
          )

          Text(
            text = if (isExpanded) "▲ طي" else "▼ تفاصيل",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF64748B),
            fontSize = 10.sp
          )
        }
      }

      // Expandable In-place Details
      if (isExpanded) {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC)
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Full Transaction Details
            if (transaction.note.isNotBlank()) {
              Row(verticalAlignment = Alignment.Top) {
                Text(text = "📝 البيان / الملاحظة: ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                Text(text = transaction.note, style = MaterialTheme.typography.bodySmall, color = NavyDark)
              }
            }

            if (transaction.paymentMethod.isNotBlank()) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "💳 وسيلة الدفع / الحساب: ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                Text(text = transaction.paymentMethod, style = MaterialTheme.typography.bodySmall, color = NavyDark)
              }
            }

            if (projectName != null) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🚀 المشروع المرتبط: ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                Text(text = projectName, style = MaterialTheme.typography.bodySmall, color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)
              }
            }

            // Action delete button
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically
            ) {
              OutlinedButton(
                onClick = onDeleteClick,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
              ) {
                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = CrimsonDanger, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("حذف المعاملة", style = MaterialTheme.typography.labelSmall, color = CrimsonDanger)
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Full-Screen Add Transaction Page
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
  projects: List<ProjectEntity>,
  onDismiss: () -> Unit,
  onConfirm: (
    title: String,
    amount: Double,
    type: TransactionType,
    category: String,
    date: Long,
    note: String,
    projectId: Int?,
    timeStr: String,
    paymentMethod: String
  ) -> Unit
) {
  var type by remember { mutableStateOf(TransactionType.EXPENSE) }
  var title by remember { mutableStateOf("") }
  var amountStr by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("تشغيل") }
  var timeStr by remember { mutableStateOf("12:00") }
  var paymentMethod by remember { mutableStateOf("نقداً 💵") }
  var note by remember { mutableStateOf("") }
  var selectedProjectId by remember { mutableStateOf<Int?>(null) }
  var daysAgo by remember { mutableStateOf(0) }

  // Presets for Expenses
  val expenseCategories = listOf("تشغيل ⚙️", "فواتير ⚡", "تسويق 📢", "رواتب 👥", "مستلزمات 📦", "إيجار 🏢", "مواصلات 🚗", "صيانة 🛠️", "طوارئ 🚨", "أخرى 📁")
  val expensePaymentMethods = listOf("نقداً 💵", "بريدي موب 📱", "حساب بنكي 🏛️", "بطاقة ذهبية 💳", "شيك 📜")

  // Presets for Income
  val incomeCategories = listOf("راتب شهري 💼", "أرباح تجارية 📈", "عمل حر / فريلانس 💻", "عوائد استثمارية 💰", "مكافأة / منحة 🎁", "استشارات 💡", "تحويل مالي 🔄", "أخرى 📁")
  val incomePaymentMethods = listOf("نقداً 💵", "حساب بريدي موب 📱", "حساب بنكي BNA/BEA/CPA 🏛️", "شيك 📜")

  val quickTimes = listOf("09:00", "11:30", "14:00", "16:30", "18:00", "20:00")

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = if (type == TransactionType.EXPENSE) "تسجيل مصروف جديد" else "تسجيل مدخول وإيراد جديد",
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp
            )
          },
          navigationIcon = {
            IconButton(onClick = onDismiss) {
              Icon(Icons.Default.Close, contentDescription = "إلغاء")
            }
          },
          actions = {
            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val isValid = title.isNotBlank() && amount > 0
            Button(
              onClick = {
                if (isValid) {
                  val txDate = System.currentTimeMillis() - (daysAgo * 86400000L)
                  onConfirm(
                    title,
                    amount,
                    type,
                    category,
                    txDate,
                    note,
                    selectedProjectId,
                    timeStr,
                    paymentMethod
                  )
                }
              },
              enabled = isValid,
              colors = ButtonDefaults.buttonColors(
                containerColor = if (type == TransactionType.INCOME) EmeraldSuccess else CrimsonDanger
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.padding(end = 8.dp).testTag("submit_add_tx_btn")
            ) {
              Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("حفظ المعاملة")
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
        // Tab Selector between Expense and Income
        item {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF1F5F9),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              // Expense Tab
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (type == TransactionType.EXPENSE) CrimsonDanger else Color.Transparent,
                modifier = Modifier
                  .weight(1f)
                  .clickable {
                    type = TransactionType.EXPENSE
                    category = "تشغيل ⚙️"
                  }
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    Icons.Default.ArrowUpward,
                    contentDescription = null,
                    tint = if (type == TransactionType.EXPENSE) Color.White else Color(0xFF64748B),
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "مصروف / نفقات",
                    fontWeight = FontWeight.Bold,
                    color = if (type == TransactionType.EXPENSE) Color.White else Color(0xFF64748B)
                  )
                }
              }

              // Income Tab
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (type == TransactionType.INCOME) EmeraldSuccess else Color.Transparent,
                modifier = Modifier
                  .weight(1f)
                  .clickable {
                    type = TransactionType.INCOME
                    category = "راتب شهري 💼"
                  }
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = if (type == TransactionType.INCOME) Color.White else Color(0xFF64748B),
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "مدخول / إيرادات",
                    fontWeight = FontWeight.Bold,
                    color = if (type == TransactionType.INCOME) Color.White else Color(0xFF64748B)
                  )
                }
              }
            }
          }
        }

        // Section 1: Title & Amount
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = if (type == TransactionType.EXPENSE) "1. بيان المصروف والمبلغ *" else "1. مصدر المدخول والمبلغ *",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (type == TransactionType.EXPENSE) "اسم / بيان المصروف *" else "اسم / مصدر الإيراد *") },
                placeholder = { Text(if (type == TransactionType.EXPENSE) "مثال: فواتير كهرباء، صيانة، شراء مواد..." else "مثال: راتب شهري، مبيعات متجر، استشارة...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_tx_title_input")
              )

              OutlinedTextField(
                value = amountStr,
                onValueChange = { amountStr = it },
                label = { Text("المبلغ بالدينار الجزائري (د.ج) *") },
                placeholder = { Text("مثال: 45000") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_tx_amount_input")
              )
            }
          }
        }

        // Section 2: Category
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = if (type == TransactionType.EXPENSE) "2. فئة المصروف *" else "2. نوع وتصنيف المدخول *",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              val categories = if (type == TransactionType.EXPENSE) expenseCategories else incomeCategories
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                  FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat, fontSize = 12.sp) }
                  )
                }
              }
            }
          }
        }

        // Section 3: Time and Date
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "3. الوقت والتاريخ",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = timeStr,
                  onValueChange = { timeStr = it },
                  label = { Text("وقت المعاملة (الساعة)") },
                  singleLine = true,
                  modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                  value = if (daysAgo == 0) "اليوم" else if (daysAgo == 1) "الأمس" else "منذ $daysAgo أيام",
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("التاريخ") },
                  modifier = Modifier.weight(1f)
                )
              }

              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(0 to "اليوم 📅", 1 to "أمس 🗓️", 2 to "منذ يومين", 3 to "منذ 3 أيام")) { (d, label) ->
                  FilterChip(
                    selected = daysAgo == d,
                    onClick = { daysAgo = d },
                    label = { Text(label, fontSize = 11.sp) }
                  )
                }
              }

              Text(text = "ساعات شائعة:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickTimes) { t ->
                  FilterChip(
                    selected = timeStr == t,
                    onClick = { timeStr = t },
                    label = { Text(t, fontSize = 11.sp) }
                  )
                }
              }
            }
          }
        }

        // Section 4: Payment Method / Account Destination
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = if (type == TransactionType.EXPENSE) "4. وسيلة الدفع / طريقة الصرف" else "4. الحساب المستلم / جهة الإيداع",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              val methods = if (type == TransactionType.EXPENSE) expensePaymentMethods else incomePaymentMethods
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(methods) { method ->
                  FilterChip(
                    selected = paymentMethod == method,
                    onClick = { paymentMethod = method },
                    label = { Text(method, fontSize = 12.sp) }
                  )
                }
              }
            }
          }
        }

        // Section 5: Notes and Project association
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "5. الملاحظات والربط بمشروع (اختياري)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("الملاحظات والتفاصيل الإضافية") },
                placeholder = { Text("أدخل أي تفاصيل، رقم الفاتورة، أو الشروط...") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
              )

              if (projects.isNotEmpty()) {
                Text(text = "ربط بمشروع محدد:", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  item {
                    FilterChip(
                      selected = selectedProjectId == null,
                      onClick = { selectedProjectId = null },
                      label = { Text("بدون مشروع") }
                    )
                  }
                  items(projects) { p ->
                    FilterChip(
                      selected = selectedProjectId == p.id,
                      onClick = { selectedProjectId = p.id },
                      label = { Text(p.title) }
                    )
                  }
                }
              }
            }
          }
        }

        // Bottom Spacer for scrolling comfort
        item {
          Spacer(modifier = Modifier.height(40.dp))
        }
      }
    }
  }
}

@Composable
fun SetBudgetLimitDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, Double) -> Unit
) {
  var category by remember { mutableStateOf("") }
  var limitStr by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("تحديد سقف ميزانية لتصنيف") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = category,
          onValueChange = { category = it },
          label = { Text("اسم التصنيف (مثل: تسويق، تشغيل)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = limitStr,
          onValueChange = { limitStr = it },
          label = { Text("الحد الأقصى الشهري (ر.س)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val limit = limitStr.toDoubleOrNull() ?: 0.0
          if (category.isNotBlank() && limit > 0) {
            onConfirm(category.trim(), limit)
          }
        },
        enabled = category.isNotBlank() && (limitStr.toDoubleOrNull() ?: 0.0) > 0,
        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
      ) {
        Text("حفظ السقف")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    }
  )
}
