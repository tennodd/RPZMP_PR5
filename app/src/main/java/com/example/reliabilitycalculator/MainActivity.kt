package com.example.reliabilitycalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ReliabilityCalculatorScreen()
            }
        }
    }
}

@Composable
fun ReliabilityCalculatorScreen() {
    var selectedTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Practical Work No. 5",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Reliability Calculator",
            style = MaterialTheme.typography.titleMedium,
            color = Color.Gray
        )

        HorizontalDivider()

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Part 1: Circuit Comparison") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Part 2: Damage Calculation") }
            )
        }

        when (selectedTab) {
            0 -> CircuitComparisonTab()
            1 -> DamageCalculationTab()
        }
    }
}

@Composable
fun CircuitComparisonTab() {
    // Use control example data
    val elements = ReliabilityCalculator.getControlExampleSingleCircuit()
    val sectionalSwitch = ReliabilityCalculator.getSectionalSwitch()

    val singleCircuitResult = ReliabilityCalculator.calculateSingleCircuit(elements)
    val doubleCircuitResult = ReliabilityCalculator.calculateDoubleCircuit(
        singleCircuitResult,
        singleCircuitResult,  // identical circuits
        sectionalSwitch
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            "Control Example: Compare Single-Circuit vs Double-Circuit",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("System Configuration", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                elements.forEach { element ->
                    Text(
                        "• ${element.name}${if (element.length > 1) " (${element.length} km)" else ""}",
                        fontSize = 14.sp
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Single-Circuit System Results", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))

                ResultRow("Failure Rate", "ω = %.3f year⁻¹".format(Locale.US, singleCircuitResult.omegaOc))
                ResultRow("Avg Recovery Time", "t_в = %.1f hours".format(Locale.US, singleCircuitResult.tVOc))
                ResultRow("Emergency Downtime", "k_a = %.2e".format(Locale.US, singleCircuitResult.kaOc))
                ResultRow("Planned Downtime", "k_п = %.2e".format(Locale.US, singleCircuitResult.kpOc))

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text("Expected values:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1976D2))
                ResultRow("ω", "0.295 year⁻¹", color = Color.Gray)
                ResultRow("t_в", "10.7 hours", color = Color.Gray)
                ResultRow("k_a", "3.6×10⁻⁴", color = Color.Gray)
                ResultRow("k_п", "58.9×10⁻⁴", color = Color.Gray)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Double-Circuit System Results", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))

                ResultRow("Failure Rate (circuits only)", "ω_дк = %.2e year⁻¹".format(Locale.US, doubleCircuitResult.omegaDk))
                ResultRow("Avg Recovery Time", "t_в.дк = %.2f hours".format(Locale.US, doubleCircuitResult.tVDk))
                ResultRow("Sectional Switch ω", "ω_св = %.3f year⁻¹".format(Locale.US, doubleCircuitResult.omegaSw))
                ResultRow("Total Failure Rate", "ω_дс = %.4f year⁻¹".format(Locale.US, doubleCircuitResult.omegaDs))
                ResultRow("Emergency Downtime", "k_a.дс = %.2e".format(Locale.US, doubleCircuitResult.kaDs))

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text("Expected values:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF388E3C))
                ResultRow("ω_дк", "36.9×10⁻⁴ year⁻¹", color = Color.Gray)
                ResultRow("ω_дс", "0.0237 year⁻¹", color = Color.Gray)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Reliability Improvement", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))

                val improvementRatio = singleCircuitResult.omegaOc / doubleCircuitResult.omegaDs
                Text(
                    "Double-circuit system is %.1fx more reliable than single-circuit".format(Locale.US, improvementRatio),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFC2185B)
                )
            }
        }
    }
}

@Composable
fun DamageCalculationTab() {
    // Control example values
    var Pm by remember { mutableStateOf("5120.0") }  // kW
    var Tm by remember { mutableStateOf("6451.0") }  // hours
    var omega by remember { mutableStateOf("0.01") }  // year⁻¹
    var tV by remember { mutableStateOf("0.045") }  // years (45×10⁻³ року)
    var kp by remember { mutableStateOf("0.004") }  // k_п coefficient (4×10⁻³)
    var specificDamageEmergency by remember { mutableStateOf("23.6") }  // uah/kWh·year
    var specificDamagePlanned by remember { mutableStateOf("17.6") }  // uah/kWh·year

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            "Control Example: Single-Transformer Substation Damage",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Input Parameters", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))

                InputField("Max Power P_м (kW)", Pm) { Pm = it }
                InputField("Max Time T_м (hours)", Tm) { Tm = it }
                InputField("Failure Rate ω (year⁻¹)", omega) { omega = it }
                InputField("Recovery Time t_в (years)", tV) { tV = it }
                InputField("Planned Downtime k_п", kp) { kp = it }
                InputField("Specific Damage Emergency (грн/kWh·year)", specificDamageEmergency) {
                    specificDamageEmergency = it
                }
                InputField("Specific Damage Planned (грн/kWh·year)", specificDamagePlanned) {
                    specificDamagePlanned = it
                }
            }
        }

        Button(
            onClick = { /* Trigger recalculation */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        val PmVal = Pm.toDoubleOrNull() ?: 0.0
        val TmVal = Tm.toDoubleOrNull() ?: 0.0
        val omegaVal = omega.toDoubleOrNull() ?: 0.0
        val tVVal = tV.toDoubleOrNull() ?: 0.0
        val kpVal = kp.toDoubleOrNull() ?: 0.0
        val sdEmergency = specificDamageEmergency.toDoubleOrNull() ?: 0.0
        val sdPlanned = specificDamagePlanned.toDoubleOrNull() ?: 0.0

        // Calculate coefficients
        // k_a = ω × t_в (where t_в is in years)
        val ka = omegaVal * tVVal

        val damageResult = ReliabilityCalculator.calculateDamage(
            ka, kpVal, PmVal, TmVal, sdEmergency, sdPlanned
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Calculation Results", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))

                ResultRow("Emergency Downtime k_a", "%.2e".format(Locale.US, damageResult.ka))
                ResultRow("Planned Downtime k_п", "%.2e".format(Locale.US, damageResult.kp))

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                ResultRow(
                    "Emergency Underdelivery",
                    "M(W_вел.а) = %.0f kWh·year".format(Locale.US, damageResult.emergencyUnderdelivery),
                    bold = true
                )
                ResultRow(
                    "Planned Underdelivery",
                    "M(W_вел.п) = %.0f kWh·year".format(Locale.US, damageResult.plannedUnderdelivery),
                    bold = true
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                ResultRow(
                    "Total Damage",
                    "M(З_пер) = %.0f грн".format(Locale.US, damageResult.totalDamage),
                    bold = true,
                    color = Color(0xFFD32F2F)
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text("Expected values:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1976D2))
                ResultRow("M(W_вел.а)", "14900 kWh·year", color = Color.Gray)
                ResultRow("M(W_вел.п)", "132400 kWh·year", color = Color.Gray)
                ResultRow("M(З_пер)", "2682000 грн", color = Color.Gray)
            }
        }
    }
}

@Composable
fun ResultRow(
    label: String,
    value: String,
    bold: Boolean = false,
    color: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = color
        )
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = color
        )
    }
}

@Composable
fun InputField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontSize = 12.sp) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        singleLine = true
    )
}
