package com.example.ui.screens

import androidx.compose.animation.core.Animatable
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MonoCard
import com.example.model.TransactionItem
import com.example.ui.components.TransactionRowItem
import com.example.viewmodel.MonoViewModel

@Composable
fun FullHistoryScreen(
    currentCard: MonoCard,
    transactions: List<TransactionItem>,
    onClose: () -> Unit,
    onTransactionClick: (TransactionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .graphicsLayer {
                translationY = offsetY
            }
            .draggable(
                state = rememberDraggableState { delta ->
                    if (delta > 0 || offsetY > 0) {
                        offsetY = (offsetY + delta).coerceAtLeast(0f)
                        if (offsetY > 200f) {
                            onClose()
                        }
                    }
                },
                orientation = Orientation.Vertical,
                onDragStopped = {
                    if (offsetY <= 200f) {
                        offsetY = 0f
                    }
                }
            )
            .statusBarsPadding()
    ) {
        // Drag Indicator bar at top for swipe down
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFD5D8E0))
            )
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = Color(0xFF1E222B)
                )
            }

            // Center: Mini Card icon + Balance
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(width = 28.dp, height = 17.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF15181E)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 8.dp, height = 5.dp)
                            .background(Color(0xFFFFD54F), RoundedCornerShape(1.dp))
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = MonoViewModel.formatCurrency(currentCard.balance, currentCard.currency),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E222B)
                )
            }

            IconButton(onClick = { isSearchActive = !isSearchActive }) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF1E222B)
                )
            }
        }

        // Search Input if active
        if (isSearchActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Пошук по операціях...", color = Color(0xFF8E93A0)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF3F4F6),
                        unfocusedContainerColor = Color(0xFFF3F4F6),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Grouped Transactions
        val filteredList = if (searchQuery.isBlank()) {
            transactions
        } else {
            transactions.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true) ||
                it.recipientCardOrIban.contains(searchQuery) ||
                it.amount.toString().contains(searchQuery)
            }
        }

        // Group by Date
        val grouped = filteredList.groupBy { it.formattedDate.split(",")[0].trim() }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            grouped.forEach { (date, itemsForDate) ->
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = date,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF8E93A0)
                        )
                    }
                }

                items(itemsForDate, key = { it.id }) { tx ->
                    TransactionRowItem(
                        transaction = tx,
                        onClick = { onTransactionClick(tx) }
                    )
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
