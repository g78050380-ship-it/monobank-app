package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TransactionItem
import com.example.ui.theme.*
import com.example.viewmodel.MonoViewModel

@Composable
fun MonoTransactionSheet(
    transactions: List<TransactionItem>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onViewAllClick: () -> Unit,
    onTransactionClick: (TransactionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    // Take only the top 4 most recent transactions for the Home screen
    val recentTransactions = remember(transactions) {
        transactions.take(4)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(Color.White)
            .draggable(
                state = rememberDraggableState { delta ->
                    if (delta > 0 || dragOffsetY > 0) {
                        dragOffsetY = (dragOffsetY + delta).coerceIn(0f, 150f)
                        if (dragOffsetY > 100f && !isRefreshing) {
                            onRefresh()
                            dragOffsetY = 0f
                        }
                    }
                },
                orientation = Orientation.Vertical,
                onDragStopped = { dragOffsetY = 0f }
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Drag Handle Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFFD5D8E0))
                )
            }

            // Pull to refresh spinner indicator
            if (isRefreshing || dragOffsetY > 30f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color(0xFF1E2A54)
                    )
                }
            }

            // Sheet Header: "Інформація" and "Усі >"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Інформація",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B1E28)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onViewAllClick() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Усі",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8E93A0)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowRight,
                        contentDescription = "All",
                        tint = Color(0xFF8E93A0),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // Exactly 4 transactions list
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                recentTransactions.forEachIndexed { index, tx ->
                    TransactionRowItem(
                        transaction = tx,
                        onClick = { onTransactionClick(tx) }
                    )
                    if (index < recentTransactions.size - 1) {
                        HorizontalDivider(
                            color = Color(0xFFF3F4F8),
                            thickness = 0.8.dp,
                            modifier = Modifier.padding(start = 74.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRowItem(
    transaction: TransactionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar circle
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(transaction.avatarBgColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = transaction.avatarInitials,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Title and Subtitle
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = transaction.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E222B),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = transaction.subtitle,
                fontSize = 11.5.sp,
                color = Color(0xFF8E93A0),
                maxLines = 1
            )
        }

        // Amount on right
        val isPositive = transaction.amount > 0
        val amountStr = if (isPositive) {
            "+${MonoViewModel.formatCurrency(transaction.amount)}"
        } else {
            "-${MonoViewModel.formatCurrency(-transaction.amount)}"
        }

        Text(
            text = amountStr,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (isPositive) MonoIncomeGreen else Color(0xFF1E222B)
        )
    }
}
