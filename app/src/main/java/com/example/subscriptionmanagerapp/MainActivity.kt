package com.example.subscriptionmanagerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.subscriptionmanagerapp.ui.theme.SubscriptionManagerAppTheme

// 💳 サブスク・固定費のデータ構造
data class Subscription(
    val id: Long,
    val name: String,         // サービス名 (例: Netflix)
    val price: Int,           // 金額 (円)
    val isMonthly: Boolean,   // true: 月額, false: 年額
    val category: String,     // カテゴリー (例: エンタメ, ツール)
    val paymentDay: Int       // 支払日 (例: 15日)
)

// 📊 初期サンプルデータ
val sampleSubscriptions = listOf(
    Subscription(1, "動画配信サービス", 1490, true, "エンタメ", 15),
    Subscription(2, "フィットネスジム", 7700, true, "健康", 1),
    Subscription(3, "クラウドストレージ", 130, true, "ツール", 20),
    Subscription(4, "通販プレミアム会員", 5900, false, "ショッピング", 10)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SubscriptionManagerAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SubscriptionHomeScreen()
                }
            }
        }
    }
}

@Composable
fun SubscriptionHomeScreen() {
    var subscriptions by remember { mutableStateOf(sampleSubscriptions) }
    var showAddDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<Subscription?>(null) }

    // 🧮 合計金額の計算（月額換算・年間換算）
    val monthlyTotal = subscriptions.sumOf { if (it.isMonthly) it.price else it.price / 12 }
    val yearlyTotal = subscriptions.sumOf { if (it.isMonthly) it.price * 12 else it.price }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text("+", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // タイトル
            Text(
                text = "💳 サブスク＆固定費管理",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. 通算サマリーカード
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("月額換算（合計）", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                        Text(
                            text = "¥${String.format("%,d", monthlyTotal)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier.height(40.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("年間支出（合計）", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                        Text(
                            text = "¥${String.format("%,d", yearlyTotal)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 一覧ヘッダー
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("登録中のサブスク", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Text("${subscriptions.size} 件", fontSize = 13.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2. サブスク一覧リスト
            if (subscriptions.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("サブスクが登録されていません。\n右下の「＋」から追加してください。", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(subscriptions) { sub ->
                        SubscriptionCard(
                            subscription = sub,
                            onDeleteClick = { itemToDelete = sub }
                        )
                    }
                }
            }
        }
    }

    // ➕ 追加ダイアログ
    if (showAddDialog) {
        AddSubscriptionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, price, isMonthly, category, day ->
                val newSub = Subscription(
                    id = System.currentTimeMillis(),
                    name = name,
                    price = price,
                    isMonthly = isMonthly,
                    category = category,
                    paymentDay = day
                )
                subscriptions = subscriptions + newSub
                showAddDialog = false
            }
        )
    }

    // 🗑️ 削除確認ダイアログ
    itemToDelete?.let { sub ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("契約の削除") },
            text = { Text("「${sub.name}」をリストから解約・削除しますか？") },
            confirmButton = {
                Button(
                    onClick = {
                        subscriptions = subscriptions.filter { it.id != sub.id }
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("削除")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) { Text("キャンセル") }
            }
        )
    }
}

// 💳 各サブスクのカードUI
@Composable
fun SubscriptionCard(subscription: Subscription, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // カテゴリーバッジ
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = subscription.category.ifEmpty { "その他" },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (subscription.isMonthly) "毎月 ${subscription.paymentDay}日" else "年額契約",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subscription.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "¥${String.format("%,d", subscription.price)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (subscription.isMonthly) "/ 月" else "/ 年",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 削除ボタン（テキスト記号）
            TextButton(
                onClick = onDeleteClick,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Text("✕", fontSize = 18.sp, color = Color.Gray)
            }
        }
    }
}

// ➕ サブスク追加ダイアログ
@Composable
fun AddSubscriptionDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, price: Int, isMonthly: Boolean, category: String, day: Int) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("") }
    var dayInput by remember { mutableStateOf("1") }
    var isMonthly by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("💳 新しいサブスクを追加") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("サービス名") },
                    placeholder = { Text("例: Spotify / Apple Music") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it },
                    label = { Text("金額 (円)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                // 月額 / 年額 切り替え
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isMonthly,
                        onClick = { isMonthly = true },
                        label = { Text("月額払い") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isMonthly,
                        onClick = { isMonthly = false },
                        label = { Text("年額払い") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = categoryInput,
                    onValueChange = { categoryInput = it },
                    label = { Text("カテゴリー (任意)") },
                    placeholder = { Text("例: エンタメ / 仕事") },
                    singleLine = true
                )

                if (isMonthly) {
                    OutlinedTextField(
                        value = dayInput,
                        onValueChange = { dayInput = it },
                        label = { Text("毎月の支払日 (1〜31日)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameInput.isNotBlank() && priceInput.isNotBlank()) {
                        onAdd(
                            nameInput,
                            priceInput.toIntOrNull() ?: 0,
                            isMonthly,
                            categoryInput,
                            dayInput.toIntOrNull() ?: 1
                        )
                    }
                }
            ) { Text("追加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("キャンセル") }
        }
    )
}