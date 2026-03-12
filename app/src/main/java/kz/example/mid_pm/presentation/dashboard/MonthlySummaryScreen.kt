package kz.example.mid_pm.presentation.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.North
import androidx.compose.material.icons.filled.South
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import kz.example.mid_pm.ui.theme.ExpenseRed
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlySummaryScreen(
    uiState: DashboardUiState,
    monthLabel: String,
    onNavigateBack: () -> Unit
) {
    val fmt = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-KZ")).apply { maximumFractionDigits = 0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Сводка: $monthLabel", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { pv ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pv),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Итоговая карточка ──
            item {
                SummaryTotalsCard(uiState = uiState, fmt = fmt)
            }

            // ── Статистика ──
            item {
                SummaryStatsRow(uiState = uiState, fmt = fmt)
            }

            // ── Заголовок разбивки ──
            if (uiState.allExpenseCategories.isNotEmpty()) {
                item {
                    Text(
                        text = "Расходы по категориям",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(uiState.allExpenseCategories, key = { it.category.id }) { summary ->
                    CategoryBreakdownRow(summary = summary, fmt = fmt)
                }
            } else {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Расходов за этот месяц нет",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryTotalsCard(uiState: DashboardUiState, fmt: NumberFormat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(20.dp)
        ) {
            Text(
                "Баланс месяца",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${if (uiState.balance >= 0) "+" else ""}${fmt.format(uiState.balance)} ₸",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Доходы
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.North, null, tint = Color(0xFFB7F0D4), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text("Доходы", color = Color.White.copy(0.7f), style = MaterialTheme.typography.labelSmall)
                        Text("+${fmt.format(uiState.totalIncome)} ₸", color = Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                // Расходы
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.South, null, tint = Color(0xFFFFCDD2), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text("Расходы", color = Color.White.copy(0.7f), style = MaterialTheme.typography.labelSmall)
                        Text("−${fmt.format(uiState.totalExpense)} ₸", color = Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatsRow(uiState: DashboardUiState, fmt: NumberFormat) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            label = "Транзакций",
            value = "${uiState.totalTransactionCount}",
            color = MaterialTheme.colorScheme.primaryContainer
        )
        StatCard(
            modifier = Modifier.weight(1f),
            label = "Категорий",
            value = "${uiState.allExpenseCategories.size}",
            color = MaterialTheme.colorScheme.secondaryContainer
        )
        StatCard(
            modifier = Modifier.weight(1f),
            label = "В среднем/день",
            value = "${fmt.format(uiState.avgDailyExpense)} ₸",
            color = MaterialTheme.colorScheme.tertiaryContainer
        )
    }
}

@Composable
private fun StatCard(modifier: Modifier, label: String, value: String, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CategoryBreakdownRow(summary: CategorySummary, fmt: NumberFormat) {
    val catColor = try {
        Color(summary.category.colorHex.toColorInt())
    } catch (_: Exception) { MaterialTheme.colorScheme.primary }

    val isOverLimit = (summary.limitPercentage ?: 0f) > 100f

    val animProgress by animateFloatAsState(
        targetValue = (summary.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "cat_progress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOverLimit)
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Цветовой кружок
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(catColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(catColor)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            summary.category.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isOverLimit) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = "Превышен лимит",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        "${summary.transactionCount} тр. · ${"%.1f".format(summary.percentage)}% расходов",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "−${fmt.format(summary.total)} ₸",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isOverLimit) MaterialTheme.colorScheme.error else ExpenseRed
                    )
                    if (summary.category.monthlyLimit != null) {
                        Text(
                            "лимит ${fmt.format(summary.category.monthlyLimit)} ₸",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            // Прогресс-бар: % от всех расходов
            LinearProgressIndicator(
                progress = { animProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isOverLimit) MaterialTheme.colorScheme.error else catColor,
                trackColor = catColor.copy(alpha = 0.15f)
            )
            // Прогресс лимита (если задан)
            if (summary.limitPercentage != null) {
                Spacer(Modifier.height(4.dp))
                val limitAnim by animateFloatAsState(
                    targetValue = (summary.limitPercentage / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(700),
                    label = "limit_progress"
                )
                LinearProgressIndicator(
                    progress = { limitAnim },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = if (isOverLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
                Text(
                    "${"%.0f".format(summary.limitPercentage)}% лимита использовано",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOverLimit) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}









