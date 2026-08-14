package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.TransactionItem
import com.example.ui.components.UserProfileDialog
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.util.SystemNotificationHelper
import com.example.viewmodel.MonoViewModel

enum class CurrentScreen {
    HOME,
    TRANSFER,
    FULL_HISTORY,
    RECEIPT_DETAILS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F1738)
                ) {
                    val viewModel: MonoViewModel = viewModel()
                    MonoApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MonoApp(
    viewModel: MonoViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(CurrentScreen.HOME) }
    var showTopUpDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    // Request notification permission for Android 13+ (POST_NOTIFICATIONS)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ -> }
    )

    LaunchedEffect(Unit) {
        SystemNotificationHelper.createNotificationChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val currentCardIndex by viewModel.currentCardIndex.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val cashback by viewModel.cashback.collectAsStateWithLifecycle()
    val isBalanceHidden by viewModel.isBalanceHidden.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val notification by viewModel.notification.collectAsStateWithLifecycle()
    val selectedTransaction by viewModel.selectedTransaction.collectAsStateWithLifecycle()

    val currentCard = cards.getOrElse(currentCardIndex) { cards[0] }

    // Hardware / gesture back handling
    BackHandler(enabled = currentScreen != CurrentScreen.HOME) {
        currentScreen = CurrentScreen.HOME
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            if (targetState == CurrentScreen.HOME) {
                slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
            } else {
                slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
            }
        },
        label = "screen_transition",
        modifier = modifier.fillMaxSize()
    ) { screen ->
        when (screen) {
            CurrentScreen.HOME -> {
                HomeScreen(
                    currentCard = currentCard,
                    cards = cards,
                    currentCardIndex = currentCardIndex,
                    userProfile = userProfile,
                    cashback = cashback,
                    isBalanceHidden = isBalanceHidden,
                    isRefreshing = isRefreshing,
                    transactions = transactions,
                    notification = notification,
                    onToggleBalance = { viewModel.toggleHideBalance() },
                    onRefresh = { viewModel.refreshData() },
                    onSelectCard = { idx -> viewModel.switchCard(idx) },
                    onTransferClick = { currentScreen = CurrentScreen.TRANSFER },
                    onIbanClick = { currentScreen = CurrentScreen.TRANSFER },
                    onTopUpMobileClick = { showTopUpDialog = true },
                    onOtherPaymentsClick = { showTopUpDialog = true },
                    onViewAllTransactions = { currentScreen = CurrentScreen.FULL_HISTORY },
                    onTransactionClick = { tx ->
                        viewModel.selectTransaction(tx)
                        currentScreen = CurrentScreen.RECEIPT_DETAILS
                    },
                    onDismissNotification = { viewModel.dismissNotification() },
                    onTopUpClick = { showTopUpDialog = true },
                    onProfileClick = { showProfileDialog = true }
                )
            }

            CurrentScreen.TRANSFER -> {
                TransferScreen(
                    currentCard = currentCard,
                    contacts = contacts,
                    onBack = { currentScreen = CurrentScreen.HOME },
                    onTransferComplete = { recipientName, cardOrPhone, amount, note, initials, color ->
                        viewModel.transferToCard(
                            recipientDisplayName = recipientName,
                            recipientCardOrPhone = cardOrPhone,
                            amount = amount,
                            note = note,
                            avatarInitials = initials,
                            avatarColor = color
                        )
                    },
                    onCancelTransfer = { txId ->
                        viewModel.cancelTransaction(txId)
                    }
                )
            }

            CurrentScreen.FULL_HISTORY -> {
                FullHistoryScreen(
                    currentCard = currentCard,
                    transactions = transactions,
                    onClose = { currentScreen = CurrentScreen.HOME },
                    onTransactionClick = { tx ->
                        viewModel.selectTransaction(tx)
                        currentScreen = CurrentScreen.RECEIPT_DETAILS
                    }
                )
            }

            CurrentScreen.RECEIPT_DETAILS -> {
                val tx = selectedTransaction ?: transactions.firstOrNull()
                if (tx != null) {
                    ReceiptDetailsScreen(
                        transaction = tx,
                        onBack = { currentScreen = CurrentScreen.HOME },
                        onRepeatPayment = {
                            currentScreen = CurrentScreen.TRANSFER
                        }
                    )
                } else {
                    currentScreen = CurrentScreen.HOME
                }
            }
        }
    }

    // Edit Profile Modal
    if (showProfileDialog) {
        UserProfileDialog(
            userProfile = userProfile,
            onSaveProfile = { updated ->
                viewModel.updateUserProfile(updated)
            },
            onDismiss = { showProfileDialog = false }
        )
    }

    if (showTopUpDialog) {
        TopUpDialog(
            card = currentCard,
            onDismiss = { showTopUpDialog = false },
            onConfirmTopUp = { amount ->
                viewModel.topUpCard(amount)
                SystemNotificationHelper.sendTransactionNotification(
                    context = context,
                    title = "monobank: Поповнення",
                    message = "Зараховано +${MonoViewModel.formatCurrency(amount)}. Баланс: ${MonoViewModel.formatCurrency(currentCard.balance + amount)}"
                )
            }
        )
    }
}
