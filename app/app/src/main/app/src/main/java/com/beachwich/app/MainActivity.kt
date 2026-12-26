
package com.beachwich.app

import android.os.Bundle
import android.content.Context
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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

private fun encode(value: String): String {
    return Base64.encodeToString(
        value.toByteArray(Charsets.UTF_8),
        Base64.NO_WRAP
    )
}

private fun decode(value: String): String {
    return String(
        Base64.decode(value, Base64.NO_WRAP),
        Charsets.UTF_8
    )
}

private fun loadOrders(context: Context): List<Order> {
    val prefs = context.getSharedPreferences("beachwich", Context.MODE_PRIVATE)
    val saved = prefs.getString("orders", "") ?: ""

    return saved.lines().mapNotNull { line ->
        try {
            val parts = line.split("|")
            if (parts.size != 4) return@mapNotNull null

            Order(
                decode(parts[0]),
                parts[1].toInt(),
                parts[2].toInt(),
                parts[3].toInt()
            )
        } catch (e: Exception) {
            null
        }
    }
}

private fun loadExpenses(context: Context): List<Expense> {
    val prefs = context.getSharedPreferences("beachwich", Context.MODE_PRIVATE)
    val saved = prefs.getString("expenses", "") ?: ""

    return saved.lines().mapNotNull { line ->
        try {
            val parts = line.split("|")
            if (parts.size != 2) return@mapNotNull null

            Expense(
                decode(parts[0]),
                parts[1].toInt()
            )
        } catch (e: Exception) {
            null
        }
    }
}

private fun saveOrders(context: Context, orders: List<Order>) {
    val saved = orders.joinToString("\n") {
        "${encode(it.name)}|${it.price}|${it.cost}|${it.qty}"
    }

    context.getSharedPreferences("beachwich", Context.MODE_PRIVATE)
        .edit()
        .putString("orders", saved)
        .apply()
}

private fun saveExpenses(context: Context, expenses: List<Expense>) {
    val saved = expenses.joinToString("\n") {
        "${encode(it.name)}|${it.amount}"
    }

    context.getSharedPreferences("beachwich", Context.MODE_PRIVATE)
        .edit()
        .putString("expenses", saved)
        .apply()
}

private fun totalSales(orders: List<Order>): Int {
    var total = 0
    for (order in orders) {
        total += order.price * order.qty
    }
    return total
}

private fun totalCosts(orders: List<Order>): Int {
    var total = 0
    for (order in orders) {
        total += order.cost * order.qty
    }
    return total
}

private fun totalExpenses(expenses: List<Expense>): Int {
    var total = 0
    for (expense in expenses) {
        total += expense.amount
    }
    return total
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                BeachWichApp()
            }
        }
    }
}

@Composable
fun BeachWichApp() {
    val context = LocalContext.current

    val orders = remember {
        mutableStateOf(loadOrders(context))
    }

    val expenses = remember {
        mutableStateOf(loadExpenses(context))
    }

    val tab = remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "BEACH WICH",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("مدیریت فروش و حسابداری")

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Button(
                onClick = { tab.intValue = 0 },
                modifier = Modifier.weight(1f)
            ) {
                Text("سفارش‌ها")
            }

            Button(
                onClick = { tab.intValue = 1 },
                modifier = Modifier.weight(1f)
            ) {
                Text("هزینه‌ها")
            }

            Button(
                onClick = { tab.intValue = 2 },
                modifier = Modifier.weight(1f)
            ) {
                Text("گزارش")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (tab.intValue) {

            0 -> {
                OrderScreen(
                    orders.value,
                    onAdd = { order ->
                        val updated = orders.value.toMutableList()
                        updated.add(order)
                        orders.value = updated
                        saveOrders(context, updated)
                    },
                    onDelete = { index ->
                        val updated = orders.value.toMutableList()
                        updated.removeAt(index)
                        orders.value = updated
                        saveOrders(context, updated)
                    }
                )
            }

            1 -> {
                ExpenseScreen(
                    expenses.value,
                    onAdd = { expense ->
                        val updated = expenses.value.toMutableList()
                        updated.add(expense)
                        expenses.value = updated
                        saveExpenses(context, updated)
                    },
                    onDelete = { index ->
                        val updated = expenses.value.toMutableList()
                        updated.removeAt(index)
                        expenses.value = updated
                        saveExpenses(context, updated)
                    }
                )
            }

            2 -> {
                ReportScreen(
                    orders.value,
                    expenses.value
                )
            }
        }
    }
}

