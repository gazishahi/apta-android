package com.gazi.apta.ui.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gazi.apta.models.CalculationMethod
import com.gazi.apta.models.suggestedCalculationMethod

@Composable
fun OnboardingMethodPage(
    selectedMethod: CalculationMethod,
    onMethodSelected: (CalculationMethod) -> Unit
) {
    val suggested = suggestedCalculationMethod()
    var showAll by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.weight(1f))

        Text(
            text = "Calculation Method",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Based on your region, we suggest ${suggested.displayName}. You can change this anytime in settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Spacer(Modifier.height(32.dp))

        if (showAll) {
            LazyColumn {
                items(CalculationMethod.entries) { method ->
                    MethodRow(
                        label = method.displayName,
                        selected = method == selectedMethod,
                        onClick = { onMethodSelected(method) }
                    )
                }
            }
        } else {
            MethodRow(
                label = selectedMethod.displayName,
                selected = true,
                onClick = {}
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Show all methods",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier
                    .clickable { showAll = true }
                    .padding(vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun MethodRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Color.White)
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
        }
    }
    HorizontalDivider(color = Color.DarkGray)
}
