package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TransactionItem
import com.example.ui.theme.*
import com.example.viewmodel.MonoViewModel

@Composable
fun ReceiptDetailsScreen(
    transaction: TransactionItem,
    onBack: () -> Unit,
    onRepeatPayment: (TransactionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var showReceiptDialog by remember { mutableStateOf(false) }
    var showEditTagDialog by remember { mutableStateOf(false) }
    var currentTag by remember { mutableStateOf(transaction.note) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF14161D))
            .verticalScroll(rememberScrollState())
    ) {
        // Patterned Header Area (matching Screenshot 6)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF38437D),
                            Color(0xFF283262),
                            Color(0xFF1B2245)
                        )
                    )
                )
        ) {
            // Card outline patterns in the background
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cardColor = Color(0x18FFFFFF)
                
                for (i in 0..6) {
                    drawRoundRect(
                        color = cardColor,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.15f * i - 20f, h * 0.2f),
                        size = androidx.compose.ui.geometry.Size(60.dp.toPx(), 40.dp.toPx()),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                    )
                }
            }

            // Top Bar: Back Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            // Floating Circular Category Icon (Card transfer icon)
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .align(Alignment.BottomCenter)
                    .offset(y = 30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3B487A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CreditCard,
                    contentDescription = "Card",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Main Transaction Details Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Recipient card number or title (e.g. "538545258554")
            Text(
                text = transaction.recipientCardOrIban,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Category Pill (e.g. "Переказ на картку ✏️")
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF2A3462))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = transaction.subtitle,
                    color = Color(0xFFB0BCE8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit",
                    tint = Color(0xFFB0BCE8),
                    modifier = Modifier.size(13.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Formatted Date & Time (e.g. "23 липня 2026, 17:20")
            Text(
                text = transaction.formattedDate,
                color = Color(0xFF8E95A5),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Large Amount (e.g. "-500.00 ₴")
            val isPositive = transaction.amount > 0
            val amountStr = if (isPositive) {
                "+${MonoViewModel.formatCurrency(transaction.amount)}"
            } else {
                "-${MonoViewModel.formatCurrency(-transaction.amount)}"
            }

            Text(
                text = amountStr,
                color = if (isPositive) MonoIncomeGreen else Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Action List Section 1: "Опис та #теги"
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2129)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEditTagDialog = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = "Description",
                        tint = Color(0xFF8E95A5),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = if (currentTag.isNotBlank()) currentTag else "Опис та #теги",
                        color = if (currentTag.isNotBlank()) Color.White else Color(0xFF8E95A5),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action List Section 2: "Залишок"
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2129)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF38437D)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Залишок",
                            color = Color(0xFF8E95A5),
                            fontSize = 12.sp
                        )
                        Text(
                            text = MonoViewModel.formatCurrency(transaction.balanceAfter),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons List (matching Screenshot 6 items)
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                DetailActionRow(
                    icon = Icons.Outlined.Refresh,
                    title = "Повторити платіж",
                    onClick = { onRepeatPayment(transaction) }
                )

                DetailDivider()

                DetailActionRow(
                    icon = Icons.Outlined.CreditCard,
                    title = "Зберегти картку",
                    onClick = {}
                )

                DetailDivider()

                DetailActionRow(
                    icon = Icons.Outlined.ReceiptLong,
                    title = "Подивитися квитанцію",
                    onClick = { showReceiptDialog = true }
                )

                DetailDivider()

                DetailActionRow(
                    icon = Icons.Outlined.PersonAddAlt,
                    title = "Запросити до monobank",
                    onClick = {}
                )

                DetailDivider()

                DetailActionRow(
                    icon = Icons.Outlined.Schedule,
                    title = "Створити автоплатіж",
                    onClick = {}
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Receipt Sheet Dialog
    if (showReceiptDialog) {
        AlertDialog(
            onDismissRequest = { showReceiptDialog = false },
            confirmButton = {
                TextButton(onClick = { showReceiptDialog = false }) {
                    Text("Закрити", color = Color(0xFF3B487A))
                }
            },
            title = {
                Text(
                    text = "Електронна квитанція monobank",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("АТ «УНІВЕРСАЛ БАНК» (monobank)")
                    Text("Дата: ${transaction.formattedDate}")
                    Text("Сума: ${MonoViewModel.formatCurrency(transaction.amount)}")
                    Text("Одержувач: ${transaction.recipientCardOrIban}")
                    Text("Код авторизації: 839201")
                    Text("Статус: Успішно проведено")
                }
            }
        )
    }

    // Edit Tag Dialog
    if (showEditTagDialog) {
        var tempTag by remember { mutableStateOf(currentTag) }
        AlertDialog(
            onDismissRequest = { showEditTagDialog = false },
            title = { Text("Опис та #теги") },
            text = {
                OutlinedTextField(
                    value = tempTag,
                    onValueChange = { tempTag = it },
                    label = { Text("Коментар до платежу") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    currentTag = tempTag
                    showEditTagDialog = false
                }) {
                    Text("Зберегти")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditTagDialog = false }) {
                    Text("Скасувати")
                }
            }
        )
    }
}

@Composable
private fun DetailActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color(0xFF8E95A5),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(
        color = Color(0xFF222631),
        thickness = 0.8.dp,
        modifier = Modifier.padding(start = 38.dp)
    )
}
