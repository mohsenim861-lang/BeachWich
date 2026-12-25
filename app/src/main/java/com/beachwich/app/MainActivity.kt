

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("beachwich", MODE_PRIVATE)

        setContent {
            var orders by remember {
                mutableStateOf(
                    prefs.getString("orders", "")
                        ?.split("|")
                        ?.filter { it.isNotBlank() }
                        ?.mapNotNull {
                            val p = it.split(";")
                            if (p.size == 4) Order(
                                p[0],
                                p[1].toIntOrNull() ?: 0,
                                p[2].toIntOrNull() ?: 0,
                                p[3].toIntOrNull() ?: 0
                            ) else null
                        } ?: emptyList()
                )
            }

            var expenses by remember {
                mutableStateOf(
                    prefs.getString("expenses", "")
                        ?.split("|")
                        ?.filter { it.isNotBlank() }
                        ?.mapNotNull {
                            val p = it.split(";")
                            if (p.size == 2) Expense(
                                p[0],
                                p[1].toIntOrNull() ?: 0
                            ) else null
                        } ?: emptyList()
                )
            }

            var tab by remember { mutableIntStateOf(0) }
            var name by remember { mutableStateOf("") }
            var price by remember { mutableStateOf("") }
            var cost by remember { mutableStateOf("") }
            var qty by remember { mutableStateOf("1") }
            var expenseName by remember { mutableStateOf("") }
            var expenseAmount by remember { mutableStateOf("") }

            val sales = orders.sumOf { it.price * it.qty }
            val costs = orders.sumOf { it.cost * it.qty }
            val totalExpenses = expenses.sumOf { it.amount }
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
                            listOf("سفارش‌ها", "هزینه‌ها", "گزارش")
                                .forEachIndexed { i, label ->
                                    NavigationBarItem(
                                        selected = tab == i,
                                        onClick = { tab = i },
                                        icon = {
                                            Text(
                                                listOf("🛒", "💰", "📊")[i]
                                            )
                                        },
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
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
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
                                            p != null && c != null &&
                                            q != null && q > 0
                                        ) {
                                            orders = orders + Order(
                                                name, p, c, q
                                            )

                                            prefs.edit().putString(
                                                "orders",
                                                orders.joinToString("|") {
                                                    "${it.name};${it.price};${it.cost};${it.qty}"
                                                }
                                            ).apply()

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

                            items(orders) { order ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        Modifier.padding(12.dp)
                                    ) {
                                        Text("${order.name} × ${order.qty}")
                                        Text("فروش: ${order.price * order.qty}")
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
                                            amount != null && amount > 0
                                        ) {
                                            expenses =
                                                expenses + Expense(
                                                    expenseName, amount
                                                )

                                            prefs.edit().putString(
                                                "expenses",
                                                expenses.joinToString("|") {
                                                    "${it.name};${it.amount}"
                                                }
                                            ).apply()

                                            expenseName = ""
                                            expenseAmount = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("ثبت هزینه")
                                }
                            }

                            items(expenses) { expense ->
                                Text(
                                    "${expense.name}: ${expense.amount}"
                                )
                            }
                        }

                        if (tab == 2) {
                            item {
                                Text(
                                    "گزارش کسب‌وکار",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }

                            item { Text("فروش کل: $sales تومان") }
                            item { Text("هزینه مواد اولیه: $costs تومان") }
                            item { Text("هزینه‌های جانبی: $totalExpenses تومان") }

                            item { HorizontalDivider() }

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
