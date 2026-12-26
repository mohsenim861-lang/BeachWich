Kotlin

package com.beachwich.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class Order(val title: String, val amount: Long, val cost: Long, val count: Int)
data class Expense(val title: String, val amount: Long)
data class Stock(val title: String, val quantity: String)

class MainActivity : ComponentActivity() {
    private val prefs by lazy {
        getSharedPreferences("beachwich_data", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val orders = remember {
                mutableStateListOf<Order>().apply { addAll(loadOrders()) }
            }
            val expenses = remember {
                mutableStateListOf<Expense>().apply { addAll(loadExpenses()) }
            }
            val stocks = remember {
                mutableStateListOf<Stock>().apply { addAll(loadStocks()) }
            }
            var tab by remember { mutableIntStateOf(0) }

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = androidx.compose.ui.graphics.Color(0xFF087E8B),
                    secondary = androidx.compose.ui.graphics.Color(0xFFFF5A5F),
                    background = androidx.compose.ui.graphics.Color(0xFFFFFBF4)
                )
            ) {
                Scaffold(
                    topBar = {
                        TopAppBarCompat("BEACH WICH", "مدیریت فست‌فود")
                    },
                    bottomBar = {
                        NavigationBar {
                            listOf("گزارش", "سفارش‌ها", "هزینه‌ها", "موجودی")
                                .forEachIndexed { i, label ->
                                    NavigationBarItem(
                                        selected = tab == i,
                                        onClick = { tab = i },
                                        icon = {
                                            Icon(
                                                when (i) {
                                                    0 -> Icons.Default.Assessment
                                                    1 -> Icons.Default.ReceiptLong
                                                    2 -> Icons.Default.Payments
                                                    else -> Icons.Default.Inventory
                                                },
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) }
                                    )
                                }
                        }
                    }
                ) { padding ->
                    Box(
                        Modifier
                            .padding(padding)
                            .fillMaxSize()
                    ) {
                        when (tab) {
                            0 -> Dashboard(orders, expenses, stocks)
                            1 -> OrdersScreen(orders) { saveOrders(orders) }
                            2 -> ExpensesScreen(expenses) { saveExpenses(expenses) }
                            else -> StockScreen(stocks) { saveStocks(stocks) }
                        }
                    }
                }
            }
        }
    }

    private fun loadOrders(): List<Order> = runCatching {
        val a = JSONArray(prefs.getString("orders", "[]"))
        (0 until a.length()).map {
            val o = a.getJSONObject(it)
            Order(
                o.getString("title"),
                o.getLong("amount"),
                o.getLong("cost"),
                o.getInt("count")
            )
        }
    }.getOrDefault(emptyList())

    private fun saveOrders(v: List<Order>) {
        val a = JSONArray()
        v.forEach {
            a.put(
                JSONObject()
                    .put("title", it.title)
                    .put("amount", it.amount)
                    .put("cost", it.cost)
                    .put("count", it.count)
            )
        }
        prefs.edit().putString("orders", a.toString()).apply()
    }

    private fun loadExpenses(): List<Expense> = runCatching {
        val a = JSONArray(prefs.getString("expenses", "[]"))
        (0 until a.length()).map {
            Expense(
                a.getJSONObject(it).getString("title"),
                a.getJSONObject(it).getLong("amount")
            )
        }
    }.getOrDefault(emptyList())

    private fun saveExpenses(v: List<Expense>) {
        val a = JSONArray()
        v.forEach {
            a.put(
                JSONObject()
                    .put("title", it.title)
                    .put("amount", it.amount)
            )
        }
        prefs.edit().putString("expenses", a.toString()).apply()
    }

    private fun loadStocks(): List<Stock> = runCatching {
        val a = JSONArray(prefs.getString("stocks", "[]"))
        (0 until a.length()).map {
            Stock(
                a.getJSONObject(it).getString("title"),
                a.getJSONObject(it).getString("quantity")
            )
        }
    }.getOrDefault(emptyList())

    private fun saveStocks(v: List<Stock>) {
        val a = JSONArray()
        v.forEach {
            a.put(
                JSONObject()
                    .put("title", it.title)
                    .put("quantity", it.quantity)
            )
        }
        prefs.edit().putString("stocks", a.toString()).apply()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarCompat(title: String, subtitle: String) {
    TopAppBar(
        title = {
            Column {
                Text(title, fontWeight = FontWeight.Black)
                Text(subtitle, style = MaterialTheme.typography.labelSmall)
            }
        }
    )
}

@Composable
fun Dashboard(
    orders: List<Order>,
    expenses: List<Expense>,
    stocks: List<Stock>
) {
    val sales = orders.sumOf { it.amount * it.count }
    val productCosts = orders.sumOf { it.cost * it.count }
    val expenseTotal = expenses.sumOf { it.amount }
    val profit = sales - productCosts - expenseTotal

    LazyColumn(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "داشبورد فروش",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        item { MetricCard("فروش ثبت‌شده", sales, "تومان") }
        item { MetricCard("هزینه مواد اولیه سفارش‌ها", productCosts, "تومان") }
        item { MetricCard("هزینه‌های جانبی", expenseTotal, "تومان") }
        item { MetricCard("سود تقریبی", profit, "تومان", profit >= 0) }
        item { Text("تعداد سفارش‌ها: ${orders.sumOf { it.count }}") }
        item { Text("اقلام موجودی ثبت‌شده: ${stocks.size}") }
        item {
            Text(
                "توجه: سود بر اساس بهای تمام‌شده‌ای است که هنگام ثبت هر سفارش وارد می‌کنی؛ موجودی به‌صورت دستی مدیریت می‌شود.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun MetricCard(
    label: String,
    value: Long,
    unit: String,
    positive: Boolean = true
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${value.money()} $unit",
                style = MaterialTheme.typography.headlineSmall,
                color = if (positive) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun OrdersScreen(items: MutableList<Order>, save: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("1") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "ثبت سفارش",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            name,
            { name = it },
            label = { Text("نام غذا / سفارش") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(price, { price = it }, "قیمت فروش", Modifier.weight(1f))
            NumberField(cost, { cost = it }, "بهای مواد", Modifier.weight(1f))
            NumberField(count, { count = it }, "تعداد", Modifier.weight(1f))
        }

        Button(
            onClick = {
                val p = price.toLongOrNull()
                val c = cost.toLongOrNull()
                val n = count.toIntOrNull()

                if (name.isNotBlank() && p != null && c != null && n != null && n > 0) {
                    items.add(0, Order(name.trim(), p, c, n))
                    save()
                    name = ""
                    price = ""
                    cost = ""
                    count = "1"
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("ثبت سفارش")
        }

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            lazyItems(items.toList()) { order ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${order.title} × ${order.count}",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "فروش: ${(order.amount * order.count).money()} | مواد: ${(order.cost * order.count).money()} تومان"
                            )
                        }
                        IconButton(
                            onClick = {
                                items.remove(order)
                                save()
                            }
                        ) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpensesScreen(items: MutableList<Expense>, save: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "ثبت هزینه‌ها",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            name,
            { name = it },
            label = { Text("عنوان هزینه (اجاره، برق، خرید...)") },
            modifier = Modifier.fillMaxWidth()
        )

        NumberField(amount, { amount = it }, "مبلغ به تومان")

        Button(
            onClick = {
                val a = amount.toLongOrNull()
                if (name.isNotBlank() && a != null && a > 0) {
                    items.add(0, Expense(name, a))
                    save()
                    name = ""
                    amount = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ثبت هزینه")
        }

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        LazyColumn {
            lazyItems(items.toList()) { e ->
                ListItem(
                    headlineContent = { Text(e.title) },
                    supportingContent = { Text("${e.amount.money()} تومان") },
                    trailingContent = {
                        IconButton(
                            onClick = {
                                items.remove(e)
                                save()
                            }
                        ) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun StockScreen(items: MutableList<Stock>, save: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "موجودی مواد اولیه",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            name,
            { name = it },
            label = { Text("نام کالا (نان، پنیر، گوشت...)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            quantity,
            { quantity = it },
            label = { Text("مقدار / واحد (مثلاً ۵ کیلو)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (name.isNotBlank() && quantity.isNotBlank()) {
                    items.add(0, Stock(name, quantity))
                    save()
                    name = ""
                    quantity = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("افزودن به موجودی")
        }

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        LazyColumn {
            lazyItems(items.toList()) { s ->
                ListItem(
                    headlineContent = { Text(s.title) },
                    supportingContent = { Text("موجودی: ${s.quantity}") },
                    trailingContent = {
                        IconButton(
                            onClick = {
                                items.remove(s)
                                save()
                            }
                        ) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun NumberField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value,
        onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

fun Long.money(): String = "%,d".format(this)
