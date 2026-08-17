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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.example.data.model.DebtEntity
import com.example.data.model.DebtType
import com.example.ui.components.AppHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatShortDate
import com.example.ui.components.isDateOverdue
import com.example.ui.theme.CrimsonBg
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary

enum class DebtFilterMode {
  ACTIVE,
  OWED_TO_ME,
  OWED_BY_ME,
  DEFAULTED, // المتعثرة (Item 13)
  SETTLED
}

@Composable
fun DebtsScreen(
  debts: List<DebtEntity>,
  onAddDebt: (String, Double, Double, DebtType, Long, String, String) -> Unit,
  onRecordPayment: (DebtEntity, Double, String) -> Unit,
  onToggleSettled: (DebtEntity) -> Unit,
  onDeleteDebt: (DebtEntity) -> Unit,
  onOpenAiAdvisor: () -> Unit
) {
  var filterMode by remember { mutableStateOf(DebtFilterMode.ACTIVE) }
  var showAddDialog by remember { mutableStateOf(false) }
  var debtToPay by remember { mutableStateOf<DebtEntity?>(null) }
  var debtToDelete by remember { mutableStateOf<DebtEntity?>(null) }

  val totalOwedToMe = debts.filter { it.type == DebtType.OWED_TO_ME && !it.isSettled }.sumOf { it.remainingAmount }
  val totalOwedByMe = debts.filter { it.type == DebtType.OWED_BY_ME && !it.isSettled }.sumOf { it.remainingAmount }
  val netDebtPosition = totalOwedToMe - totalOwedByMe
  val defaultedDebts = debts.filter { it.isDefaulted && !it.isSettled }
  val totalDefaultedAmount = defaultedDebts.sumOf { it.remainingAmount }

  val filteredDebts = remember(debts, filterMode) {
    when (filterMode) {
      DebtFilterMode.ACTIVE -> debts.filter { !it.isSettled }
      DebtFilterMode.OWED_TO_ME -> debts.filter { it.type == DebtType.OWED_TO_ME && !it.isSettled }
      DebtFilterMode.OWED_BY_ME -> debts.filter { it.type == DebtType.OWED_BY_ME && !it.isSettled }
      DebtFilterMode.DEFAULTED -> defaultedDebts
      DebtFilterMode.SETTLED -> debts.filter { it.isSettled }
    }
  }

  Box(modifier = Modifier.fillMaxSize().testTag("debts_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 120.dp)
    ) {
      item {
        AppHeader(
          title = "إدارة الديون وسجل الدفعات",
          subtitle = "متابعة المستحقات، سجل الأقساط، وتتبع الديون المتعثرة بالدينار الجزائري",
          onAiClick = onOpenAiAdvisor
        )
      }

      // Summary Card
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
              text = "صافي الموقف المالي للديون",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = formatCurrency(netDebtPosition),
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = if (netDebtPosition >= 0) EmeraldSuccess else CrimsonLight
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              // Owed to me (لي)
              Column {
                Text(
                  text = "مستحقات لك (لي)",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = formatCurrency(totalOwedToMe),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldSuccess
                )
              }

              Box(
                modifier = Modifier
                  .width(1.dp)
                  .height(32.dp)
                  .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
              )

              // Owed by me (علي)
              Column {
                Text(
                  text = "مستحق عليك (عليّ)",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = formatCurrency(totalOwedByMe),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = CrimsonDanger
                )
              }
            }

            // Defaulted Debts Alert Metric (Item 13)
            if (defaultedDebts.isNotEmpty()) {
              Spacer(modifier = Modifier.height(12.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF2F2),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.Warning,
                      contentDescription = null,
                      tint = CrimsonDanger,
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "ديون متعثرة (> 30 يوم): ${defaultedDebts.size}",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = CrimsonDanger
                    )
                  }
                  Text(
                    text = formatCurrency(totalDefaultedAmount),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CrimsonDanger
                  )
                }
              }
            }
          }
        }
      }

      // Filter chips
      item {
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          item {
            FilterChip(
              selected = filterMode == DebtFilterMode.ACTIVE,
              onClick = { filterMode = DebtFilterMode.ACTIVE },
              label = { Text("الديون النشطة") }
            )
          }
          item {
            FilterChip(
              selected = filterMode == DebtFilterMode.OWED_TO_ME,
              onClick = { filterMode = DebtFilterMode.OWED_TO_ME },
              label = { Text("مستحق لي (لي)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = EmeraldSuccess,
                selectedLabelColor = Color.White
              )
            )
          }
          item {
            FilterChip(
              selected = filterMode == DebtFilterMode.OWED_BY_ME,
              onClick = { filterMode = DebtFilterMode.OWED_BY_ME },
              label = { Text("مستحق عليّ (علي)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = CrimsonLight,
                selectedLabelColor = Color.White
              )
            )
          }
          item {
            FilterChip(
              selected = filterMode == DebtFilterMode.DEFAULTED,
              onClick = { filterMode = DebtFilterMode.DEFAULTED },
              label = { Text("🚨 المتعثرة (${defaultedDebts.size})") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = CrimsonDanger,
                selectedLabelColor = Color.White
              )
            )
          }
          item {
            FilterChip(
              selected = filterMode == DebtFilterMode.SETTLED,
              onClick = { filterMode = DebtFilterMode.SETTLED },
              label = { Text("المسددة بالكامل") }
            )
          }
        }
      }

      if (filteredDebts.isEmpty()) {
        item {
          EmptyStateCard(
            title = if (filterMode == DebtFilterMode.SETTLED) "لا توجد ديون مسددة بعد" else if (filterMode == DebtFilterMode.DEFAULTED) "لا توجد ديون متعثرة حالياً 🎉" else "لا توجد ديون مطابقة",
            description = "سجل التزاماتك المالية ومستحقاتك لدى الآخرين لجدولتها وتوثيق دفعاتها بدقة.",
            actionLabel = "إضافة سجل دين جديد",
            onActionClick = { showAddDialog = true }
          )
        }
      } else {
        items(filteredDebts, key = { it.id }) { debt ->
          DebtCard(
            debt = debt,
            onRecordPaymentClick = { debtToPay = debt },
            onToggleSettledClick = { onToggleSettled(debt) },
            onDeleteClick = { debtToDelete = debt }
          )
        }
      }
    }

    // FAB Add Debt
    FloatingActionButton(
      onClick = { showAddDialog = true },
      containerColor = Color(0xFF8B5CF6),
      contentColor = Color.White,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 20.dp, bottom = 90.dp)
        .testTag("add_debt_fab")
    ) {
      Icon(Icons.Default.Add, contentDescription = "إضافة دين")
    }
  }

  if (showAddDialog) {
    AddDebtDialog(
      onDismiss = { showAddDialog = false },
      onConfirm = { name, amount, paid, type, due, phone, notes ->
        onAddDebt(name, amount, paid, type, due, phone, notes)
        showAddDialog = false
      }
    )
  }

  if (debtToPay != null) {
    RecordPaymentDialog(
      debt = debtToPay!!,
      onDismiss = { debtToPay = null },
      onConfirm = { payment, note ->
        onRecordPayment(debtToPay!!, payment, note)
        debtToPay = null
      }
    )
  }

  if (debtToDelete != null) {
    AlertDialog(
      onDismissRequest = { debtToDelete = null },
      title = { Text("حذف سجل الدين") },
      text = { Text("هل تريد حذف سجل '${debtToDelete?.personName}' بمبلغ ${formatCurrency(debtToDelete?.amount ?: 0.0)}؟") },
      confirmButton = {
        Button(
          onClick = {
            debtToDelete?.let { onDeleteDebt(it) }
            debtToDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonDanger)
        ) {
          Text("حذف")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { debtToDelete = null }) {
          Text("إلغاء")
        }
      }
    )
  }
}

