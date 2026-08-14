package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.MonoCard
import com.example.model.MonoNotification
import com.example.model.TransactionItem
import com.example.model.UserProfile
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    currentCard: MonoCard,
    cards: List<MonoCard>,
    currentCardIndex: Int,
    userProfile: UserProfile,
    cashback: Double,
    isBalanceHidden: Boolean,
    isRefreshing: Boolean,
    transactions: List<TransactionItem>,
    notification: MonoNotification?,
    onToggleBalance: () -> Unit,
    onRefresh: () -> Unit,
    onSelectCard: (Int) -> Unit,
    onTransferClick: () -> Unit,
    onIbanClick: () -> Unit,
    onTopUpMobileClick: () -> Unit,
    onOtherPaymentsClick: () -> Unit,
    onViewAllTransactions: () -> Unit,
    onTransactionClick: (TransactionItem) -> Unit,
    onDismissNotification: () -> Unit,
    onTopUpClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(MonoTab.CARD) }
    var showCardsSheet by remember { mutableStateOf(false) }

    val latestTx = transactions.firstOrNull()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0F1738),
                        Color(0xFF1B275E)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Status bar spacer & Top Bar
            Spacer(modifier = Modifier.statusBarsPadding())

            MonoTopBar(
                userProfile = userProfile,
                cashback = cashback,
                onAvatarClick = onProfileClick,
                onCashbackClick = { onTopUpClick() },
                onQrClick = { onTransferClick() },
                onInboxClick = {}
            )

            // 3D Card Pager Section: 3D Horizontal Card Swipe + Balance + Eye + Latest tx + "Усі картки"
            MonoCardSection(
                cards = cards,
                currentIndex = currentCardIndex,
                isBalanceHidden = isBalanceHidden,
                latestTransaction = latestTx,
                onToggleBalance = onToggleBalance,
                onAllCardsClick = { showCardsSheet = true },
                onSelectCard = onSelectCard,
                onCardClick = { showCardsSheet = true },
                onLatestTransactionClick = { onTransactionClick(it) }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 4 Quick Actions matching screenshot
            MonoQuickActions(
                onTransferClick = onTransferClick,
                onIbanClick = onIbanClick,
                onTopUpMobileClick = onTopUpMobileClick,
                onOtherPaymentsClick = onOtherPaymentsClick
            )

            Spacer(modifier = Modifier.height(2.dp))

            // White Transactions Bottom Sheet for the current selected card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                MonoTransactionSheet(
                    transactions = transactions,
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    onViewAllClick = onViewAllTransactions,
                    onTransactionClick = onTransactionClick,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bottom Navigation Bar (5 tabs: Картка, Кредити, Накопичення, Кешбек, Ще)
            MonoBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                    if (tab == MonoTab.SAVINGS || tab == MonoTab.CASHBACK || tab == MonoTab.MORE) {
                        onTopUpClick()
                    }
                }
            )
        }

        // Notification Banner Dropdown
        MonoNotificationBanner(
            notification = notification,
            onDismiss = onDismissNotification,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )

        // Cards Bottom Sheet Modal
        if (showCardsSheet) {
            CardsBottomSheet(
                cards = cards,
                currentIndex = currentCardIndex,
                onSelectCard = onSelectCard,
                onDismiss = { showCardsSheet = false },
                onTopUpClick = onTopUpClick
            )
        }
    }
}