@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            onValueChange(input.filter { it.isDigit() })
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun OrderScreen(
    orders: List<Order>,
    onAdd: (Order) -> Unit,
    onDelete: (Int) -> Unit
) {
    val name = remember { mutableStateOf("") }
    val price = remember { mutableStateOf("") }
    val cost = remember { mutableStateOf("") }
    val qty = remember { mutableStateOf("1") }
    val message = remember { mutableStateOf("") }

    Text("ثبت سفارش جدید", style = MaterialTheme.typography.titleLarge)

    OutlinedTextField(
        value = name.value,
        onValueChange = { name.value = it },
        label = { Text("نام محصول") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    NumberField(price.value, { price.value = it }, "قیمت فروش")
    NumberField(cost.value, { cost.value = it }, "هزینه مواد اولیه")
    NumberField(qty.value, { qty.value = it }, "تعداد")

    Button(
        onClick = {
            val p = price.value.toIntOrNull() ?: 0
            val c = cost.value.toIntOrNull() ?: 0
            val q = qty.value.toIntOrNull() ?: 0

            if (
                name.value.isNotBlank() &&
                p > 0 &&
                c >= 0 &&
                q > 0
            ) {
                onAdd(Order(name.value, p, c, q))

                name.value = ""
                price.value = ""
                cost.value = ""
                qty.value = "1"
                message.value = "سفارش ثبت شد"
            } else {
                message.value = "اطلاعات را درست وارد کنید"
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("ثبت سفارش")
    }

    Text(message.value)

    Spacer(modifier = Modifier.height(20.dp))

    Text("فهرست سفارش‌ها", style = MaterialTheme.typography.titleLarge)

    for ((index, order) in orders.withIndex()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(order.name)
                Text("تعداد: ${order.qty}")
                Text("فروش: ${order.price * order.qty} تومان")
                Text("هزینه مواد: ${order.cost * order.qty} تومان")

                Button(
                    onClick = { onDelete(index) }
                ) {
                    Text("حذف")
                }
            }
        }
    }
}

@Composable
fun ExpenseScreen(
    expenses: List<Expense>,
    onAdd: (Expense) -> Unit,
    onDelete: (Int) -> Unit
) {
    val name = remember { mutableStateOf("") }
    val amount = remember { mutableStateOf("") }
    val message = remember { mutableStateOf("") }

    Text("ثبت هزینه جدید", style = MaterialTheme.typography.titleLarge)

    OutlinedTextField(
        value = name.value,
        onValueChange = { name.value = it },
        label = { Text("عنوان هزینه") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    NumberField(
        amount.value,
        { amount.value = it },
        "مبلغ هزینه"
    )

    Button(
        onClick = {
            val a = amount.value.toIntOrNull() ?: 0

            if (name.value.isNotBlank() && a > 0) {
                onAdd(Expense(name.value, a))
                name.value = ""
                amount.value = ""
                message.value = "هزینه ثبت شد"
            } else {
                message.value = "اطلاعات را درست وارد کنید"
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("ثبت هزینه")
    }

    Text(message.value)

    Spacer(modifier = Modifier.height(20.dp))

    Text("فهرست هزینه‌ها", style = MaterialTheme.typography.titleLarge)

    for ((index, expense) in expenses.withIndex()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(expense.name)
                Text("${expense.amount} تومان")

                Button(
                    onClick = { onDelete(index) }
                ) {
                    Text("حذف")
                }
            }
        }
    }
}

@Composable
fun ReportScreen(
    orders: List<Order>,
    expenses: List<Expense>
) {
    val sales = totalSales(orders)
    val costs = totalCosts(orders)
    val extra = totalExpenses(expenses)
    val profit = sales - costs - extra

    Text(
        "گزارش مالی Beach Wich",
        style = MaterialTheme.typography.titleLarge
    )

    Spacer(modifier = Modifier.height(15.dp))

    ReportItem("فروش کل", sales)
    ReportItem("هزینه مواد اولیه", costs)
    ReportItem("هزینه‌های جانبی", extra)
    Divider(modifier = Modifier.padding(vertical = 12.dp))
    ReportItem("سود تقریبی", profit)
}

@Composable
fun ReportItem(
    title: String,
    amount: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text("$amount تومان")
        }
    }
}
