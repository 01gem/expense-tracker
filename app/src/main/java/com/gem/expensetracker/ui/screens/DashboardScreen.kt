package com.gem.expensetracker.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gem.expensetracker.ui.components.EmptyState
import com.gem.expensetracker.ui.components.GlowingLineChart
import com.gem.expensetracker.ui.components.MonthGrid
import com.gem.expensetracker.util.CurrencyUtils
import com.gem.expensetracker.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val PH_ZONE: ZoneId = ZoneId.of("Asia/Manila")
private val YEAR_MONTH_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM")

@Composable
fun DashboardScreen(
    viewModel: ExpenseViewModel,
    modifier: Modifier = Modifier,
    onMonthClick: (String) -> Unit = {}
) {
    val yearTotal by viewModel.yearTotal.collectAsStateWithLifecycle()
    val monthlyTotals by viewModel.monthlyTotals.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()

    val currentMonth = remember { LocalDate.now(PH_ZONE).format(YEAR_MONTH_FORMAT) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Year Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.selectYear((selectedYear.toInt() - 1).toString()) }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Year")
            }
            Text(
                text = selectedYear,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            IconButton(onClick = { viewModel.selectYear((selectedYear.toInt() + 1).toString()) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next Year")
            }
        }

        // Yearly Total Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "NET SPENDING - THIS YEAR",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                AnimatedYearTotal(yearTotal = yearTotal)
            }
        }

        // Monthly Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            GlowingLineChart(
                monthlyTotals = monthlyTotals,
                year = selectedYear,
                currentMonth = currentMonth,
                onMonthClick = onMonthClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
        }

        // Month Grid Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            MonthGrid(
                monthlyTotals = monthlyTotals,
                year = selectedYear,
                currentMonth = currentMonth,
                onMonthClick = onMonthClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )
        }

        // Empty State if no data
        if (monthlyTotals.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                EmptyState(
                    icon = Icons.Outlined.Info,
                    message = "No expenses logged yet",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp)
                )
            }
        }
    }
}

/**
 * Owns the count-up animation so that only this Row recomposes on each animation frame,
 * instead of the whole dashboard (chart, month grid, cards).
 */
@Composable
private fun AnimatedYearTotal(yearTotal: Double) {
    val animatedCents by animateIntAsState(
        targetValue = (yearTotal * 100).roundToInt(),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "yearTotal"
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = CurrencyUtils.formatPeso(animatedCents / 100.0),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Accent Indicator
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 40.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(2.dp)
                )
        )
    }
}
