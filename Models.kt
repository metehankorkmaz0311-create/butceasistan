package com.butceasistan.app.model

import java.util.UUID

data class UserProfile(
    val firstName: String = "",
    val lastName: String = ""
)

data class BankAccount(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val balance: Double
)

data class CreditCard(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val debt: Double,
    val limit: Double
)

data class ExpenseItem(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val category: String,
    val note: String,
    val methodId: String,
    val methodName: String,
    val date: String
)

data class AppState(
    val profile: UserProfile = UserProfile(),
    val isDarkTheme: Boolean = false,
    val salary: Double = 45000.0,
    val accounts: List<BankAccount> = listOf(
        BankAccount(id = "b1", name = "Maaş Hesabı", balance = 32500.0)
    ),
    val cards: List<CreditCard> = listOf(
        CreditCard(id = "c1", name = "Ana Kredi Kartı", debt = 6400.0, limit = 40000.0)
    ),
    val expenses: List<ExpenseItem> = listOf(
        ExpenseItem("e1", 1850.0, "Yiyecek-İçecek", "Haftalık Market", "c1", "Ana Kredi Kartı", "Bugün"),
        ExpenseItem("e2", 4550.0, "Kredi Taksidi", "Aylık Taksit", "b1", "Maaş Hesabı", "Dün"),
        ExpenseItem("e3", 2200.0, "Alışveriş", "Giyim", "c1", "Ana Kredi Kartı", "3 gün önce")
    )
)