@Composable
fun DebtCard(
  debt: DebtEntity,
  onRecordPaymentClick: () -> Unit,
  onToggleSettledClick: () -> Unit,
  onDeleteClick: () -> Unit
) {
  val isOwedToMe = debt.type == DebtType.OWED_TO_ME
  val isOverdue = !debt.isSettled && isDateOverdue(debt.dueDate)
  var isExpanded by remember { mutableStateOf(false) }
  var isHistoryExpanded by remember { mutableStateOf(false) }
  val paymentHistory = remember(debt.paymentHistoryJson) { debt.getPaymentHistory() }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .animateContentSize()
      .clickable { isExpanded = !isExpanded }
      .testTag("debt_card_${debt.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 1.5.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isOwedToMe) EmeraldBg else CrimsonBg
          ) {
            Text(
              text = debt.type.labelAr,
              color = if (isOwedToMe) EmeraldSuccess else CrimsonDanger,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }

          // Defaulted Debt Flag
          if (debt.isDefaulted && !debt.isSettled) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xFFFEE2E2)
            ) {
              Text(
                text = "🚨 متعثر (+${debt.overdueDaysCount} يوم)",
                color = CrimsonDanger,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (debt.isSettled) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = EmeraldBg
            ) {
              Text(
                text = "مسدد بالكامل",
                color = EmeraldSuccess,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          } else {
            Text(
              text = if (isOverdue) "⚠️ متأخر: ${formatShortDate(debt.dueDate)}" else "📅 الاستحقاق: ${formatShortDate(debt.dueDate)}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal,
              color = if (isOverdue) CrimsonDanger else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Text(
            text = if (isExpanded) "▲ طي" else "▼ تفاصيل",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF64748B),
            fontSize = 11.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = debt.personName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          if (debt.phoneOrContact.isNotBlank()) {
            Text(
              text = "📞 ${debt.phoneOrContact}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = formatCurrency(debt.remainingAmount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (debt.isSettled) EmeraldSuccess else if (isOwedToMe) EmeraldSuccess else CrimsonDanger
          )
          Text(
            text = "المتبقي من ${formatCurrency(debt.amount)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      LinearProgressIndicator(
        progress = { debt.paymentProgress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = if (isOwedToMe) EmeraldSuccess else NavyPrimary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
      )

      // In-Place Expanded Breakdown
      if (isExpanded) {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC)
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "📋 البيانات التفصيلية للدين:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "المبلغ الإجمالي الأصلي:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = formatCurrency(debt.amount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = NavyDark)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "المبلغ المسدد حتى الآن:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = formatCurrency(debt.paidAmount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "المبلغ المتبقي واجب السداد:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
              Text(text = formatCurrency(debt.remainingAmount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = CrimsonDanger)
            }

            if (debt.phoneOrContact.isNotBlank()) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "رقم الهاتف / الاتصال:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                Text(text = debt.phoneOrContact, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
              }
            }

            if (debt.notes.isNotBlank()) {
              Column {
                Text(text = "📝 الغرض والملاحظات:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                Text(text = debt.notes, style = MaterialTheme.typography.bodySmall, color = NavyDark)
              }
            }
          }
        }
      }

      // Payment History Timeline Widget
      if (paymentHistory.isNotEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { isHistoryExpanded = !isHistoryExpanded },
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.History,
                  contentDescription = null,
                  tint = Color(0xFF64748B),
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "سجل الدفعات المسددة (${paymentHistory.size} دفعات)",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF334155)
                )
              }
              Icon(
                imageVector = if (isHistoryExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color(0xFF64748B),
                modifier = Modifier.size(18.dp)
              )
            }

            AnimatedVisibility(visible = isHistoryExpanded) {
              Column(modifier = Modifier.padding(top = 8.dp)) {
                paymentHistory.forEachIndexed { index, pItem ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column {
                      Text(
                        text = "دفعة #${index + 1}: ${formatCurrency(pItem.amount)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldSuccess
                      )
                      if (pItem.note.isNotBlank()) {
                        Text(
                          text = "📝 ${pItem.note}",
                          style = MaterialTheme.typography.bodySmall,
                          color = Color(0xFF64748B)
                        )
                      }
                    }
                    Text(
                      text = formatShortDate(pItem.date),
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF94A3B8)
                    )
                  }
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (!debt.isSettled) {
            Button(
              onClick = onRecordPaymentClick,
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
              ),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(32.dp)
            ) {
              Text(text = debt.type.actionTitle, style = MaterialTheme.typography.labelSmall)
            }
          }

          OutlinedButton(
            onClick = onToggleSettledClick,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier.height(32.dp)
          ) {
            Text(
              text = if (debt.isSettled) "إعادة كنشط" else "تم السداد بالكامل",
              style = MaterialTheme.typography.labelSmall
            )
          }
        }

        IconButton(
          onClick = onDeleteClick,
          modifier = Modifier.size(32.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "حذف",
            tint = CrimsonDanger,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

/**
 * Full-Screen Add Debt Page
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDebtDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, Double, Double, DebtType, Long, String, String) -> Unit
) {
  var personName by remember { mutableStateOf("") }
  var amountStr by remember { mutableStateOf("") }
  var paidAmountStr by remember { mutableStateOf("0") }
  var type by remember { mutableStateOf(DebtType.OWED_TO_ME) }
  var phone by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var daysAhead by remember { mutableStateOf(14) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        TopAppBar(
          title = {
            Text("إضافة سجل دين / مستحق مالي", fontWeight = FontWeight.Bold, fontSize = 18.sp)
          },
          navigationIcon = {
            IconButton(onClick = onDismiss) {
              Icon(Icons.Default.Close, contentDescription = "إلغاء")
            }
          },
          actions = {
            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val isValid = personName.isNotBlank() && amount > 0
            Button(
              onClick = {
                val paid = paidAmountStr.toDoubleOrNull() ?: 0.0
                if (isValid) {
                  val due = System.currentTimeMillis() + (daysAhead * 86400000L)
                  onConfirm(personName, amount, paid, type, due, phone, notes)
                }
              },
              enabled = isValid,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.padding(end = 8.dp).testTag("submit_add_debt_btn")
            ) {
              Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("حفظ الدين")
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
        // Section 1: Debt Type Selector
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
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (type == DebtType.OWED_TO_ME) EmeraldSuccess else Color.Transparent,
                modifier = Modifier
                  .weight(1f)
                  .clickable { type = DebtType.OWED_TO_ME }
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "مستحق لي (أموال لي لدى الآخرين)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (type == DebtType.OWED_TO_ME) Color.White else Color(0xFF64748B)
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (type == DebtType.OWED_BY_ME) CrimsonDanger else Color.Transparent,
                modifier = Modifier
                  .weight(1f)
                  .clickable { type = DebtType.OWED_BY_ME }
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "مستحق عليّ (ديون واجبة السداد)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (type == DebtType.OWED_BY_ME) Color.White else Color(0xFF64748B)
                  )
                }
              }
            }
          }
        }

        // Section 2: Person / Entity & Amount
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "1. بيانات الطرف والمبالغ المالية *",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              OutlinedTextField(
                value = personName,
                onValueChange = { personName = it },
                label = { Text("اسم الشخص أو الشركة / الجهة الدائنة/المدينة *") },
                placeholder = { Text("مثال: علي بلقاسم، شركة التوريدات...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_debt_person_input")
              )

              OutlinedTextField(
                value = amountStr,
                onValueChange = { amountStr = it },
                label = { Text("إجمالي مبلغ الدين بالدينار الجزائري (د.ج) *") },
                placeholder = { Text("مثال: 120000") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_debt_amount_input")
              )

              OutlinedTextField(
                value = paidAmountStr,
                onValueChange = { paidAmountStr = it },
                label = { Text("المبلغ المسدد مسبقاً (د.ج)") },
                placeholder = { Text("0 إذا لم يسدد منه شيء") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }

        // Section 3: Due Date
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "2. موعد السداد والاستحقاق",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              OutlinedTextField(
                value = "بعد $daysAhead يوماً (${formatShortDate(System.currentTimeMillis() + daysAhead * 86400000L)})",
                onValueChange = {},
                readOnly = true,
                label = { Text("تاريخ الاستحقاق المتوقع") },
                modifier = Modifier.fillMaxWidth()
              )

              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(7 to "أسبوع", 14 to "أسبوعان", 30 to "شهر", 60 to "شهران", 90 to "3 أشهر", 180 to "6 أشهر")) { (d, label) ->
                  FilterChip(
                    selected = daysAhead == d,
                    onClick = { daysAhead = d },
                    label = { Text(label, fontSize = 12.sp) }
                  )
                }
              }
            }
          }
        }

        // Section 4: Contact and Notes
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "3. معلومات التواصل والملاحظات",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
              )

              OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("رقم الهاتف أو وسيلة الاتصال") },
                placeholder = { Text("مثال: 0550123456") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("ملاحظات وتفاصيل الغرض من الدين") },
                placeholder = { Text("شراء بضاعة، قرض شخصي، مستحقات عقد...") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(40.dp))
        }
      }
    }
  }
}

@Composable
fun RecordPaymentDialog(
  debt: DebtEntity,
  onDismiss: () -> Unit,
  onConfirm: (Double, String) -> Unit
) {
  var paymentStr by remember { mutableStateOf("") }
  var noteStr by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(debt.type.actionTitle, fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = "الطرف: ${debt.personName}", fontWeight = FontWeight.Bold, color = NavyDark)
        Text(text = "المبلغ المتبقي: ${formatCurrency(debt.remainingAmount)}", color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)

        OutlinedTextField(
          value = paymentStr,
          onValueChange = { paymentStr = it },
          label = { Text("مبلغ الدفعة الحالية (د.ج) *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = noteStr,
          onValueChange = { noteStr = it },
          label = { Text("ملاحظة / وسيلة السداد (تحويل بنكي، نقداً...)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val p = paymentStr.toDoubleOrNull() ?: 0.0
          if (p > 0) {
            onConfirm(p, noteStr.trim())
          }
        },
        enabled = (paymentStr.toDoubleOrNull() ?: 0.0) > 0,
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
      ) {
        Text("تسجيل الدفعة وتوثيقها")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    }
  )
}
