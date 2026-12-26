
package com.beachwich.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("beachwich", MODE_PRIVATE)

        setContent {

            var orders: List<Order> by remember {
                mutableStateOf(
                    prefs.getString("orders", "")
                        .orEmpty()
                        .split("|")
                        .filter { it.isNotBlank() }
                        .mapNotNull { row ->
                            val p = row.split(";")
                            if (p.size == 4) {
                                Order(
                                    name = p[0],
                                    price = p[1].toIntOrNull() ?: 0,
                                    cost = p[2].toIntOrNull() ?: 0,
                                    qty = p[3].toIntOrNull() ?: 0
                                )
                            } else null
                        }
                )
            }

            var expenses: List<Expense> by remember {
                mutableStateOf(
                    prefs.getString("expenses", "")
                        .orEmpty()
                        .split("|")
                        .filter { it.isNotBlank() }
                        .mapNotNull { row ->
                            val p = row.split(";")
                            if (p.size == 2) {
                                Expense(
                                    name = p[0],
                                    amount = p[1].toIntOrNull() ?: 0
                                )
                            } else null
                        }
                )
            }

            var tab by remember { mutableIntStateOf(0) }

            var name by remember { mutableStateOf("") }
            var price by remember { mutableStateOf("") }
            var cost by remember { mutableStateOf("") }
            var qty by remember { mutableStateOf("1") }

            var expenseName by remember { mutableStateOf("") }
            var expenseAmount by remember { mutableStateOf("") }

            val sales = orders.sumOf {
                it.price.toLong() * it.qty.toLong()
            }

            val costs = orders.sumOf {
                it.cost.toLong() * it.qty.toLong()
            }

            val totalExpenses = expenses.sumOf {
                it.amount.toLong()
            }

            val profit = sales - costs - totalExpenses

            MaterialTheme {

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Beach Wich") }
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            val labels = listOf(
                                "سفارش‌ها",
                                "هزینه‌ها",
                                "گزارش"
                            )

                            val icons = listOf("🛒", "💰", "📊")

                            labels.forEachIndexed { index, label ->
                                NavigationBarItem(
                                    selected = tab == index,
                                    onClick = { tab = index },
                                    icon = { Text(icons[index]) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                ) { padding ->

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        if (tab == 0) {

                            item {
                                Text(
                                    "ثبت سفارش جدید",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("نام محصول") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = price,
                                    onValueChange = { price = it },
                                    label = { Text("قیمت فروش") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = cost,
                                    onValueChange = { cost = it },
                                    label = { Text("هزینه مواد اولیه") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = qty,
                                    onValueChange = { qty = it },
                                    label = { Text("تعداد") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            item {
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
                                            val updated: List<Order> =
                                                orders + Order(
                                                    name.trim(), p, c, q
                                                )

                                            orders = updated

                                            prefs.edit()
                                                .putString(
                                                    "orders",
                                                    updated.joinToString("|") {
                                                        "${it.name};${it.price};${it.cost};${it.qty}"
                                                    }
                                                )
                                                .apply()

                                            name = ""
                                            price = ""
                                            cost = ""
                                            qty = "1"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("ثبت سفارش")
                                }
                            }

                            item {
                                Text(
                                    "لیست سفارش‌ها",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            items(orders) { order ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text("${order.name} × ${order.qty}")
                                        Text(
                                            "فروش: ${order.price.toLong() * order.qty.toLong()} تومان"
                                        )
                                        Text(
                                            "هزینه مواد: ${order.cost.toLong() * order.qty.toLong()} تومان"
                                        )
                                    }
                                }
                            }
                        }

                        if (tab == 1) {

                            item {
                                Text(
                                    "ثبت هزینه",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = expenseName,
                                    onValueChange = { expenseName = it },
                                    label = { Text("عنوان هزینه") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = expenseAmount,
                                    onValueChange = { expenseAmount = it },
                                    label = { Text("مبلغ هزینه") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            item {
                                Button(
                                    onClick = {
                                        val amount =
                                            expenseAmount.toIntOrNull()

                                        if (
                                            expenseName.isNotBlank() &&
                                            amount != null &&
                                            amount > 0
                                        ) {
                                            val updated: List<Expense> =
                                                expenses + Expense(
                                                    expenseName.trim(), amount
                                                )

                                            expenses = updated

                                            prefs.edit()
                                                .putString(
                                                    "expenses",
                                                    updated.joinToString("|") {
                                                        "${it.name};${it.amount}"
                                                    }
                                                )
                                                .apply()

                                            expenseName = ""
                                            expenseAmount = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("ثبت هزینه")
                                }
                            }

                            item {
                                Text(
                                    "لیست هزینه‌ها",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            items(expenses) { expense ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "${expense.name}: ${expense.amount} تومان",
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (tab == 2) {

                            item {
                                Text(
                                    "گزارش کسب‌وکار",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }

                            item {
                                Text("تعداد سفارش‌ها: ${orders.size}")
                            }

                            item {
                                Text("فروش کل: $sales تومان")
                            }

                            item {
                                Text("هزینه مواد اولیه: $costs تومان")
                            }

                            item {
                                Text("هزینه‌های جانبی: $totalExpenses تومان")
                            }

                            item {
                                HorizontalDivider()
                            }

                            item {
                                Text(
                                    "سود تقریبی: $profit تومان",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
