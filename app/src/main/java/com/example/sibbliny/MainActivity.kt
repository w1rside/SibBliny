
package com.example.sibbliny

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Фирменные цвета
val Orange = Color(0xFFFF6B00)
val Yellow = Color(0xFFFFB800)
val Cream = Color(0xFFFFF8EE)
val Dark = Color(0xFF382719)
val Green = Color(0xFF388E3C)

// Модель блюда
data class Dish(
    val id: Int,
    val name: String,
    val description: String,
    val category: String,
    val weight: String,
    val price: Int,
    val emoji: String
)

// Модель заказа
class Order(
    val number: Int,
    val items: List<Pair<Dish, Int>>,
    val total: Int,
    val date: String
) {
    var status by mutableStateOf("Принят")
}

// Каталог
val menu = listOf(
    Dish(1, "Блин с ветчиной и сыром",
        "Ветчина, сыр, соус", "Сытные", "180 г", 189, "🥞"),
    Dish(2, "Блин с курицей",
        "Курица, сыр, сливочный соус", "Сытные", "200 г", 219, "🍗"),
    Dish(3, "Блин с мясом",
        "Говядина, лук, специи", "Сытные", "200 г", 239, "🥩"),
    Dish(4, "Блин с грибами",
        "Шампиньоны, сыр, сметана", "Сытные", "190 г", 199, "🍄"),
    Dish(5, "Блин с красной рыбой",
        "Сёмга, сливочный сыр", "Сытные", "180 г", 299, "🐟"),
    Dish(6, "Блин со сгущёнкой",
        "Сладкая сгущёнка", "Сладкие", "150 г", 129, "🥞"),
    Dish(7, "Блин с бананом",
        "Банан, шоколадный топпинг", "Сладкие", "170 г", 159, "🍌"),
    Dish(8, "Блин с творогом",
        "Творог, сахар, ваниль", "Сладкие", "180 г", 149, "🧀"),
    Dish(9, "Блин с яблоком",
        "Яблоко, корица, мёд", "Сладкие", "170 г", 139, "🍎"),
    Dish(10, "Капучино",
        "Кофе, молочная пена", "Напитки", "300 мл", 149, "☕"),
    Dish(11, "Чай облепиховый",
        "Облепиха, мёд, чай", "Напитки", "300 мл", 119, "🍵"),
    Dish(12, "Морс ягодный",
        "Натуральный ягодный морс", "Напитки", "300 мл", 99, "🧃")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BlinyApp()
        }
    }
}

@Composable
fun BlinyApp() {
    val cart = remember { mutableStateMapOf<Int, Int>() }
    val orders = remember { mutableStateListOf<Order>() }

    var selectedTab by remember { mutableIntStateOf(0) }

    val quantity = cart.values.sum()

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Orange,
            secondary = Yellow,
            background = Cream,
            surface = Color.White,
            onPrimary = Color.White
        )
    ) {
        Scaffold(
            containerColor = Cream,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Orange)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🥞", fontSize = 32.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "СИБИРСКИЕ БЛИНЫ",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "Вкусно. Сытно. По-сибирски!",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.RestaurantMenu, null) },
                        label = { Text("Меню") }
                    )

                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (quantity > 0) {
                                        Badge { Text("$quantity") }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ShoppingCart, null)
                            }
                        },
                        label = { Text("Корзина") }
                    )

                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.ReceiptLong, null) },
                        label = { Text("Заказы") }
                    )
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (selectedTab) {
                    0 -> MenuScreen(cart)
                    1 -> CartScreen(
                        cart = cart,
                        onOrderCreated = { order ->
                            orders.add(0, order)
                            selectedTab = 2
                        }
                    )
                    2 -> OrdersScreen(orders)
                }
            }
        }
    }
}

// ---------------- МЕНЮ ----------------

