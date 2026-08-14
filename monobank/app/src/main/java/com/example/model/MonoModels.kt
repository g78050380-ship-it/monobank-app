package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class TransactionType {
    CARD_TRANSFER_OUT,
    CARD_TRANSFER_IN,
    IBAN_PAYMENT,
    GROCERY,
    CAFE_RESTAURANT,
    TOP_UP,
    CASHBACK,
    MERCHANT
}

data class TransactionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double, // negative for outgoing, positive for incoming
    val timestamp: Long,
    val formattedDate: String, // e.g. "14 серпня 2026" or "23 липня 2026, 17:20"
    val recipientCardOrIban: String,
    val balanceAfter: Double,
    val type: TransactionType,
    val avatarInitials: String = "",
    val avatarBgColor: Color = MonoAvatarPurple,
    val note: String = "",
    val tags: List<String> = emptyList()
) {
    val maskedRecipient: String
        get() = if (recipientCardOrIban.length >= 4) {
            "•••• ${recipientCardOrIban.takeLast(4)}"
        } else {
            "•••• 4441"
        }
}

data class MonoCard(
    val id: String,
    val name: String,
    val typeName: String, // "Чорна картка", "Біла картка", "e-Card"
    val maskedNumber: String, // "•••• 0414"
    val fullNumber: String = "4441 1144 5566 0414",
    val balance: Double,
    val creditLimit: Double = 50000.00,
    val ownFunds: Double = 670870.00,
    val currency: String = "₴",
    val expiry: String = "09/28",
    val cvv: String = "842",
    val cardHolder: String = "USER",
    val primaryColor: Color = MonoBlackCardBg,
    val paymentSystem: String = "VISA" // "VISA" or "Mastercard"
)

data class MonoContact(
    val id: String,
    val name: String,
    val cardNumber: String,
    val initials: String,
    val bgColor: Color,
    val bank: String = "monobank",
    val isFavorite: Boolean = false
)

data class MonoNotification(
    val id: Long,
    val title: String,
    val message: String,
    val timeAgo: String = "зараз"
)
