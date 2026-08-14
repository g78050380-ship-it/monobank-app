package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.model.MonoCard
import com.example.model.TransactionItem
import com.example.viewmodel.MonoViewModel
import kotlin.math.absoluteValue

@Composable
fun MonoCardSection(
    cards: List<MonoCard>,
    currentIndex: Int,
    isBalanceHidden: Boolean,
    latestTransaction: TransactionItem?,
    onToggleBalance: () -> Unit,
    onAllCardsClick: () -> Unit,
    onSelectCard: (Int) -> Unit,
    onCardClick: () -> Unit = {},
    onLatestTransactionClick: (TransactionItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentCard = cards.getOrElse(currentIndex) { cards.first() }

    val pagerState = rememberPagerState(
        initialPage = currentIndex,
        pageCount = { cards.size }
    )

    // Sync pager state with index
    LaunchedEffect(currentIndex) {
        if (pagerState.currentPage != currentIndex) {
            pagerState.animateScrollToPage(currentIndex)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        onSelectCard(pagerState.currentPage)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Center: ⬇️ Circle and Ukrainian Flag 🇺🇦
        Row(
            modifier = Modifier
                .padding(top = 2.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E2850))
                    .clickable { onAllCardsClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Menu",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Ukrainian Flag
            Box(
                modifier = Modifier
                    .size(width = 24.dp, height = 16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(2.dp))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(Color(0xFF005BBB))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(Color(0xFFFFD500))
                    )
                }
            }
        }

        // Tap to toggle balance visibility or view balance clearly
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onToggleBalance() }
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (isBalanceHidden) "•••••• ₴" else MonoViewModel.formatCurrency(currentCard.balance, currentCard.currency),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Icon(
                imageVector = if (isBalanceHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = if (isBalanceHidden) "Show balance" else "Hide balance",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 3D Horizontal Pager for Cards
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(158.dp)
        ) { page ->
            val card = cards[page]

            // Calculate 3D perspective offset
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue

            val rotationY = lerp(
                start = 0f,
                stop = if (page > pagerState.currentPage) -25f else 25f,
                fraction = pageOffset.coerceIn(0f, 1f)
            )
            val scale = lerp(start = 1f, stop = 0.88f, fraction = pageOffset.coerceIn(0f, 1f))
            val alpha = lerp(start = 1f, stop = 0.65f, fraction = pageOffset.coerceIn(0f, 1f))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        this.rotationY = rotationY
                        this.rotationX = 14f // Base 3D perspective tilt
                        this.scaleX = scale
                        this.scaleY = scale
                        this.alpha = alpha
                        cameraDistance = 14f * density
                    }
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(16.dp),
                        spotColor = Color(0xEE000000),
                        ambientColor = Color(0xBB000000)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        when (card.id) {
                            "white_8821" -> Brush.linearGradient(
                                listOf(Color(0xFFFFFFFF), Color(0xFFE8EDF5), Color(0xFFD3DCED))
                            )
                            "usd_1942" -> Brush.linearGradient(
                                listOf(Color(0xFF00796B), Color(0xFF004D40), Color(0xFF00251A))
                            )
                            else -> Brush.linearGradient(
                                listOf(Color(0xFF282D3B), Color(0xFF181C24), Color(0xFF0C0E13))
                            )
                        }
                    )
                    .border(
                        width = 1.2.dp,
                        color = if (card.id == "white_8821") Color(0xFFCDD4E2) else Color(0xFF384054),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onCardClick() }
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                val textColor = if (card.id == "white_8821") Color(0xFF1E222B) else Color.White

                // Top Row: "monobank" logo + Chip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "monobank",
                            color = textColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.2.sp
                        )
                        Text(
                            text = card.name,
                            color = textColor.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }

                    // Gold EMV Chip
                    Box(
                        modifier = Modifier
                            .size(width = 24.dp, height = 18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFFFD54F), Color(0xFFFFB300))
                                )
                            )
                            .border(0.5.dp, Color(0xFFFFA000), RoundedCornerShape(4.dp))
                    )
                }

                // Bottom row: Card Number Masked & VISA / Mastercard logo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = card.maskedNumber,
                        color = textColor.copy(alpha = 0.95f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp
                    )

                    Text(
                        text = card.paymentSystem,
                        color = textColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Pager indicator dots
        Row(
            modifier = Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(cards.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) Color.White else Color.White.copy(alpha = 0.3f)
                val width = if (pagerState.currentPage == iteration) 14.dp else 5.dp
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Dynamic Most Recent Transaction Pill for this selected card
        if (latestTransaction != null) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .clickable { onLatestTransactionClick(latestTransaction) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar / Icon
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(latestTransaction.avatarBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = latestTransaction.avatarInitials,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = latestTransaction.title,
                        color = Color(0xFF1E222B),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = latestTransaction.subtitle,
                        color = Color(0xFF8E93A0),
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val isPositive = latestTransaction.amount > 0
                val amountStr = if (isPositive) {
                    "+${MonoViewModel.formatCurrency(latestTransaction.amount, currentCard.currency)}"
                } else {
                    "-${MonoViewModel.formatCurrency(-latestTransaction.amount, currentCard.currency)}"
                }

                Text(
                    text = amountStr,
                    color = if (isPositive) Color(0xFF00C853) else Color(0xFF1E222B),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Mini UA Flag on the right of recent contact
                Box(
                    modifier = Modifier
                        .size(width = 16.dp, height = 11.dp)
                        .clip(RoundedCornerShape(2.dp))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(Color(0xFF005BBB))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(Color(0xFFFFD500))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // "Усі картки" Pill Button
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1F2B57))
                .clickable { onAllCardsClick() }
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CreditCard,
                contentDescription = "All cards",
                tint = Color(0xFFC0CCF0),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "Усі картки",
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
