package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.GulfContentData
import com.example.strings.AppStrings
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

private fun sanitizeDecimalInput(raw: String): String {
    val filtered = buildString {
        var seenDot = false
        for (ch in raw) {
            when {
                ch.isDigit() -> append(ch)
                ch == '.' && !seenDot -> {
                    seenDot = true
                    append(ch)
                }
            }
        }
    }
    return filtered.take(10)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryCalculatorScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    var selectedCountryId by rememberSaveable { mutableStateOf("uae") }
    val selectedCountry = GulfContentData.countries.firstOrNull { it.id == selectedCountryId }
        ?: GulfContentData.countries.first()

    var salaryText by rememberSaveable(selectedCountryId) {
        mutableStateOf(
            when (selectedCountry.currencyCode) {
                "OMR", "KWD", "BHD" -> "180"
                else -> "1800"
            }
        )
    }
    var exchangeRateText by rememberSaveable(selectedCountryId) {
        mutableStateOf(selectedCountry.defaultInrRate.toString())
    }
    var expensesText by rememberSaveable(selectedCountryId) {
        mutableStateOf(
            when (selectedCountry.currencyCode) {
                "OMR", "KWD", "BHD" -> "35"
                else -> "350"
            }
        )
    }

    val salaryVal = max(0.0, salaryText.toDoubleOrNull() ?: 0.0).coerceAtMost(1_000_000.0)
    val rateVal = max(0.0, exchangeRateText.toDoubleOrNull() ?: selectedCountry.defaultInrRate).coerceAtMost(10_000.0)
    val expenseVal = max(0.0, expensesText.toDoubleOrNull() ?: 0.0).coerceAtMost(1_000_000.0)

    val grossInr = (salaryVal * rateVal).roundToLong()
    val netForeign = max(0.0, salaryVal - expenseVal)
    val netMonthlyInr = (netForeign * rateVal).roundToLong()
    val yearlySavingsInr = netMonthlyInr * 12L

    val inrFormat = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("en").setRegion("IN").build())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = AppStrings.featSalaryTitle.get(language),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = AppStrings.back.get(language)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = AppStrings.calcCountry.get(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GulfContentData.countries, key = { it.id }) { c ->
                            FilterChip(
                                selected = c.id == selectedCountryId,
                                onClick = { selectedCountryId = c.id },
                                label = { Text("${c.flagEmoji} ${c.currencyCode}") },
                                modifier = Modifier.testTag("calc_country_${c.id}")
                            )
                        }
                    }
                }

                // Result Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = AppStrings.calcNetSavingsInr.get(language),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹${inrFormat.format(netMonthlyInr)}",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("calc_net_inr_text")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = AppStrings.calcGrossInr.get(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "₹${inrFormat.format(grossInr)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = AppStrings.calcYearlySavings.get(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "₹${inrFormat.format(yearlySavingsInr)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // Inputs
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = salaryText,
                                onValueChange = { salaryText = sanitizeDecimalInput(it) },
                                label = { Text("${AppStrings.calcMonthlySalary.get(language)} (${selectedCountry.currencyCode})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calc_salary_input")
                            )
                            OutlinedTextField(
                                value = expensesText,
                                onValueChange = { expensesText = sanitizeDecimalInput(it) },
                                label = { Text("${AppStrings.calcMonthlyExpenses.get(language)} (${selectedCountry.currencyCode})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calc_expense_input")
                            )
                            OutlinedTextField(
                                value = exchangeRateText,
                                onValueChange = { exchangeRateText = sanitizeDecimalInput(it) },
                                label = { Text("${AppStrings.calcExchangeRate.get(language)} (${selectedCountry.currencyCode})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
