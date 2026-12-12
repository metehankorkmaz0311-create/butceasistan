package com.butceasistan.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.butceasistan.app.data.StorageManager
import com.butceasistan.app.model.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        val storage = StorageManager(applicationContext)
        setContent {
            ButceAsistanApp(storage)
        }
    }
}

val CategoryColors = mapOf(
    "Yiyecek-İçecek" to Color(0xFF10B981),
    "Alışveriş" to Color(0xFF3B82F6),
    "Kredi Taksidi" to Color(0xFFF59E0B),
    "Kredi Kartı Ödemesi" to Color(0xFF8B5CF6),
    "Fatura & Sabit Gider" to Color(0xFFEC4899),
    "Ulaşım" to Color(0xFF06B6D4),
    "Diğer" to Color(0xFF64748B)
)

fun formatTRY(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("tr", "TR")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }
    return "₺${formatter.format(amount)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ButceAsistanApp(storage: StorageManager) {
    var appState by remember { mutableStateOf(storage.loadState()) }
    var selectedTab by remember { mutableIntStateOf(0) }

    var showExpenseSheet by remember { mutableStateOf(false) }
    var showSalaryDialog by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var accountModalType by remember { mutableStateOf<String?>(null) }

    fun updateState(newState: AppState) {
        appState = newState
        storage.saveState(newState)
    }

    val isDark = appState.isDarkTheme
    val bgColor = if (isDark) Color(0xFF0B1120) else Color(0xFFF1F5F9)
    val surfaceColor = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val textColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val mutedColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
    val primaryGreen = Color(0xFF10B981)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = primaryGreen,
            background = bgColor,
            surface = surfaceColor,
            onBackground = textColor,
            onSurface = textColor
        )
    } else {
        lightColorScheme(
            primary = primaryGreen,
            background = bgColor,
            surface = surfaceColor,
            onBackground = textColor,
            onSurface = textColor
        )
    }

    MaterialTheme(colorScheme = colorScheme) {
        Scaffold(
            containerColor = bgColor,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF10B981), Color(0xFF059669))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("₺", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            val greeting = if (appState.profile.firstName.isNotBlank())
                                "Merhaba, ${appState.profile.firstName}" else "Merhaba!"
                            Text(greeting, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = textColor)
                            Text("Kişisel Bütçe Takibi", fontSize = 12.sp, color = mutedColor)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { updateState(appState.copy(isDarkTheme = !isDark)) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(surfaceColor)
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Tema",
                                tint = textColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        val fullName = listOf(appState.profile.firstName, appState.profile.lastName)
                            .filter { it.isNotBlank() }.joinToString(" ")
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(surfaceColor)
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable { showProfileSheet = true }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = primaryGreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = fullName.ifBlank { "Profil" },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = surfaceColor,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.PieChart, contentDescription = "Özet") },
                        label = { Text("Özet") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = primaryGreen,
                            selectedTextColor = primaryGreen,
                            indicatorColor = primaryGreen.copy(alpha = 0.15f)
                        )
                    )
                    Box(
                        modifier = Modifier.padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FloatingActionButton(
                            onClick = { showExpenseSheet = true },
                            containerColor = primaryGreen,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Harcama Ekle", modifier = Modifier.size(28.dp))
                        }
                    }
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Hesaplar") },
                        label = { Text("Hesaplar") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = primaryGreen,
                            selectedTextColor = primaryGreen,
                            indicatorColor = primaryGreen.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                if (selectedTab == 0) {
                    DashboardScreen(
                        state = appState,
                        surfaceColor = surfaceColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        borderColor = borderColor,
                        onEditSalary = { showSalaryDialog = true },
                        onDeleteExpense = { exp ->
                            val updatedBanks = appState.accounts.map {
                                if (it.id == exp.methodId) it.copy(balance = it.balance + exp.amount) else it
                            }
                            val updatedCards = appState.cards.map {
                                if (it.id == exp.methodId) it.copy(debt = maxOf(0.0, it.debt - exp.amount)) else it
                            }
                            updateState(
                                appState.copy(
                                    accounts = updatedBanks,
                                    cards = updatedCards,
                                    expenses = appState.expenses.filterNot { it.id == exp.id }
                                )
                            )
                        }
                    )
                } else {
                    AccountsScreen(
                        state = appState,
                        surfaceColor = surfaceColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        borderColor = borderColor,
                        onAddBank = { accountModalType = "bank" },
                        onAddCard = { accountModalType = "card" },
                        onDeleteBank = { id ->
                            updateState(appState.copy(accounts = appState.accounts.filterNot { it.id == id }))
                        },
                        onDeleteCard = { id ->
                            updateState(appState.copy(cards = appState.cards.filterNot { it.id == id }))
                        }
                    )
                }
            }
        }

        if (showExpenseSheet) {
            AddExpenseModal(
                state = appState,
                surfaceColor = surfaceColor,
                textColor = textColor,
                onDismiss = { showExpenseSheet = false },
                onSave = { amount, category, note, methodId, methodName ->
                    val updatedBanks = appState.accounts.map {
                        if (it.id == methodId) it.copy(balance = it.balance - amount) else it
                    }
                    val updatedCards = appState.cards.map {
                        if (it.id == methodId) it.copy(debt = it.debt + amount) else it
                    }
                    val dateStr = SimpleDateFormat("d MMM", Locale("tr", "TR")).format(Date())
                    val newExp = ExpenseItem(
                        amount = amount,
                        category = category,
                        note = note.ifBlank { category },
                        methodId = methodId,
                        methodName = methodName,
                        date = dateStr
                    )
                    updateState(
                        appState.copy(
                            accounts = updatedBanks,
                            cards = updatedCards,
                            expenses = listOf(newExp) + appState.expenses
                        )
                    )
                    showExpenseSheet = false
                }
            )
        }

        if (showSalaryDialog) {
            var salaryText by remember { mutableStateOf(appState.salary.toInt().toString()) }
            AlertDialog(
                onDismissRequest = { showSalaryDialog = false },
                containerColor = surfaceColor,
                title = { Text("Aylık Maaş Tutarı", color = textColor, fontWeight = FontWeight.Bold) },
                text = {
                    OutlinedTextField(
                        value = salaryText,
                        onValueChange = { salaryText = it },
                        label = { Text("Net Maaş (₺)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val newSal = salaryText.toDoubleOrNull() ?: appState.salary
                            updateState(appState.copy(salary = newSal))
                            showSalaryDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryGreen)
                    ) {
                        Text("Güncelle", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSalaryDialog = false }) { Text("İptal", color = mutedColor) }
                }
            )
        }

        if (showProfileSheet) {
            var first by remember { mutableStateOf(appState.profile.firstName) }
            var last by remember { mutableStateOf(appState.profile.lastName) }
            ModalBottomSheet(
                onDismissRequest = { showProfileSheet = false },
                containerColor = surfaceColor
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Text("Profil ve Görünüm", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(primaryGreen.copy(alpha = 0.1f))
                            .padding(12.dp)
                    ) {
                        Text(
                            "🛡️ KVKK & Gizlilik: Bu uygulama internete bağlanmaz. İsim, maaş ve harcama verileriniz yalnızca kendi telefonunuzda şifreli alanda tutulur.",
                            fontSize = 12.sp,
                            color = textColor
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = first,
                        onValueChange = { first = it },
                        label = { Text("Adınız") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = last,
                        onValueChange = { last = it },
                        label = { Text("Soyadınız") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            updateState(appState.copy(profile = UserProfile(first.trim(), last.trim())))
                            showProfileSheet = false
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Kaydet", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        if (accountModalType != null) {
            val isBank = accountModalType == "bank"
            var name by remember { mutableStateOf("") }
            var amount by remember { mutableStateOf("") }
            var limit by remember { mutableStateOf("") }

            ModalBottomSheet(
                onDismissRequest = { accountModalType = null },
                containerColor = surfaceColor
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Text(
                        if (isBank) "Yeni Banka Hesabı" else "Yeni Kredi Kartı",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "🔒 KVKK Gereği: Lütfen IBAN, kart numarası veya T.C. kimlik bilgisi girmeyiniz. Yalnızca takma ad yazınız.",
                        fontSize = 12.sp,
                        color = mutedColor
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (isBank) "Hesap Takma Adı (Örn: Maaş Hesabı)" else "Kart Takma Adı (Örn: Ortak Kart)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text(if (isBank) "Mevcut Bakiye (₺)" else "Güncel Dönem Borcu (₺)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!isBank) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = limit,
                            onValueChange = { limit = it },
                            label = { Text("Toplam Kart Limiti (₺)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val amtVal = amount.toDoubleOrNull() ?: 0.0
                                if (isBank) {
                                    updateState(appState.copy(accounts = appState.accounts + BankAccount(name = name.trim(), balance = amtVal)))
                                } else {
                                    val limVal = limit.toDoubleOrNull() ?: 0.0
                                    updateState(appState.copy(cards = appState.cards + CreditCard(name = name.trim(), debt = amtVal, limit = limVal)))
                                }
                                accountModalType = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Kaydet", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(
    state: AppState,
    surfaceColor: Color,
    textColor: Color,
    mutedColor: Color,
    borderColor: Color,
    onEditSalary: () -> Unit,
    onDeleteExpense: (ExpenseItem) -> Unit
) {
    val totalExpense = state.expenses.sumOf { it.amount }
    val remaining = state.salary - totalExpense
    val totalBank = state.accounts.sumOf { it.balance }
    val ratio = if (state.salary > 0) (totalExpense / state.salary).toFloat().coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text("Kalan Aylık Bütçe", fontSize = 12.sp, color = Color(0xFF94A3B8))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = formatTRY(remaining),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (remaining < 0) Color(0xFFFCA5A5) else Color.White
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable { onEditSalary() }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Maaş: ${formatTRY(state.salary)}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(12.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Toplam Harcama", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text(formatTRY(totalExpense), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFCA5A5))
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Banka Toplam Bakiye", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text(formatTRY(totalBank), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6EE7B7))
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = when {
                            ratio > 0.9f -> Color(0xFFEF4444)
                            ratio > 0.7f -> Color(0xFFF59E0B)
                            else -> Color(0xFF10B981)
                        },
                        trackColor = Color.White.copy(alpha = 0.14f)
                    )

                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Maaşın %${(ratio * 100).toInt()}'ı harcandı", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        Text("${state.expenses.size} işlem", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(surfaceColor)
                    .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Text("Harcama Dağılımı", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textColor)
                Spacer(Modifier.height(14.dp))

                if (totalExpense <= 0.0) {
                    Text("Henüz harcama kaydı bulunmuyor.", fontSize = 13.sp, color = mutedColor)
                } else {
                    val grouped = state.expenses.groupBy { it.category }
                        .mapValues { entry -> entry.value.sumOf { it.amount } }
                        .toList()
                        .sortedByDescending { it.second }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(120.dp)) {
                                var startAngle = -90f
                                val strokeWidth = 18.dp.toPx()
                                grouped.forEach { (cat, value) ->
                                    val sweep = ((value / totalExpense) * 360.0).toFloat()
                                    val color = CategoryColors[cat] ?: Color(0xFF64748B)
                                    drawArc(
                                        color = color,
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                    )
                                    startAngle += sweep
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Toplam", fontSize = 10.sp, color = mutedColor)
                                Text(formatTRY(totalExpense), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                            }
                        }

                        Spacer(Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            grouped.forEach { (cat, value) ->
                                val pct = ((value / totalExpense) * 100).toInt()
                                val dotColor = CategoryColors[cat] ?: Color(0xFF64748B)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor))
                                        Spacer(Modifier.width(8.dp))
                                        Text(cat, fontSize = 12.sp, color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("%$pct", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Harcama Geçmişi", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textColor)
        }

        if (state.expenses.isEmpty()) {
            item {
                Text("Ortadaki + butonuna dokunarak ilk harcamanı ekleyebilirsin.", fontSize = 13.sp, color = mutedColor)
            }
        } else {
            items(state.expenses, key = { it.id }) { exp ->
                val catColor = CategoryColors[exp.category] ?: Color(0xFF64748B)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(surfaceColor)
                        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(catColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.size(12.dp).clip(CircleShape).background(catColor))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(exp.note, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = textColor)
                            Text("${exp.category} • ${exp.methodName} • ${exp.date}", fontSize = 11.sp, color = mutedColor)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("-${formatTRY(exp.amount)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFEF4444))
                        IconButton(onClick = { onDeleteExpense(exp) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Sil", tint = mutedColor, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountsScreen(
    state: AppState,
    surfaceColor: Color,
    textColor: Color,
    mutedColor: Color,
    borderColor: Color,
    onAddBank: () -> Unit,
    onAddCard: () -> Unit,
    onDeleteBank: (String) -> Unit,
    onDeleteCard: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Banka Hesapları", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                TextButton(onClick = onAddBank) {
                    Text("+ Hesap Ekle", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }
        }

        items(state.accounts, key = { it.id }) { bank ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(surfaceColor)
                    .border(1.dp, borderColor, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("BANKA HESABI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B82F6))
                    Text(
                        "Kaldır",
                        fontSize = 12.sp,
                        color = mutedColor,
                        modifier = Modifier.clickable { onDeleteBank(bank.id) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(bank.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textColor)
                Text(formatTRY(bank.balance), fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, color = textColor)
                Text("Güncel Kullanılabilir Bakiye", fontSize = 12.sp, color = mutedColor)
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Kredi Kartları", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                TextButton(onClick = onAddCard) {
                    Text("+ Kart Ekle", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }
        }

        items(state.cards, key = { it.id }) { card ->
            val avail = maxOf(0.0, card.limit - card.debt)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(surfaceColor)
                    .border(1.dp, borderColor, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("KREDİ KARTI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6))
                    Text(
                        "Kaldır",
                        fontSize = 12.sp,
                        color = mutedColor,
                        modifier = Modifier.clickable { onDeleteCard(card.id) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(card.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textColor)
                Text(formatTRY(card.debt), fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, color = Color(0xFFEF4444))
                Text("Güncel Borç • Kalan Limit: ${formatTRY(avail)}", fontSize = 12.sp, color = mutedColor)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseModal(
    state: AppState,
    surfaceColor: Color,
    textColor: Color,
    onDismiss: () -> Unit,
    onSave: (Double, String, String, String, String) -> Unit
) {
    val categories = CategoryColors.keys.toList()
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var note by remember { mutableStateOf("") }

    val methods = remember(state) {
        buildList {
            add(Triple("cash", "Nakit", "Nakit"))
            state.accounts.forEach { add(Triple(it.id, "${it.name} (${formatTRY(it.balance)})", it.name)) }
            state.cards.forEach { add(Triple(it.id, "${it.name} (Borç: ${formatTRY(it.debt)})", it.name)) }
        }
    }
    var selectedMethod by remember { mutableStateOf(methods.first()) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = surfaceColor) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text("Yeni Harcama Ekle", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Tutar (₺)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            Text("Kategori", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textColor)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.take(3).forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.sp, maxLines = 1) }
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.drop(3).forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.sp, maxLines = 1) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Açıklama (İsteğe bağlı)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            Text("Ödeme Yöntemi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textColor)
            Spacer(Modifier.height(6.dp))
            methods.forEach { m ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedMethod = m }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selectedMethod.first == m.first, onClick = { selectedMethod = m })
                    Text(m.second, color = textColor, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull()
                    if (amt != null && amt > 0) {
                        onSave(amt, selectedCategory, note.trim(), selectedMethod.first, selectedMethod.third)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Harcamayı Kaydet", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
