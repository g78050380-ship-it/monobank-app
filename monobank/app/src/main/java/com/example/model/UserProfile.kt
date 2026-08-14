package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.MonoAvatarOrange

data class UserProfile(
    val firstName: String = "Ілля",
    val lastName: String = "Іванов",
    val middleName: String = "Олександрович",
    val phone: String = "+380 97 123 45 67",
    val avatarId: String = "cat_default",
    val avatarColor: Color = MonoAvatarOrange
) {
    val fullName: String
        get() = "$lastName $firstName $middleName".trim()

    val shortName: String
        get() = "$firstName $lastName".trim()

    val initials: String
        get() = "${firstName.take(1)}${lastName.take(1)}".uppercase()
}
