package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import com.example.ui.theme.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class MonoViewModel : ViewModel() {

    private val defaultCards = listOf(
        MonoCard(
            id = "black_0414",
            name = "Чорна картка",
            typeName = "Кредитна картка",
            maskedNumber = "•••• 0414",
            fullNumber = "4441 1144 5566 0414",
            balance = 670870.00,
            creditLimit = 100000.00,
            ownFunds = 670870.00,
            currency = "₴",
            expiry = "09/28",
            cvv = "842",
            cardHolder = "ILYUKHA",
            primaryColor = MonoBlackCardBg,
            paymentSystem = "VISA"
        ),
        MonoCard(
            id = "white_8821",
            name = "Біла картка",
            typeName = "Дебетова картка",
            maskedNumber = "•••• 8821",
            fullNumber = "4441 1188 9900 8821",
            balance = 45200.00,
            creditLimit = 0.0,
            ownFunds = 45200.00,
            currency = "₴",
            expiry = "11/29",
            cvv = "319",
            cardHolder = "ILYUKHA",
            primaryColor = Color(0xFFF0F2F6),
            paymentSystem = "Mastercard"
        ),
        MonoCard(
            id = "usd_1942",
            name = "Доларова картка",
            typeName = "Валютна картка",
            maskedNumber = "•••• 1942",
            fullNumber = "4441 1122 3344 1942",
            balance = 2450.00,
            creditLimit = 0.0,
            ownFunds = 2450.00,
            currency = "$",
            expiry = "04/27",
            cvv = "671",
            cardHolder = "ILYUKHA",
            primaryColor = Color(0xFF00897B),
            paymentSystem = "VISA"
        )
    )

    private val _cards = MutableStateFlow(defaultCards)
    val cards: StateFlow<List<MonoCard>> = _cards.asStateFlow()

    private val _currentCardIndex = MutableStateFlow(0)
    val currentCardIndex: StateFlow<Int> = _currentCardIndex.asStateFlow()

    val currentCard: MonoCard
        get() = _cards.value.getOrElse(_currentCardIndex.value) { defaultCards[0] }

    private val _cashback = MutableStateFlow(188.12)
    val cashback: StateFlow<Double> = _cashback.asStateFlow()

    private val _isBalanceHidden = MutableStateFlow(false)
    val isBalanceHidden: StateFlow<Boolean> = _isBalanceHidden.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _notification = MutableStateFlow<MonoNotification?>(null)
    val notification: StateFlow<MonoNotification?> = _notification.asStateFlow()

    private val _selectedTransaction = MutableStateFlow<TransactionItem?>(null)
    val selectedTransaction: StateFlow<TransactionItem?> = _selectedTransaction.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // Separate transaction history per card ID
    private val _cardTransactionsMap = MutableStateFlow<Map<String, List<TransactionItem>>>(
        mapOf(
            "black_0414" to UkrainianNamesDatabase.getInitialTransactions(),
            "white_8821" to listOf(
                TransactionItem(
                    id = "w_tx_1",
                    title = "Сільпо",
                    subtitle = "Продукти харчування",
                    amount = -452.30,
                    timestamp = System.currentTimeMillis() - 1000000,
                    formattedDate = "14 серпня, 14:15",
                    recipientCardOrIban = "4441 **** 8821",
                    balanceAfter = 45200.00,
                    type = TransactionType.MERCHANT,
                    avatarInitials = "С",
                    avatarBgColor = MonoAvatarOrange
                ),
                TransactionItem(
                    id = "w_tx_2",
                    title = "Зарахування зарплати",
                    subtitle = "Поповнення",
                    amount = 45000.00,
                    timestamp = System.currentTimeMillis() - 86400000,
                    formattedDate = "13 серпня, 10:00",
                    recipientCardOrIban = "4441 **** 8821",
                    balanceAfter = 45652.30,
                    type = TransactionType.TOP_UP,
                    avatarInitials = "+",
                    avatarBgColor = MonoIncomeGreen
                )
            ),
            "usd_1942" to listOf(
                TransactionItem(
                    id = "u_tx_1",
                    title = "Apple Services",
                    subtitle = "Підписка iCloud",
                    amount = -2.99,
                    timestamp = System.currentTimeMillis() - 5000000,
                    formattedDate = "12 серпня, 09:30",
                    recipientCardOrIban = "4441 **** 1942",
                    balanceAfter = 2450.00,
                    type = TransactionType.MERCHANT,
                    avatarInitials = "A",
                    avatarBgColor = Color(0xFF607D8B)
                )
            )
        )
    )

    private val _contacts = MutableStateFlow(
        UkrainianNamesDatabase.PEOPLE.shuffled().take(15).mapIndexed { idx, person ->
            MonoContact(
                id = "contact_$idx",
                name = person.displayNameFormatted,
                cardNumber = person.generateRandomCard(),
                initials = person.firstName.take(1),
                bgColor = person.avatarColor,
                isFavorite = idx < 4
            )
        }
    )
    val contacts: StateFlow<List<MonoContact>> = _contacts.asStateFlow()

    // Current card's transactions
    val currentCardTransactions: List<TransactionItem>
        get() = _cardTransactionsMap.value[currentCard.id] ?: emptyList()

    private val _transactions = MutableStateFlow(currentCardTransactions)
    val transactions: StateFlow<List<TransactionItem>> = _transactions.asStateFlow()

    private var pendingNotificationJob: Job? = null

    init {
        updateCurrentTransactions()
    }

    private fun updateCurrentTransactions() {
        val list = _cardTransactionsMap.value[currentCard.id] ?: emptyList()
        _transactions.value = list
    }

    fun updateUserProfile(profile: UserProfile) {
        _userProfile.value = profile
    }

    fun toggleHideBalance() {
        _isBalanceHidden.value = !_isBalanceHidden.value
    }

    fun switchCard(index: Int) {
        if (index in _cards.value.indices) {
            _currentCardIndex.value = index
            updateCurrentTransactions()
        }
    }

    fun selectTransaction(tx: TransactionItem?) {
        _selectedTransaction.value = tx
    }

    fun dismissNotification() {
        _notification.value = null
    }

    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(800)
            _isRefreshing.value = false
        }
    }

    fun transferToCard(
        recipientDisplayName: String,
        recipientCardOrPhone: String,
        amount: Double,
        note: String = "",
        avatarInitials: String = "",
        avatarColor: Color = MonoAvatarPurple,
        onNotificationReady: ((MonoNotification) -> Unit)? = null
    ): TransactionItem {
        val current = currentCard
        val newBalance = (current.balance - amount).coerceAtLeast(0.0)

        // Update Card Balance
        _cards.value = _cards.value.mapIndexed { idx, card ->
            if (idx == _currentCardIndex.value) {
                card.copy(balance = newBalance, ownFunds = newBalance)
            } else card
        }

        val dateStr = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("uk", "UA"))
            .format(Date())

        val calculatedInitials = when {
            avatarInitials.isNotBlank() -> avatarInitials
            recipientDisplayName.isNotBlank() -> recipientDisplayName.take(1).uppercase()
            else -> "П"
        }

        val newTx = TransactionItem(
            id = "tx_${System.currentTimeMillis()}",
            title = recipientDisplayName.ifBlank {
                val randPerson = UkrainianNamesDatabase.getRandomPerson()
                randPerson.displayNameFormatted
            },
            subtitle = if (note.isNotBlank()) note else "Переказ на картку",
            amount = -amount,
            timestamp = System.currentTimeMillis(),
            formattedDate = dateStr,
            recipientCardOrIban = recipientCardOrPhone,
            balanceAfter = newBalance,
            type = TransactionType.CARD_TRANSFER_OUT,
            avatarInitials = calculatedInitials,
            avatarBgColor = avatarColor,
            note = note
        )

        // Prepend to current card's transactions map
        val currentList = _cardTransactionsMap.value[current.id] ?: emptyList()
        val updatedList = listOf(newTx) + currentList
        _cardTransactionsMap.value = _cardTransactionsMap.value + (current.id to updatedList)
        _transactions.value = updatedList

        // Schedule delayed SMS / Notification after EXACTLY 3.5 seconds
        pendingNotificationJob?.cancel()
        pendingNotificationJob = viewModelScope.launch {
            delay(3500)
            val formattedAmount = formatCurrency(amount, current.currency)
            val formattedBalance = formatCurrency(newBalance, current.currency)
            val notif = MonoNotification(
                id = System.currentTimeMillis(),
                title = "monobank",
                message = "Списання: -$formattedAmount на картку ${newTx.maskedRecipient}. Залишок: $formattedBalance",
                timeAgo = "зараз"
            )
            _notification.value = notif
            onNotificationReady?.invoke(notif)
        }

        return newTx
    }

    fun cancelTransaction(txId: String) {
        val current = currentCard
        val currentList = _cardTransactionsMap.value[current.id] ?: emptyList()
        val txToCancel = currentList.find { it.id == txId }

        if (txToCancel != null) {
            val refundAmount = if (txToCancel.amount < 0) -txToCancel.amount else 0.0
            val restoredBalance = current.balance + refundAmount

            _cards.value = _cards.value.mapIndexed { idx, card ->
                if (idx == _currentCardIndex.value) {
                    card.copy(balance = restoredBalance, ownFunds = restoredBalance)
                } else card
            }

            val updatedList = currentList.filterNot { it.id == txId }
            _cardTransactionsMap.value = _cardTransactionsMap.value + (current.id to updatedList)
            _transactions.value = updatedList

            // Cancel any pending notification
            pendingNotificationJob?.cancel()
            _notification.value = null
        }
    }

    fun topUpCard(amount: Double) {
        val current = currentCard
        val newBalance = current.balance + amount

        _cards.value = _cards.value.mapIndexed { idx, card ->
            if (idx == _currentCardIndex.value) {
                card.copy(balance = newBalance, ownFunds = newBalance)
            } else card
        }

        val dateStr = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("uk", "UA"))
            .format(Date())

        val newTx = TransactionItem(
            id = "topup_${System.currentTimeMillis()}",
            title = "Поповнення картки",
            subtitle = "Власні кошти",
            amount = amount,
            timestamp = System.currentTimeMillis(),
            formattedDate = dateStr,
            recipientCardOrIban = current.fullNumber,
            balanceAfter = newBalance,
            type = TransactionType.TOP_UP,
            avatarInitials = "+",
            avatarBgColor = MonoIncomeGreen
        )

        val currentList = _cardTransactionsMap.value[current.id] ?: emptyList()
        val updatedList = listOf(newTx) + currentList
        _cardTransactionsMap.value = _cardTransactionsMap.value + (current.id to updatedList)
        _transactions.value = updatedList

        val formattedAmount = formatCurrency(amount, current.currency)
        val formattedBalance = formatCurrency(newBalance, current.currency)
        _notification.value = MonoNotification(
            id = System.currentTimeMillis(),
            title = "monobank",
            message = "Поповнення на $formattedAmount. Картка ${current.maskedNumber}. Залишок: $formattedBalance",
            timeAgo = "зараз"
        )
    }

    companion object {
        fun formatCurrency(amount: Double, currency: String = "₴"): String {
            val format = NumberFormat.getNumberInstance(Locale("uk", "UA"))
            format.minimumFractionDigits = 2
            format.maximumFractionDigits = 2
            return "${format.format(amount)} $currency"
        }
    }
}
