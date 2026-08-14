package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

object UkrainianNamesDatabase {
    data class UkrainianPerson(
        val firstName: String,
        val lastName: String,
        val firstNameLatin: String,
        val lastNameLatin: String,
        val cardPrefix: String,
        val avatarColor: Color
    ) {
        val initials: String
            get() = "${firstName.take(1)}.${lastName.take(1)}."

        val initialsShort: String
            get() = "${firstName.take(1)}."

        val displayNameFormatted: String
            get() = "$firstName ${lastName.take(1)}."

        val fullName: String
            get() = "$firstName $lastName"

        fun generateRandomCard(): String {
            val randomSuffix = (1000000000..9999999999).random().toString()
            return (cardPrefix + randomSuffix).take(16)
        }
    }

    private val colorPalette = listOf(
        MonoAvatarOrange,
        MonoAvatarPurple,
        MonoAvatarPink,
        MonoAvatarTeal,
        MonoAvatarBlue,
        MonoAvatarGreen,
        Color(0xFF8B5CF6),
        Color(0xFFEC4899),
        Color(0xFF3B82F6),
        Color(0xFF10B981),
        Color(0xFFF59E0B),
        Color(0xFF6366F1)
    )

    // Vast list of Ukrainian names sorted from А to Я
    val PEOPLE = listOf(
        UkrainianPerson("Андрій", "Мельник", "Andrii", "Melnyk", "5375", MonoAvatarOrange),
        UkrainianPerson("Анастасія", "Шевченко", "Anastasiia", "Shevchenko", "4149", MonoAvatarPink),
        UkrainianPerson("Богдан", "Коваленко", "Bohdan", "Kovalenko", "5168", MonoAvatarBlue),
        UkrainianPerson("Валентина", "Бондаренко", "Valentyna", "Bondarenko", "4441", MonoAvatarPurple),
        UkrainianPerson("Василь", "Бойко", "Vasyl", "Boyko", "5355", MonoAvatarTeal),
        UkrainianPerson("Вікторія", "Ткаченко", "Viktoriia", "Tkachenko", "4028", MonoAvatarGreen),
        UkrainianPerson("Віталій", "Кравченко", "Vitalii", "Kravchenko", "5168", MonoAvatarOrange),
        UkrainianPerson("Владислав", "Олійник", "Vladyslav", "Oliynyk", "4149", MonoAvatarBlue),
        UkrainianPerson("Галина", "Шевчук", "Halyna", "Shevchuk", "5375", MonoAvatarPink),
        UkrainianPerson("Ганна", "Поліщук", "Hanna", "Polishchuk", "4441", MonoAvatarPurple),
        UkrainianPerson("Денис", "Лисенко", "Denys", "Lysenko", "5355", MonoAvatarTeal),
        UkrainianPerson("Дмитро", "Іваненко", "Dmytro", "Ivanenko", "5168", MonoAvatarBlue),
        UkrainianPerson("Євген", "Ковальчук", "Yevhen", "Kovalchuk", "4028", MonoAvatarOrange),
        UkrainianPerson("Єлизавета", "Мороз", "Yelyzaveta", "Moroz", "4149", MonoAvatarPink),
        UkrainianPerson("Жанна", "Петренко", "Zhanna", "Petrenko", "5375", MonoAvatarPurple),
        UkrainianPerson("Захар", "Савченко", "Zakhar", "Savchenko", "4441", MonoAvatarGreen),
        UkrainianPerson("Іван", "Руденко", "Ivan", "Rudenko", "5168", MonoAvatarBlue),
        UkrainianPerson("Ігор", "Козак", "Ihor", "Kozak", "5355", MonoAvatarTeal),
        UkrainianPerson("Інна", "Сидоренко", "Inna", "Sydorenko", "4028", MonoAvatarPink),
        UkrainianPerson("Ірина", "Клименко", "Iryna", "Klymenko", "4149", MonoAvatarPurple),
        UkrainianPerson("Катерина", "Павленко", "Kateryna", "Pavlenko", "5375", MonoAvatarOrange),
        UkrainianPerson("Кирило", "Марченко", "Kyrylo", "Marchenko", "4441", MonoAvatarBlue),
        UkrainianPerson("Костянтин", "Кузьменко", "Kostiantyn", "Kuzmenko", "5168", MonoAvatarTeal),
        UkrainianPerson("Лариса", "Пономаренко", "Larysa", "Ponomarenko", "5355", MonoAvatarGreen),
        UkrainianPerson("Леонід", "Григоренко", "Leonid", "Hryhorenko", "4028", MonoAvatarOrange),
        UkrainianPerson("Любов", "Демченко", "Liubov", "Demchenko", "4149", MonoAvatarPink),
        UkrainianPerson("Максим", "Тимошенко", "Maksym", "Tymoshenko", "5375", MonoAvatarPurple),
        UkrainianPerson("Марія", "Романенко", "Mariia", "Romanenko", "4441", MonoAvatarBlue),
        UkrainianPerson("Мар'яна", "Білоус", "Mariana", "Bilous", "5168", MonoAvatarPink),
        UkrainianPerson("Микола", "Король", "Mykola", "Korol", "5355", MonoAvatarTeal),
        UkrainianPerson("Мирослав", "Захарченко", "Myroslav", "Zakharchenko", "4028", MonoAvatarGreen),
        UkrainianPerson("Михайло", "Костюк", "Mykhailo", "Kostiuk", "4149", MonoAvatarOrange),
        UkrainianPerson("Надія", "Якименко", "Nadiia", "Yakymenko", "5375", MonoAvatarPurple),
        UkrainianPerson("Назар", "Назаренко", "Nazar", "Nazarenko", "4441", MonoAvatarBlue),
        UkrainianPerson("Наталія", "Дзюба", "Nataliia", "Dziuba", "5168", MonoAvatarPink),
        UkrainianPerson("Оксана", "Василенко", "Oksana", "Vasylenko", "5355", MonoAvatarTeal),
        UkrainianPerson("Олександр", "Гончаренко", "Oleksandr", "Honcharenko", "4028", MonoAvatarOrange),
        UkrainianPerson("Олександра", "Приходько", "Oleksandra", "Prykhodko", "4149", MonoAvatarPink),
        UkrainianPerson("Олексій", "Тарасенко", "Oleksii", "Tarasenko", "5375", MonoAvatarPurple),
        UkrainianPerson("Олена", "Мельничук", "Olena", "Melnychuk", "4441", MonoAvatarGreen),
        UkrainianPerson("Ольга", "Семененко", "Olha", "Semenenko", "5168", MonoAvatarBlue),
        UkrainianPerson("Павло", "Остапенко", "Pavlo", "Ostapenko", "5355", MonoAvatarTeal),
        UkrainianPerson("Петро", "Федоренко", "Petro", "Fedorenko", "4028", MonoAvatarOrange),
        UkrainianPerson("Роман", "Сорока", "Roman", "Soroka", "4149", MonoAvatarPurple),
        UkrainianPerson("Руслан", "Карпенко", "Ruslan", "Karpenko", "5375", MonoAvatarBlue),
        UkrainianPerson("Світлана", "Волошин", "Svitlana", "Voloshyn", "4441", MonoAvatarPink),
        UkrainianPerson("Сергій", "Панченко", "Serhii", "Panchenko", "5168", MonoAvatarGreen),
        UkrainianPerson("Софія", "Юрченко", "Sofiia", "Yurchenko", "5355", MonoAvatarTeal),
        UkrainianPerson("Станіслав", "Бондар", "Stanislav", "Bondar", "4028", MonoAvatarOrange),
        UkrainianPerson("Тарас", "Даниленко", "Taras", "Danylenko", "4149", MonoAvatarPurple),
        UkrainianPerson("Тетяна", "Ніколаєнко", "Tetiana", "Nikolaienko", "5375", MonoAvatarBlue),
        UkrainianPerson("Тимофій", "Швець", "Tymofii", "Shvets", "4441", MonoAvatarPink),
        UkrainianPerson("Юлія", "Левченко", "Yuliia", "Levchenko", "5168", MonoAvatarGreen),
        UkrainianPerson("Юрій", "Мартинюк", "Yurii", "Martyniuk", "5355", MonoAvatarTeal),
        UkrainianPerson("Ярослав", "Коваленко", "Yaroslav", "Kovalenko", "4028", MonoAvatarOrange)
    )

    fun getRandomPerson(): UkrainianPerson {
        return PEOPLE.random()
    }

    fun getInitialTransactions(): List<TransactionItem> {
        val samplePeople = PEOPLE.shuffled().take(8)
        val now = System.currentTimeMillis()

        return samplePeople.mapIndexed { index, person ->
            val amount = listOf(8000.0, 7500.0, 6000.0, 5500.0, 5000.0, 4200.0, 3000.0, 1500.0)[index]
            val minutesAgo = (index + 1) * 35L
            TransactionItem(
                id = "tx_init_$index",
                title = person.displayNameFormatted,
                subtitle = "Переказ на картку",
                amount = -amount,
                timestamp = now - (minutesAgo * 60 * 1000),
                formattedDate = "14 серпня, 1${5 - index}:20",
                recipientCardOrIban = person.generateRandomCard(),
                balanceAfter = 670870.00 + (index * 5000),
                type = TransactionType.CARD_TRANSFER_OUT,
                avatarInitials = person.firstName.take(1),
                avatarBgColor = person.avatarColor
            )
        }
    }
}
