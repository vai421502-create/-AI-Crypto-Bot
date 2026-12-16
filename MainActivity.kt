package com.aicryptobot.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF08111F)
private val Panel = Color(0xFF111E30)
private val Panel2 = Color(0xFF17263B)
private val Green = Color(0xFF21D69A)
private val Red = Color(0xFFFF5C70)
private val Muted = Color(0xFF8FA3BA)
private val White = Color(0xFFF3F7FC)
private val Blue = Color(0xFF69A9FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CryptoBotApp() }
    }
}

@Composable
fun CryptoBotApp() {
    var language by remember { mutableStateOf("EN") }
    var mode by remember { mutableStateOf("PAPER") }
    var tradingMode by remember { mutableStateOf("MANUAL") }
    var botEnabled by remember { mutableStateOf(false) }
    var emergencyStopped by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    val bn = language == "বাংলা"
    val title = if (bn) "AI ক্রিপ্টো বট" else "AI CRYPTO BOT"
    val nav = if (bn) listOf("হোম", "স্ক্যান", "ট্রেড", "পোর্টফোলিও", "সেটিংস")
              else listOf("Home", "Scanner", "Trade", "Portfolio", "Settings")

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = Green,
            onBackground = White, onSurface = White
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Muted) {
                    val icons = listOf(Icons.Default.Home, Icons.Default.Search,
                        Icons.Default.ShowChart, Icons.Default.AccountBalanceWallet,
                        Icons.Default.Settings)
                    nav.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Green,
                                selectedTextColor = Green,
                                indicatorColor = Panel2,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding)
                    .background(Bg),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(title, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(if (bn) "স্মার্ট ট্রেডিং ড্যাশবোর্ড" else "SMART TRADING DASHBOARD",
                                color = Muted, fontSize = 11.sp, letterSpacing = 1.sp)
                        }
                        LanguageToggle(language) { language = it }
                    }
                }
                item { StatusCard(bn, mode) { mode = if (mode == "PAPER") "READ ONLY" else "PAPER" } }
                item { BalanceCard(bn) }
                item {
                    SectionTitle(if (bn) "ট্রেডিং কন্ট্রোল" else "TRADING CONTROL")
                    ModeSelector(tradingMode, bn) { tradingMode = it }
                }
                item {
                    SectionTitle(if (bn) "বট নিয়ন্ত্রণ" else "BOT CONTROL")
                    BotControlCard(
                        bn = bn,
                        enabled = botEnabled,
                        stopped = emergencyStopped,
                        onToggle = { botEnabled = it },
                        onEmergency = {
                            val nextStopped = !emergencyStopped
                            emergencyStopped = nextStopped
                            if (nextStopped) botEnabled = false
                        }
                    )
                }
                item {
                    SectionTitle(if (bn) "মার্কেট ও ইঞ্জিন" else "MARKET & ENGINES")
                    FeatureGrid(bn)
                }
                item {
                    SectionTitle(if (bn) "দ্রুত ট্রেড প্যানেল" else "QUICK TRADE PANEL")
                    QuickTradeCard(bn)
                }
                item {
                    Text(
                        if (bn) "ডেমো সংস্করণ: কোনো অর্ডার এক্সচেঞ্জে পাঠানো হচ্ছে না।"
                        else "DEMO BUILD: No orders are sent to any exchange.",
                        color = Muted, fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageToggle(language: String, onChange: (String) -> Unit) {
    Row(
        modifier = Modifier.border(1.dp, Panel2, RoundedCornerShape(20.dp))
            .background(Panel, RoundedCornerShape(20.dp)).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf("EN", "বাংলা").forEach { lang ->
            Box(
                modifier = Modifier.background(
                    if (language == lang) Green.copy(alpha = 0.18f) else Color.Transparent,
                    RoundedCornerShape(16.dp)
                ).clickable { onChange(lang) }.padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(lang, color = if (language == lang) Green else Muted, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatusCard(bn: Boolean, mode: String, onMode: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (bn) "সিস্টেম অবস্থা" else "SYSTEM STATUS", color = Muted, fontSize = 11.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(Green, CircleShape))
                Spacer(Modifier.width(7.dp))
                Text(if (bn) "নিরাপদ ডেমো মোড" else "SAFE DEMO MODE",
                    color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        OutlinedButton(onClick = onMode, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            Text(mode, color = White, fontSize = 10.sp)
        }
    }
}

@Composable
fun BalanceCard(bn: Boolean) {
    Column(
        Modifier.fillMaxWidth().background(
            androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF173C4A), Panel)),
            RoundedCornerShape(20.dp)
        ).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(if (bn) "পেপার ব্যালেন্স" else "PAPER BALANCE", color = Muted, fontSize = 11.sp)
        Text("$10,000.00", color = White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Green, modifier = Modifier.size(16.dp))
            Text(" +0.00% ", color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(if (bn) "ডেমো ব্যালেন্স" else "SIMULATED ACCOUNT", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 0.7.sp, modifier = Modifier.padding(bottom = 9.dp))
}

@Composable
fun ModeSelector(mode: String, bn: Boolean, onSelect: (String) -> Unit) {
    val modes = listOf("MANUAL", "AI ASSIST", "AUTO")
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(5.dp)) {
        modes.forEach { item ->
            val label = when (item) {
                "MANUAL" -> if (bn) "ম্যানুয়াল" else "MANUAL"
                "AI ASSIST" -> if (bn) "AI সহায়তা" else "AI ASSIST"
                else -> if (bn) "অটো" else "AUTO"
            }
            Box(
                Modifier.weight(1f).background(
                    if (mode == item) Panel2 else Color.Transparent, RoundedCornerShape(12.dp)
                ).clickable { onSelect(item) }.padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = if (mode == item) Green else Muted,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BotControlCard(
    bn: Boolean, enabled: Boolean, stopped: Boolean,
    onToggle: (Boolean) -> Unit, onEmergency: () -> Unit
) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(if (bn) "পেপার বট" else "PAPER BOT", color = White, fontWeight = FontWeight.Bold)
                Text(if (stopped) (if (bn) "জরুরি বিরতি সক্রিয়" else "EMERGENCY PAUSED")
                     else if (enabled) (if (bn) "চালু" else "RUNNING")
                     else (if (bn) "বন্ধ" else "STOPPED"),
                    color = if (stopped) Red else if (enabled) Green else Muted, fontSize = 11.sp)
            }
            Switch(checked = enabled && !stopped, onCheckedChange = onToggle,
                enabled = !stopped, colors = SwitchDefaults.colors(checkedThumbColor = Green))
        }
        Button(onClick = onEmergency, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = if (stopped) Panel2 else Red),
            shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Default.PauseCircle, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (stopped) (if (bn) "বিরতি তুলে নাও" else "RESUME") 
                 else (if (bn) "জরুরি বিরতি" else "EMERGENCY STOP"))
        }
        Text(if (bn) "এই বোতাম শুধু ডেমো বট থামায়; কোনো লাইভ অর্ডার নেই।"
             else "This control pauses the demo bot only. No live orders exist.",
            color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun FeatureGrid(bn: Boolean) {
    val features = if (bn) listOf(
        "কয়েন স্ক্যানার" to "Binance data later",
        "টেকনিক্যাল অ্যানালাইসিস" to "RSI • MACD • EMA",
        "ICT / SMC" to "FVG • BOS • CHoCH",
        "অন-চেইন" to "Footprint • Wallets",
        "Solana / Meme" to "Pump.fun scanner",
        "রিস্ক ম্যানেজমেন্ট" to "SL • TP • Position size"
    ) else listOf(
        "Coin Scanner" to "Exchange data",
        "Technical Analysis" to "RSI • MACD • EMA",
        "ICT / SMC Engine" to "FVG • BOS • CHoCH",
        "On-Chain Intelligence" to "Footprint • Wallets",
        "Solana / Meme Scanner" to "Pump.fun tokens",
        "Risk Management" to "SL • TP • Position size"
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        features.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { (name, detail) ->
                    Column(Modifier.weight(1f).background(Panel, RoundedCornerShape(14.dp)).padding(12.dp)) {
                        Text(name, color = White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Spacer(Modifier.height(5.dp))
                        Text(detail, color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickTradeCard(bn: Boolean) {
    var lastAction by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (bn) "BTC/USDT • ডেমো" else "BTC/USDT • DEMO", color = White, fontWeight = FontWeight.Bold)
        Text(if (bn) "লাইভ মূল্য সংযুক্ত নয়" else "Live price not connected", color = Muted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { lastAction = if (bn) "BUY ডেমো নির্বাচন করা হয়েছে" else "BUY demo selected" }, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                Text(if (bn) "BUY (ডেমো)" else "BUY DEMO", color = Bg, fontWeight = FontWeight.Bold)
            }
            Button(onClick = { lastAction = if (bn) "SELL ডেমো নির্বাচন করা হয়েছে" else "SELL demo selected" }, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                Text(if (bn) "SELL (ডেমো)" else "SELL DEMO", color = White, fontWeight = FontWeight.Bold)
            }
        }
        if (lastAction.isNotEmpty()) Text(lastAction, color = Blue, fontSize = 11.sp)
        Text(if (bn) "এটি শুধু UI ডেমো; কোনো অর্ডার পাঠানো হয় না।" else "UI demo only; no order is submitted.", color = Muted, fontSize = 10.sp)
    }
}
