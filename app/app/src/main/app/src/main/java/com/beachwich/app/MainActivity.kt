
package com.beachwich.app

import android.os.Bundle
import android.content.SharedPreferences
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

data class Order(
    val name: String,
    val price: Int,
    val cost: Int,
    val qty: Int
)

data class Expense(
    val name: String,
    val amount: Int
)

fun loadOrders(prefs: SharedPreferences): List<Order> {
    val result = mutableListOf<Order>()
    val saved = prefs.getString("orders", "") ?: ""

    for (line in saved.split("|")) {
        val p = line.split(";")
        if (p.size == 4) {
            val price = p[1].toIntOrNull()
            val cost = p[2].toIntOrNull()
            val qty = p[3].toIntOrNull()

            if (price != null && cost != null && qty != null) {
                result.add(Order(p[0], price, cost, qty))
            }
        }
    }
    return result
}

fun loadExpenses(prefs: SharedPreferences): List<Expense> {
    val result = mutableListOf<Expense>()
    val saved = prefs.getString("expenses", "") ?: ""

    for (line in saved.split("|")) {
        val p = line.split(";")
        if (p.size == 2) {
            val amount = p[1].toIntOrNull()
            if (amount != null) {
                result.add(Expense(p[0], amount))
            }
        }
    }
    return result
}

fun saveOrders(prefs: SharedPreferences, orders: List<Order>) {
    val saved = orders.joinToString("|") { order ->
        "${order.name};${order.price};${order.cost};${order.qty}"
    }
    prefs.edit().putString("orders", saved).apply()
}

fun saveExpenses(prefs: SharedPreferences, expenses: List<Expense>) {
    val saved = expenses.joinToString("|") { expense ->
        "${expense.name};${expense.amount}"
    }
    prefs.edit().putString("expenses", saved).apply()
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("beachwich", MODE_PRIVATE)

        setContent {

            var orders by remember {
                mutableStateOf(loadOrders(prefs))
            }

            var expenses by remember {
                mutableStateOf(loadExpenses(prefs))
            }

            var tab by remember { mutableIntStateOf(0) }

            var name by remember { mutableStateOf("") }
            var price by remember { mutableStateOf("") }
            var cost by remember { mutableStateOf("") }
            var qty by remember { mutableStateOf("1") }

            var expenseName by remember { mutableStateOf("") }
            var expenseAmount by remember { mutableStateOf("") }

            var message by remember { mutableStateOf("") }

            var sales = 0L
            var costs = 0L
            var extra = 0L

            for (order in orders) {
                sales += order.price.toLong() * order.qty.toLong()
                costs += order.cost.toLong() * order.qty.toLong()
            }

            for (expense in expenses) {
                extra += expense.amount.toLong()
            }

            val profit = sales - costs - extra

            MaterialTheme {

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            val labels = listOf(
                                "سفارش‌ها",
                                "هزینه‌ها",
                                "گزارش"
                            )

                            val icons = listOf("🛒", "💰", "📊")

                            for (i in labels.indices) {
                                NavigationBarItem(
                                    selected = tab == i,
                                    onClick = {
                                        tab = i
                                        message = ""
                                    },
                                    icon = { Text(icons[i]) },
                                    label = { Text(labels[i]) }
                                )
                            }
                        }
                    }
                ) { padding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            "BEACH WICH",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Text("مدیریت فروش و حسابداری")

                        if (tab == 0) {

                            Text(
                                "ثبت سفارش جدید",
                                style = MaterialTheme.typography.titleLarge
                            )

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("نام محصول") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = price,
                                onValueChange = { price = it },
                                label = { Text("قیمت فروش") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = cost,
                                onValueChange = { cost = it },
                                label = { Text("هزینه مواد اولیه") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = qty,
                                onValueChange = { qty = it },
                                label = { Text("تعداد") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    val p = price.toIntOrNull()
                                    val c = cost.toIntOrNull()
                                    val q = qty.toIntOrNull()

                                    if (
                                        name.isNotBlank() &&
                                        p != null && p > 0 &&
                                        c != null && c >= 0 &&
                                        q != null && q > 0
                                    ) {
                                        val updated = orders.toMutableList()
                                        updated.add(Order(name, p, c, q))
                                        orders = updated.toList()

                                        saveOrders(prefs, orders)

                                        name = ""
                                        price = ""
                                        cost = ""
                                        qty = "1"
                                        message = "سفارش ثبت شد"
                                    } else {
                                        message = "اطلاعات را بررسی کنید"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("ثبت سفارش")
                            }

                            Text(message)

                            Text(
                                "فهرست سفارش‌ها",
                                style = MaterialTheme.typography.titleLarge
                            )

                            for ((index, order) in orders.withIndex()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text("${order.name} × ${order.qty}")
                                        Text(
                                            "فروش: ${order.price.toLong() * order.qty} تومان"
                                        )
                                        Text(
                                            "هزینه مواد: ${order.cost.toLong() * order.qty} تومان"
                                        )

                                        Button(
                                            onClick = {
                                                val updated = orders.toMutableList()
                                                updated.removeAt(index)
                                                orders = updated.toList()
                                                saveOrders(prefs, orders)
                                            }
                                        ) {
                                            Text("حذف سفارش")
                                        }
                                    }
                                }
                            }
                        }

                        if (tab == 1) {

                            Text(
                                "ثبت هزینه جدید",
                                style = MaterialTheme.typography.titleLarge
                            )

                            OutlinedTextField(
                                value = expenseName,
                                onValueChange = { expenseName = it },
                                label = { Text("عنوان هزینه") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = expenseAmount,
                                onValueChange = { expenseAmount = it },
                                label = { Text("مبلغ هزینه") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    val amount = expenseAmount.toIntOrNull()

                                    if (
                                        expenseName.isNotBlank() &&
                                        amount != null && amount > 0
                                    ) {
                                        val updated = expenses.toMutableList()
                                        updated.add(Expense(expenseName, amount))
                                        expenses = updated.toList()

                                        saveExpenses(prefs, expenses)

                                        expenseName = ""
                                        expenseAmount = ""
                                        message = "هزینه ثبت شد"
                                    } else {
                                        message = "اطلاعات را بررسی کنید"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("ثبت هزینه")
                            }

                            Text(message)

                            Text(
                                "فهرست هزینه‌ها",
                                style = MaterialTheme.typography.titleLarge
                            )

                            for ((index, expense) in expenses.withIndex()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(expense.name)
                                        Text("${expense.amount} تومان")

                                        Button(
                                            onClick = {
                                                val updated = expenses.toMutableList()
                                                updated.removeAt(index)
                                                expenses = updated.toList()
                                                saveExpenses(prefs, expenses)
                                            }
                                        ) {
                                            Text("حذف هزینه")
                                        }
                                    }
                                }
                            }
                        }

                        if (tab == 2) {

                            Text(
                                "گزارش مالی Beach Wich",
                                style = MaterialTheme.typography.titleLarge
                            )

                            ReportCard("فروش کل", sales)
                            ReportCard("هزینه مواد اولیه", costs)
                            ReportCard("هزینه‌های جانبی", extra)
                            ReportCard("سود تقریبی", profit)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportCard(title: String, amount: Long) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(title)
            Text(
                "$amount تومان",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
