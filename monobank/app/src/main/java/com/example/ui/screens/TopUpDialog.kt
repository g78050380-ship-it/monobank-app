package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MonoCard
import com.example.viewmodel.MonoViewModel

@Composable
fun TopUpDialog(
    card: MonoCard,
    onDismiss: () -> Unit,
    onConfirmTopUp: (Double) -> Unit
) {
    var customAmount by remember { mutableStateOf("1000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Поповнити картку",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                Text(
                    text = "Картка: ${card.name} (${card.maskedNumber})",
                    fontSize = 13.sp,
                    color = Color(0xFF8E93A0)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Quick amount chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("500", "1000", "5000").forEach { preset ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (customAmount == preset) Color(0xFF1E2A58) else Color(0xFFF3F4F6))
                                .clickable { customAmount = preset }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+$preset ₴",
                                color = if (customAmount == preset) Color.White else Color(0xFF1E222B),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = customAmount,
                    onValueChange = { customAmount = it.filter { char -> char.isDigit() } },
                    label = { Text("Сума поповнення") },
                    trailingIcon = { Text("₴", fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = customAmount.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        onConfirmTopUp(amount)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2A58))
            ) {
                Text("Поповнити")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Скасувати")
            }
        }
    )
}
