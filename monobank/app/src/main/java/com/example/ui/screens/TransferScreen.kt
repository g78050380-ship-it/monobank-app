package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MonoCard
import com.example.model.MonoContact
import com.example.model.TransactionItem
import com.example.model.UkrainianNamesDatabase
import com.example.ui.components.MonoGrumpySuccessCat
import com.example.ui.theme.*
import com.example.util.SystemNotificationHelper
import com.example.viewmodel.MonoViewModel

enum class TransferStep {
    ENTER_CARD_OR_SELECT,
    ENTER_AMOUNT,
    SUCCESS
}

@Composable
fun TransferScreen(
    currentCard: MonoCard,
    contacts: List<MonoContact>,
    onBack: () -> Unit,
    onTransferComplete: (recipientName: String, recipientCardOrPhone: String, amount: Double, note: String, initials: String, color: Color) -> TransactionItem,
    onCancelTransfer: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(TransferStep.ENTER_CARD_OR_SELECT) }

    // Card / text input
    var rawInput by remember { mutableStateOf("") }

    // Selected recipient details
    var selectedDisplayName by remember { mutableStateOf("") }
    var recipientCardNumber by remember { mutableStateOf("") }
    var selectedAvatarColor by remember { mutableStateOf(MonoAvatarPurple) }
    var selectedInitials by remember { mutableStateOf("А") }

    // Amount input starts empty (displays 0)
    var amountText by remember { mutableStateOf("") }
    var completedTransaction by remember { mutableStateOf<TransactionItem?>(null) }
    var isCancelled by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val amountFocusRequester = remember { FocusRequester() }

    val headerGradient = Brush.verticalGradient(
        listOf(
            Color(0xFF5650D8),
            Color(0xFF4842C4)
        )
    )

    // Format raw input with spaces every 4 digits if digits
    val isAllDigits = rawInput.all { it.isDigit() } && rawInput.isNotEmpty()
    val digitsOnly = rawInput.filter { it.isDigit() }.take(16)

    val formattedInput = if (isAllDigits) {
        digitsOnly.chunked(4).joinToString(" ")
    } else {
        rawInput
    }

    // Ukrainian contacts database
    val allRecipientsList = remember {
        UkrainianNamesDatabase.PEOPLE.shuffled()
    }

    when (step) {
        // STEP 1: Enter Card or Pick Recipient
        TransferStep.ENTER_CARD_OR_SELECT -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                // Top Purple Gradient Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerGradient)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Переказ на картку",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Уведіть номер картки або оберіть контакт",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Input field (max 16 digits)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BasicTextField(
                                value = formattedInput,
                                onValueChange = { input ->
                                    val cleaned = input.filter { it.isDigit() || it.isLetter() || it.isWhitespace() }
                                    if (cleaned.any { it.isDigit() }) {
                                        rawInput = cleaned.filter { it.isDigit() }.take(16)
                                    } else {
                                        rawInput = cleaned
                                    }
                                },
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = if (isAllDigits) 1.2.sp else 0.5.sp
                                ),
                                cursorBrush = SolidColor(Color.White),
                                decorationBox = { innerTextField ->
                                    if (rawInput.isEmpty()) {
                                        Text(
                                            text = "Номер картки (16 цифр)",
                                            color = Color.White.copy(alpha = 0.5f),
                                            fontSize = 17.sp
                                        )
                                    }
                                    innerTextField()
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = if (isAllDigits || rawInput.isEmpty()) KeyboardType.Number else KeyboardType.Text,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (digitsOnly.length == 16) {
                                            focusManager.clearFocus()
                                            val rand = UkrainianNamesDatabase.getRandomPerson()
                                            selectedDisplayName = rand.displayNameFormatted
                                            recipientCardNumber = digitsOnly
                                            selectedAvatarColor = rand.avatarColor
                                            selectedInitials = rand.firstName.take(1)
                                            amountText = ""
                                            step = TransferStep.ENTER_AMOUNT
                                        }
                                    }
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            if (rawInput.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { rawInput = "" }
                                )
                            }
                        }

                        // Underline divider
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.6f),
                            thickness = 1.dp
                        )
                    }
                }

                // If user entered ANY digit: Hide all contacts, show pure card entry mode!
                if (rawInput.any { it.isDigit() }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(20.dp))

                        // Card Input Preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF3F4F8))
                                .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp))
                                .padding(18.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CreditCard,
                                        contentDescription = "Card",
                                        tint = Color(0xFF5650D8),
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "${digitsOnly.length}/16 цифр",
                                        color = if (digitsOnly.length == 16) Color(0xFF10B981) else Color(0xFF8E93A0),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = if (digitsOnly.isNotEmpty()) formattedInput else "•••• •••• •••• ••••",
                                    color = Color(0xFF1E222B),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        if (digitsOnly.length == 16) {
                            Text(
                                text = "✓ Номер картки введено коректно",
                                color = Color(0xFF10B981),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "Введіть повний 16-значний номер картки",
                                color = Color(0xFF8E93A0),
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Next button when 16 digits entered
                        Button(
                            onClick = {
                                if (digitsOnly.length == 16) {
                                    focusManager.clearFocus()
                                    val rand = UkrainianNamesDatabase.getRandomPerson()
                                    selectedDisplayName = rand.displayNameFormatted
                                    recipientCardNumber = digitsOnly
                                    selectedAvatarColor = rand.avatarColor
                                    selectedInitials = rand.firstName.take(1)
                                    amountText = ""
                                    step = TransferStep.ENTER_AMOUNT
                                }
                            },
                            enabled = digitsOnly.length == 16,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEF4444),
                                disabledContainerColor = Color(0xFFFCA5A5)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .navigationBarsPadding()
                        ) {
                            Text(
                                text = "Продовжити",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    // When input is empty or letters: Show Ukrainian Contacts List from A to Z
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Контакти (від А до Я)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8E93A0)
                            )
                            Text(
                                text = "Випадковий порядок",
                                fontSize = 12.sp,
                                color = Color(0xFF5650D8)
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(allRecipientsList) { person ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            focusManager.clearFocus()
                                            selectedDisplayName = person.displayNameFormatted
                                            recipientCardNumber = person.generateRandomCard()
                                            selectedAvatarColor = person.avatarColor
                                            selectedInitials = person.firstName.take(1)
                                            amountText = ""
                                            step = TransferStep.ENTER_AMOUNT
                                        }
                                        .padding(horizontal = 20.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(person.avatarColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = person.firstName.take(1),
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = person.displayNameFormatted,
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1E222B)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = person.fullName,
                                            fontSize = 12.sp,
                                            color = Color(0xFF8E93A0)
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Transfer",
                                        tint = Color(0xFFD1D5DB),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                HorizontalDivider(
                                    color = Color(0xFFF3F4F8),
                                    thickness = 0.8.dp,
                                    modifier = Modifier.padding(start = 78.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // STEP 2: Enter Amount with Native System Keypad
        TransferStep.ENTER_AMOUNT -> {
            LaunchedEffect(Unit) {
                amountFocusRequester.requestFocus()
            }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                // Purple Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerGradient)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        IconButton(
                            onClick = { step = TransferStep.ENTER_CARD_OR_SELECT },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(selectedAvatarColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = selectedInitials,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedDisplayName,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Картка: ${recipientCardNumber.chunked(4).joinToString(" ")}",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                // Balance hint
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Доступно: ${MonoViewModel.formatCurrency(currentCard.balance, currentCard.currency)}",
                        fontSize = 13.5.sp,
                        color = Color(0xFF8E93A0),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.weight(0.4f))

                // Center Amount display tied to system numeric keyboard
                val displayAmount = if (amountText.isEmpty()) "0" else amountText

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 38.dp, height = 28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E2430)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "₴",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(contentAlignment = Alignment.Center) {
                            BasicTextField(
                                value = amountText,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(7)
                                    amountText = digits
                                },
                                textStyle = TextStyle(color = Color.Transparent, fontSize = 1.sp),
                                cursorBrush = SolidColor(Color.Transparent),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { focusManager.clearFocus() }
                                ),
                                singleLine = true,
                                modifier = Modifier
                                    .focusRequester(amountFocusRequester)
                                    .size(1.dp)
                            )

                            Text(
                                text = "$displayAmount ₴",
                                color = if (amountText.isEmpty()) Color(0xFFB0B7C3) else Color(0xFF1E222B),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    amountFocusRequester.requestFocus()
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Введіть суму переказу",
                        fontSize = 13.sp,
                        color = Color(0xFF9CA3AF)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Bottom Send Button
                val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
                val canSend = parsedAmount > 0

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Button(
                        onClick = {
                            if (canSend) {
                                focusManager.clearFocus()
                                val tx = onTransferComplete(
                                    selectedDisplayName,
                                    recipientCardNumber,
                                    parsedAmount,
                                    "",
                                    selectedInitials,
                                    selectedAvatarColor
                                )
                                completedTransaction = tx
                                isCancelled = false

                                // Push/SMS sent after 3.5s in ViewModel & Helper
                                SystemNotificationHelper.sendTransactionNotification(
                                    context = context,
                                    title = "monobank: Переказ коштів",
                                    message = "Списання: -${MonoViewModel.formatCurrency(parsedAmount)} для $selectedDisplayName. Залишок: ${MonoViewModel.formatCurrency(currentCard.balance - parsedAmount)}"
                                )

                                step = TransferStep.SUCCESS
                            }
                        },
                        enabled = canSend,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEF4444),
                            disabledContainerColor = Color(0xFFFCA5A5)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Надіслати",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // STEP 3: Authentic Monobank Success Screen (Exact match to screenshot 2)
        TransferStep.SUCCESS -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Authentic Blue Circle with Monobank Cat
                    MonoGrumpySuccessCat(size = 170.dp)

                    Spacer(modifier = Modifier.height(28.dp))

                    // Title matching screenshot
                    Text(
                        text = if (isCancelled) "Платіж скасовано" else "Платіж надіслано",
                        color = Color(0xFF1E222B),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Card & Amount Info Badge matching screenshot: [💳] 150.00 ₴ на картку
                    val amountVal = completedTransaction?.amount?.let { -it } ?: (amountText.toDoubleOrNull() ?: 0.0)
                    val cardMask = if (recipientCardNumber.length >= 4) recipientCardNumber.takeLast(4) else "4441"

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFF4F6FA))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFFFE082)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "💳", fontSize = 13.sp)
                        }

                        Text(
                            text = "${MonoViewModel.formatCurrency(amountVal, currentCard.currency)} на картку $cardMask",
                            color = Color(0xFF1E222B),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (selectedDisplayName.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Одержувач: $selectedDisplayName",
                            color = Color(0xFF8E93A0),
                            fontSize = 13.sp
                        )
                    }
                }

                // Bottom Action Buttons matching screenshot
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // "Скасувати платіж" Button (Cancel Payment)
                    if (!isCancelled) {
                        TextButton(
                            onClick = {
                                completedTransaction?.let { tx ->
                                    onCancelTransfer(tx.id)
                                }
                                isCancelled = true
                            },
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = "Скасувати платіж",
                                color = Color(0xFFE53935),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Text(
                            text = "Кошти повернуто на баланс",
                            color = Color(0xFF10B981),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    // Main Red Button "Готово"
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF3B47) // Monobank signature red
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Готово",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
