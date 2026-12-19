package ir.andromaxiran.tarazino

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF14233B)
private val Mint = Color(0xFF18A879)
private val Page = Color(0xFFF4F7FA)
private data class Tx(val title: String, val amount: Long, val income: Boolean, val category: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TarazinoApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarazinoApp() {
    var transactions by remember { mutableStateOf(listOf(Tx("حقوق ماهانه", 28000000, true, "درآمد"), Tx("خرید روزانه", 850000, false, "خرید"), Tx("قبض و خدمات", 420000, false, "قبوض"))) }
    var showAdd by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var income by remember { mutableStateOf(false) }
    val balance = transactions.sumOf { if (it.income) it.amount else -it.amount }
    val totalIncome = transactions.filter { it.income }.sumOf { it.amount }
    val totalExpense = transactions.filter { !it.income }.sumOf { it.amount }

    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Mint, background = Page)) {
        CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Scaffold(containerColor = Page, topBar = {
                TopAppBar(title = { Text("ترازینو", fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                    actions = { Text("مدیریت مالی هوشمند", modifier = Modifier.padding(end = 16.dp), color = Color.Gray, fontSize = 12.sp) })
            }, floatingActionButton = {
                FloatingActionButton(onClick = { showAdd = true }, containerColor = Mint, contentColor = Color.White) { Icon(Icons.Default.Add, "ثبت تراکنش") }
            }, bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.AccountBalanceWallet, null) }, label = { Text("خانه") })
                    NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.ReceiptLong, null) }, label = { Text("تراکنش‌ها") })
                    NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.Insights, null) }, label = { Text("تحلیل مالی") })
                }
            }) { padding ->
                LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(22.dp)) {
                                Text("موجودی کل", color = Color.White.copy(alpha = .75f), fontSize = 14.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("${balance.toString().reversed().chunked(3).joinToString(",").reversed()} تومان", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(20.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column { Text("درآمد", color = Color(0xFF9DE7C9)); Text("${totalIncome} تومان", color = Color.White, fontWeight = FontWeight.SemiBold) }
                                    Column { Text("هزینه", color = Color(0xFFFFB7B7)); Text("${totalExpense} تومان", color = Color.White, fontWeight = FontWeight.SemiBold) }
                                }
                            }
                        }
                    }
                    item { Text("آخرین تراکنش‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy) }
                    items(transactions.reversed()) { tx ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(44.dp).background(if (tx.income) Color(0xFFE2F7EF) else Color(0xFFFFECEC), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                    Text(if (tx.income) "＋" else "−", color = if (tx.income) Mint else Color(0xFFD85B5B), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text(tx.title, fontWeight = FontWeight.SemiBold, color = Navy); Text(tx.category, color = Color.Gray, fontSize = 12.sp) }
                                Text("${if (tx.income) "+" else "−"}${tx.amount} تومان", color = if (tx.income) Mint else Color(0xFFD85B5B), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
            if (showAdd) AlertDialog(onDismissRequest = { showAdd = false }, title = { Text("ثبت تراکنش") }, text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان") }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("مبلغ به تومان") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) { Text("هزینه"); Switch(checked = income, onCheckedChange = { income = it }); Text("درآمد") }
                }
            }, confirmButton = { TextButton(onClick = { val n = amount.toLongOrNull(); if (title.isNotBlank() && n != null && n > 0) { transactions = transactions + Tx(title, n, income, if (income) "درآمد" else "هزینه"); title = ""; amount = ""; income = false; showAdd = false } }) { Text("ثبت") } }, dismissButton = { TextButton(onClick = { showAdd = false }) { Text("انصراف") } })
        }
    }
}