@Composable
fun MenuScreen(cart: MutableMap<Int, Int>) {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Все") }

    val categories = listOf(
        "Все", "Сытные", "Сладкие", "Напитки"
    )

    val filtered = menu.filter {
        (category == "Все" || it.category == category) &&
        it.name.contains(search, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            "Наше меню",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Найти любимый блин...") },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(Icons.Default.Close, null)
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.horizontalScroll(
                androidx.compose.foundation.rememberScrollState()
            )
        ) {
            categories.forEach { item ->
                FilterChip(
                    selected = category == item,
                    onClick = { category = item },
                    label = { Text(item) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Orange,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(filtered, key = { it.id }) { dish ->
                DishCard(
                    dish = dish,
                    count = cart[dish.id] ?: 0,
                    onAdd = {
                        cart[dish.id] = (cart[dish.id] ?: 0) + 1
                    },
                    onRemove = {
                        val count = cart[dish.id] ?: 0
                        if (count <= 1) cart.remove(dish.id)
                        else cart[dish.id] = count - 1
                    }
                )
            }

            if (filtered.isEmpty()) {
                item {
                    Text(
                        "Ничего не найдено",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun DishCard(
    dish: Dish,
    count: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .background(
                            Cream,
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(dish.emoji, fontSize = 43.sp)
                }

                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        dish.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        dish.description,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "${dish.weight} • ${dish.category}",
                        fontSize = 11.sp,
                        color = Orange
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(color = Cream)

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${dish.price} ₽",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Orange,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onRemove,
                    enabled = count > 0
                ) {
                    Icon(
                        Icons.Default.RemoveCircleOutline,
                        null,
                        tint = if (count > 0) Orange else Color.LightGray
                    )
                }

                Text(
                    "$count",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                IconButton(onClick = onAdd) {
                    Icon(
                        Icons.Default.AddCircle,
                        null,
                        tint = Orange
                    )
                }
            }
        }
    }
}

// ---------------- КОРЗИНА ----------------

@Composable
fun CartScreen(
    cart: MutableMap<Int, Int>,
    onOrderCreated: (Order) -> Unit
) {
    var delivery by remember { mutableStateOf(true) }
    var branch by remember {
        mutableStateOf("пр-т Ленина")
    }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }

    var error by remember { mutableStateOf("") }

    val branches = listOf(
        "пр-т Ленина",
        "пр-т Октябрьский",
        "б-р Строителей"
    )

    val items = menu.filter { cart.containsKey(it.id) }

    val total = items.sumOf {
        it.price * (cart[it.id] ?: 0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Корзина",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(Modifier.height(12.dp))

        if (items.isEmpty()) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛒", fontSize = 65.sp)
                    Text(
                        "Корзина пока пуста",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Добавьте что-нибудь вкусное из меню")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(items, key = { it.id }) { dish ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dish.emoji, fontSize = 30.sp)
                            Spacer(Modifier.width(10.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    dish.name,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${cart[dish.id]} шт. × ${dish.price} ₽",
                                    color = Color.Gray
                                )
                            }

                            Text(
                                "${dish.price * (cart[dish.id] ?: 0)} ₽",
                                fontWeight = FontWeight.Bold,
                                color = Orange
                            )

                            IconButton(
                                onClick = { cart.remove(dish.id) }
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    null,
                                    tint = Orange
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        "Способ получения",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = delivery,
                            onClick = { delivery = true },
                            label = { Text("Доставка") }
                        )
                        FilterChip(
                            selected = !delivery,
                            onClick = { delivery = false },
                            label = { Text("Самовывоз") }
                        )
                    }

                    if (!delivery) {
                        var expanded by remember {
                            mutableStateOf(false)
                        }

                        Box {
                            OutlinedButton(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(branch)
                                Spacer(Modifier.weight(1f))
                                Icon(Icons.Default.ArrowDropDown, null)
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = {
                                    expanded = false
                                }
                            ) {
                                branches.forEach {
                                    DropdownMenuItem(
                                        text = { Text(it) },
                                        onClick = {
                                            branch = it
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Данные покупателя",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ваше имя *") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Номер телефона *") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        ),
                        singleLine = true
                    )

                    if (delivery) {
                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Адрес доставки *") }
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Комментарий к заказу") },
                        minLines = 2
                    )

                    Spacer(Modifier.height(10.dp))

                    if (error.isNotEmpty()) {
                        Text(
                            error,
                            color = Color.Red,
                            fontSize = 13.sp
                        )
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFE8D0)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Итого:",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "$total ₽",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Orange
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            error = when {
                                name.isBlank() ->
                                    "Введите ваше имя"

                                phone.filter { it.isDigit() }.length < 10 ->
                                    "Введите корректный телефон"

                                delivery && address.isBlank() ->
                                    "Введите адрес доставки"

                                else -> ""
                            }

                            if (error.isEmpty()) {
                                val snapshot = items.map {
                                    it to (cart[it.id] ?: 0)
                                }

                                onOrderCreated(
                                    Order(
                                        number = 1001 +
                                            (System.currentTimeMillis() % 8999).toInt(),
                                        items = snapshot,
                                        total = total,
                                        date = java.text.SimpleDateFormat(
                                            "dd.MM.yyyy HH:mm",
                                            java.util.Locale("ru")
                                        ).format(java.util.Date()),
                                    )
                                )

                                cart.clear()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Orange
                        )
                    ) {
                        Icon(Icons.Default.CheckCircle, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Оформить заказ",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ---------------- ЗАКАЗЫ ----------------

@Composable
fun OrdersScreen(orders: List<Order>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Мои заказы",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(Modifier.height(15.dp))

        if (orders.isEmpty()) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📦", fontSize = 65.sp)
                    Text(
                        "Заказов пока нет",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Оформите первый заказ в меню!")
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders, key = { it.number }) { order ->
                    OrderCard(order)
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Order) {
    // Автоматическая демонстрация изменения статусов
    LaunchedEffect(order.number) {
        delay(5000)
        if (order.status == "Принят") {
            order.status = "Выпекается"
        }

        delay(7000)
        if (order.status == "Выпекается") {
            order.status = "В пути"
        }

        delay(7000)
        if (order.status == "В пути") {
            order.status = "Доставлен"
        }
    }

    val statusColor = when (order.status) {
        "Принят" -> Orange
        "Выпекается" -> Color(0xFFEF8C00)
        "В пути" -> Color(0xFF1976D2)
        else -> Green
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Заказ №${order.number}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    order.status,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(5.dp))

            Text(
                order.date,
                color = Color.Gray,
                fontSize = 12.sp
            )

            HorizontalDivider(
                Modifier.padding(vertical = 10.dp),
                color = Cream
            )

            order.items.forEach { (dish, count) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Text(
                        "${dish.emoji} ${dish.name} × $count",
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp
                    )
                    Text(
                        "${dish.price * count} ₽",
                        fontSize = 13.sp
                    )
                }
            }

            HorizontalDivider(
                Modifier.padding(vertical = 10.dp),
                color = Cream
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Сумма заказа",
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${order.total} ₽",
                    color = Orange,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            val stages = listOf(
                "Принят",
                "Выпекается",
                "В пути",
                "Доставлен"
            )

            val current = stages.indexOf(order.status)

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                stages.forEachIndexed { index, stage ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    if (index <= current) Orange
                                    else Color.LightGray,
                                    RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (index <= current) {
                                Icon(
                                    Icons.Default.Check,
                                    null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Text(
                            stage,
                            fontSize = 8.sp,
                            textAlign = TextAlign.Center,
                            color = if (index <= current) Orange
                            else Color.Gray
                        )
                    }
                }
            }
        }
    }
}
