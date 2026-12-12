package com.ultrabattery.pro

import android.os.Bundle
import android.os.BatteryManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

private val bg = Color(0xFF080D18)
private val card = Color(0xFF111D2E)
private val green = Color(0xFF52EDC3)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BatteryApp(this) }
    }
}

@Composable
fun BatteryApp(context: Context) {
    val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    var level by remember {
        mutableIntStateOf(batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY))
    }
    var profile by remember {
        mutableStateOf(context.getSharedPreferences("settings", 0).getString("profile", "NORMAL") ?: "NORMAL")
    }
    var root by remember { mutableStateOf("Comprobando...") }
    var apps by remember { mutableStateOf(emptyList<String>()) }
    val saved = context.getSharedPreferences("settings", 0)

    LaunchedEffect(Unit) {
        root = try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            if (p.waitFor() == 0) "Detectado" else "No detectado"
        } catch (_: Exception) { "No detectado" }

        apps = try {
            @Suppress("DEPRECATION")
            context.packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { context.packageManager.getLaunchIntentForPackage(it.packageName) != null }
                .map { it.packageName }
                .distinct()
                .sorted()
        } catch (_: Exception) { emptyList() }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = bg) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("⚡ ULTRA BATTERY PRO", color = green, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text("SMART ENERGY CONTROL · ANDROID 10+", color = Color.LightGray, fontSize = 12.sp)
                }
                item {
                    Panel("MONITOR DE BATERÍA") {
                        Text("$level%", color = green, fontSize = 52.sp, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = { (level.coerceIn(0, 100) / 100f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = green
                        )
                        Button(onClick = {
                            level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                        }) { Text("Actualizar batería") }
                    }
                }
                item {
                    Panel("PERFILES DE AHORRO") {
                        Text("Perfil activo: $profile", color = green)
                        listOf("EXTREMO", "EQUILIBRADO", "NORMAL").forEach { name ->
                            Button(
                                onClick = {
                                    profile = name
                                    saved.edit().putString("profile", name).apply()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (profile == name) green else Color(0xFF263C52),
                                    contentColor = if (profile == name) bg else Color.White
                                )
                            ) { Text(name) }
                        }
                        Text(
                            "Los perfiles guardan tus preferencias. No detienen aplicaciones automáticamente.",
                            color = Color(0xFFFFCF85), fontSize = 12.sp
                        )
                    }
                }
                item {
                    Panel("DISPOSITIVO") {
                        Text("Android: ${android.os.Build.VERSION.RELEASE}", color = Color.White)
                        Text("Modelo: ${android.os.Build.MODEL}", color = Color.White)
                        Text("ROOT: $root", color = green)
                        Text("Arquitectura: ${android.os.Build.SUPPORTED_ABIS.firstOrNull()}", color = Color.White)
                        Button(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
                            }
                        ) { Text("Abrir ahorro de batería Android") }
                    }
                }
                item {
                    Panel("APLICACIONES") {
                        Text("${apps.size} aplicaciones encontradas", color = green)
                        Text("Selecciona cuáles quieres incluir en tu lista permitida.", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
                items(apps) { app ->
                    var checked by remember {
                        mutableStateOf(saved.getBoolean(app, true))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().background(card, RoundedCornerShape(10.dp)).padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(app, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Checkbox(checked = checked, onCheckedChange = {
                            checked = it
                            saved.edit().putBoolean(app, it).apply()
                        })
                    }
                }
                item {
                    Button(onClick = {
                        context.startActivity(Intent(Settings.ACTION_SETTINGS))
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Configuración del teléfono")
                    }
                    Text("ULTRA BATTERY PRO · Versión 1.0", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun Panel(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    ) {
        Text(title, color = green, fontWeight = FontWeight.Bold)
        content()
    }
}
