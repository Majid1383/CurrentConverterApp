package com.example.currencyconverterapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.currencyconverterapp.ui.theme.CurrencyConverterAppTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material3.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CurrencyConverterAppTheme {
                Scaffold { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        LumpSumEstimatorOfflineOptimized()
                    }
                }
            }
        }
    }

    @Composable
    fun LumpSumEstimatorOfflineOptimized() {
        // State
        var input by remember { mutableStateOf("") }                 // raw SAR input string
        var rateInput by remember { mutableStateOf("") }            // user-entered rate (numpad)
        val defaultRate = 23.57                                     // fixed offline fallback rate

        // parse and compute
        val sarValue = input.toDoubleOrNull() ?: 0.0
        // prefer user-entered rate if valid, else fall back
        val parsedRate = rateInput.toDoubleOrNull() ?: defaultRate
        val converted = sarValue * parsedRate

        // Formatters (India locale - shows commas)
        val inrFormatter = remember {
            NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
                maximumFractionDigits = 2
                minimumFractionDigits = 2
            }
        }
        val sarFormatter = remember {
            NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
                maximumFractionDigits = 2
                minimumFractionDigits = 0
            }
        }

        val focusManager = LocalFocusManager.current

        // Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "Rupees Converter",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                fontSize = 22.sp
            )

            // NEW: Rate input row (numpad)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Current price (₹ per 1 SAR)",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Enter current rate (numpad)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(5.dp))

                    // Numpad-style rate input
                    TextField(
                        value = rateInput,
                        onValueChange = { new ->
                            // allow digits and at most one dot, up to 4 decimal places
                            if (new.isEmpty() || new.matches(Regex("^\\d{0,7}(?:\\.\\d{0,4})?\$"))) {
                                rateInput = new
                            }
                        },
                        singleLine = true,
                        placeholder = { Text(text = defaultRate.toString(), fontSize = 16.sp) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier
                            .widthIn(min = 140.dp, max = 180.dp)
                            .height(56.dp)
                    )
                }
            }

            // Input Card for SAR amount (accessibility and contrast)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "Riyal (SAR)",
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Enter amount in SAR",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Big input box
                        TextField(
                            value = input,
                            onValueChange = { new ->
                                // allow digits and at most one dot, max 2 decimals
                                if (new.isEmpty() || new.matches(Regex("^\\d{0,12}(?:\\.\\d{0,2})?\$"))) {
                                    input = new
                                }
                            },
                            singleLine = true,
                            placeholder = { Text(text = "0.00", fontSize = 20.sp) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier
                                .widthIn(min = 150.dp, max = 220.dp)
                                .height(56.dp)
                        )
                    }

                    // Optional big estimate button (keeps affordance for older users)
                    Button(
                        onClick = { focusManager.clearFocus() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Check", fontSize = 18.sp)
                    }
                }
            }

            // Result / Highlighted INR card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .shadow(6.dp, RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "Indian Rupees",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Big, highly-visible converted amount with commas
                    Text(
                        text = "₹ ${inrFormatter.format(converted)}",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        fontSize = 42.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    // Helpful subtitle
                    Text(
                        text = if (sarValue > 0.0)
                            "${sarFormatter.format(sarValue)} SAR × ${NumberFormat.getNumberInstance().apply {
                                maximumFractionDigits = 4
                                minimumFractionDigits = 0
                            }.format(parsedRate)}"
                        else
                            "Enter a SAR amount to estimate",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }

            // Breakdown card with clear rows (SAR, Rate, Fees (if any), Total)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp
                    )

                    // Row: Entered SAR
                    BreakdownRow(
                        label = "You entered",
                        value = "${sarFormatter.format(sarValue)} SAR"
                    )

                    // Row: Rate
                    BreakdownRow(
                        label = "Rate used", value = "1 SAR = ₹ ${
                            NumberFormat.getNumberInstance().apply {
                                maximumFractionDigits = 4
                                minimumFractionDigits = 2
                            }.format(parsedRate)
                        }"
                    )

                    // Row: Converted total
                    val formattedTotal = inrFormatter.format(converted)
                    BreakdownRow(
                        label = "Total (INR)",
                        value = "₹ $formattedTotal",
                        isEmphasized = true
                    )

                    // Helpful small hint for older users
                    Text(
                        text = "Tip: This is an offline estimate using a rate you provide or the fixed rate of $defaultRate. For exact bank rates, check official source when online.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f)) // push content up for comfortable reach
        }
    }


    @Composable
    private fun BreakdownRow(label: String, value: String, isEmphasized: Boolean = false) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = if (isEmphasized) MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold) else MaterialTheme.typography.bodyMedium,
                fontSize = if (isEmphasized) 18.sp else 16.sp
            )
            Text(
                text = value,
                style = if (isEmphasized) MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold) else MaterialTheme.typography.bodyMedium,
                fontSize = if (isEmphasized) 18.sp else 16.sp
            )
        }
    }
}



