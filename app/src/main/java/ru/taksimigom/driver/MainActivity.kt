package ru.taksimigom.driver

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val TaxiYellow = Color(0xFFFFD400)
private val Ink = Color(0xFF111111)
private val Panel = Color(0xFF202020)
private val Muted = Color(0xFFAAAAAA)
private val Green = Color(0xFF22C55E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DriverHome() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun OSMMap(modifier: Modifier = Modifier, showRoute: Boolean) {
    val route = if (showRoute) """
        L.polyline([[55.7512,37.6184],[55.7530,37.6250],[55.7560,37.6320]], {color:'#facc15',weight:6}).addTo(map);
        L.marker([55.7512,37.6184]).addTo(map).bindPopup('Подача — демо');
        L.marker([55.7560,37.6320]).addTo(map).bindPopup('Назначение — демо');
        map.fitBounds([[55.7512,37.6184],[55.7560,37.6320]], {padding:[25,25]});
    """ else """
        L.marker([55.7512,37.6184]).addTo(map).bindPopup('Демо-точка на карте');
    """
    val html = """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1"><link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"><style>html,body,#map{height:100%;margin:0;background:#ddd}.leaflet-control-attribution{font-size:8px}</style><script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script></head><body><div id="map"></div><script>var map=L.map('map').setView([55.7512,37.6184],14);L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'© OpenStreetMap'}).addTo(map);$route</script></body></html>"""
    AndroidView(
        modifier = modifier,
        factory = { context -> WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            loadDataWithBaseURL("https://openstreetmap.org", html, "text/html", "UTF-8", null)
        } },
        update = { it.loadDataWithBaseURL("https://openstreetmap.org", html, "text/html", "UTF-8", null) }
    )
}

@Composable
fun DriverHome() {
    var online by remember { mutableStateOf(false) }
    var orderVisible by remember { mutableStateOf(false) }
    var accepted by remember { mutableStateOf(false) }
    var completedRides by remember { mutableIntStateOf(0) }
    var earnings by remember { mutableIntStateOf(0) }
    var showStats by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(primary = TaxiYellow, background = Ink, surface = Panel, onPrimary = Ink, onBackground = Color.White, onSurface = Color.White)) {
        Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("ТАКСИ", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("МИГОМ", color = TaxiYellow, fontSize = 31.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("КАБИНЕТ ВОДИТЕЛЯ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Surface(color = Panel, shape = CircleShape) { Icon(Icons.Default.AccountCircle, "Профиль водителя", tint = TaxiYellow, modifier = Modifier.padding(10.dp).size(34.dp)) }
            }

            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("СТАТУС ВОДИТЕЛЯ", color = Muted, fontSize = 11.sp, letterSpacing = 1.sp)
                            Text(if (online) "ВЫ НА ЛИНИИ" else "ВЫ НЕ НА ЛИНИИ", color = if (online) Green else Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                        }
                        Box(Modifier.size(12.dp).background(if (online) Green else Color.Gray, CircleShape))
                    }
                    Button(onClick = { online = !online; if (!online) { orderVisible = false; accepted = false } }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = TaxiYellow, contentColor = Ink)) {
                        Icon(Icons.Default.DirectionsCar, null); Spacer(Modifier.width(9.dp)); Text(if (online) "ЗАВЕРШИТЬ СМЕНУ" else "ВЫЙТИ НА ЛИНИЮ", fontWeight = FontWeight.Black)
                    }
                    Text(if (online) "Вы можете показать тестовый заказ ниже." else "Включите статус, чтобы принимать заказы.", color = Muted, fontSize = 11.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Заработок", "$earnings ₽", Icons.Default.Payments, Modifier.weight(1f))
                StatCard("Поездки", "$completedRides", Icons.Default.DirectionsCar, Modifier.weight(1f))
                StatCard("Смена", if (online) "АКТИВНА" else "—", Icons.Default.Timer, Modifier.weight(1f))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("КАРТА И ЗАКАЗЫ", color = TaxiYellow, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp, modifier = Modifier.weight(1f))
                Icon(Icons.Default.Map, null, tint = TaxiYellow)
            }
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column {
                    OSMMap(Modifier.fillMaxWidth().height(220.dp), showRoute = accepted)
                    Text("Демонстрационная карта · OpenStreetMap · Москва", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (accepted) "ЗАКАЗ ПРИНЯТ" else if (orderVisible) "НОВЫЙ ЗАКАЗ" else "ОЖИДАНИЕ ЗАКАЗА", color = TaxiYellow, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.Timer, null, tint = Muted)
                    }
                    HorizontalDivider(color = Color.DarkGray)
                    AddressLine(Icons.Default.LocationOn, "Подача", if (accepted || orderVisible) "ул. Тверская, 12 · демо" else "Новый адрес появится здесь")
                    AddressLine(Icons.Default.Navigation, "Назначение", if (accepted || orderVisible) "Красная площадь · демо" else "Ожидаем заказ")
                    if (accepted) {
                        Text("650 ₽  ·  8,4 км  ·  оплата наличными/картой (демо)", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        OutlinedButton(onClick = { accepted = false; orderVisible = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) { Text("ОТМЕНИТЬ ДЕМО-ЗАКАЗ") }
                        Button(onClick = { completedRides++; earnings += 650; accepted = false; orderVisible = false }, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.Black)) { Text("ЗАВЕРШИТЬ ПОЕЗДКУ · +650 ₽", fontWeight = FontWeight.Black) }
                    } else if (orderVisible) {
                        Text("Подача через 500 м · поездка 8,4 км · 650 ₽", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Button(onClick = { accepted = true }, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = TaxiYellow, contentColor = Ink)) { Text("ПРИНЯТЬ ЗАКАЗ", fontWeight = FontWeight.Black) }
                        OutlinedButton(onClick = { orderVisible = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) { Text("ОТКАЗАТЬСЯ") }
                    } else {
                        Button(onClick = { if (online) orderVisible = true }, enabled = online, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = TaxiYellow, contentColor = Ink, disabledContainerColor = Color.DarkGray, disabledContentColor = Color.Gray)) { Text("ПОКАЗАТЬ ТЕСТОВЫЙ ЗАКАЗ", fontWeight = FontWeight.Black) }
                    }
                }
            }

            OutlinedButton(onClick = { showStats = !showStats }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = TaxiYellow)) { Text(if (showStats) "СКРЫТЬ СТАТИСТИКУ" else "СТАТИСТИКА ЗА СМЕНУ") }
            if (showStats) Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ВАШ РЕЗУЛЬТАТ", color = TaxiYellow, fontWeight = FontWeight.Black)
                    Text("Заработок: $earnings ₽", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Выполнено поездок: $completedRides", color = Muted)
                    Text("Средний чек: ${if (completedRides > 0) earnings / completedRides else 0} ₽", color = Muted)
                }
            }
            Text("ТАКСИ МИГОМ · DRIVER · v0.2.0 DEMO", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, tint = TaxiYellow, modifier = Modifier.size(20.dp))
            Text(title, color = Muted, fontSize = 10.sp)
            Text(value, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AddressLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = TaxiYellow)
        Column {
            Text(label, color = Muted, fontSize = 10.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}
