package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoRedDot

enum class MonoTab {
    CARD,
    CREDITS,
    SAVINGS,
    CASHBACK,
    MORE
}

@Composable
fun MonoBottomBar(
    selectedTab: MonoTab,
    onTabSelected: (MonoTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        HorizontalDivider(color = Color(0xFFF0F1F5), thickness = 0.8.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Outlined.CreditCard,
                selectedIcon = Icons.Filled.CreditCard,
                label = "Картка",
                isSelected = selectedTab == MonoTab.CARD,
                activeColor = Color(0xFFE53935),
                onClick = { onTabSelected(MonoTab.CARD) }
            )

            BottomNavItem(
                icon = Icons.Outlined.PieChart,
                selectedIcon = Icons.Filled.PieChart,
                label = "Кредити",
                isSelected = selectedTab == MonoTab.CREDITS,
                onClick = { onTabSelected(MonoTab.CREDITS) }
            )

            BottomNavItem(
                icon = Icons.Outlined.Savings,
                selectedIcon = Icons.Filled.Savings,
                label = "Накопичення",
                isSelected = selectedTab == MonoTab.SAVINGS,
                onClick = { onTabSelected(MonoTab.SAVINGS) }
            )

            BottomNavItem(
                icon = Icons.Outlined.CardGiftcard,
                selectedIcon = Icons.Filled.CardGiftcard,
                label = "Кешбек",
                isSelected = selectedTab == MonoTab.CASHBACK,
                onClick = { onTabSelected(MonoTab.CASHBACK) }
            )

            BottomNavItem(
                icon = Icons.Outlined.GridView,
                selectedIcon = Icons.Filled.GridView,
                label = "Ще",
                isSelected = selectedTab == MonoTab.MORE,
                onClick = { onTabSelected(MonoTab.MORE) }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    selectedIcon: ImageVector,
    label: String,
    isSelected: Boolean,
    activeColor: Color = Color(0xFF1E222B),
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Icon(
            imageVector = if (isSelected) selectedIcon else icon,
            contentDescription = label,
            tint = if (isSelected) activeColor else Color(0xFF8E93A0),
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) activeColor else Color(0xFF8E93A0)
        )
    }
}
