package com.telefunque.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val levels = listOf(
    "1 GRUPO", "1 ESCALERA", "2 GRUPOS", "1 ESCALERA Y 1 GRUPO",
    "2 ESCALERAS", "3 GRUPOS", "1 ESCALERA Y 2 GRUPOS",
    "2 ESCALERAS Y 1 GRUPO", "TODO"
)
private val red = Color(0xFFE50914)
private val darkRed = Color(0xFF9F0008)
private val black = Color(0xFF101010)
private val white = Color(0xFFFFFFFF)
private val playerColors = listOf(
    Color(0xFFB6000A), Color(0xFF252525), Color(0xFFDA101A),
    Color(0xFF454545), Color(0xFF8F0007)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("telefunque", MODE_PRIVATE)
        setContent {
            GameApp(
                saved = prefs.getString("draft", "") ?: "",
                store = { value -> prefs.edit().putString("draft", value).apply() }
            )
        }
    }
}

@Composable
private fun GameApp(saved: String, store: (String) -> Unit) {
    var page by remember { mutableStateOf("home") }
    var savedDraft by remember { mutableStateOf(saved) }
    var playerCount by remember { mutableIntStateOf(4) }
    var names by remember { mutableStateOf(List(4) { "" }) }
    var scores by remember { mutableStateOf(List(4) { List(9) { "" } }) }

    fun persist() {
        val players = JSONArray()
        names.forEachIndexed { index, name ->
            val playerScores = JSONArray()
            scores.getOrNull(index).orEmpty().forEach(playerScores::put)
            players.put(JSONObject().put("name", name).put("scores", playerScores))
        }
        savedDraft = JSONObject().put("players", players).toString()
        store(savedDraft)
    }

    fun resumeGame() {
        try {
            val players = JSONObject(savedDraft).getJSONArray("players")
            playerCount = players.length().coerceIn(2, 10)
            names = (0 until playerCount).map { players.getJSONObject(it).optString("name") }
            scores = (0 until playerCount).map { index ->
                val savedScores = players.getJSONObject(index).optJSONArray("scores") ?: JSONArray()
                (0 until 9).map { savedScores.optString(it, "") }
            }
            page = "game"
        } catch (_: Exception) {
            page = "setup"
        }
    }

    val allNamesReady = names.size == playerCount && names.all { it.isNotBlank() } &&
        names.map { it.trim().lowercase() }.distinct().size == playerCount
    val allScoresReady = scores.size == playerCount && scores.all { row ->
        row.size == 9 && row.all { it.isNotBlank() && it.toIntOrNull() != null }
    }
    val totals = scores.map { row -> row.sumOf { it.toIntOrNull() ?: 0 } }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = red, onPrimary = white, secondary = darkRed,
            background = black, surface = Color(0xFF202020), onSurface = white
        )
    ) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF350004), black, Color(0xFF080808)))
            )
        ) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.fillMaxWidth().background(
                        Brush.verticalGradient(listOf(Color(0xFFFF2630), darkRed)),
                        RoundedCornerShape(18.dp)
                    ).padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🂡  TELEFUNQUE  🂱", color = white, fontSize = 28.sp,
                            fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                        Text("¡QUE GANE EL MEJOR!", color = white, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))

                when (page) {
                    "home" -> {
                        Spacer(Modifier.weight(1f))
                        Text("¿LISTOS PARA JUGAR?", color = white, fontSize = 23.sp,
                            fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(18.dp))
                        ActionButton("NUEVA PARTIDA") {
                            playerCount = 4
                            names = List(4) { "" }
                            scores = List(4) { List(9) { "" } }
                            persist()
                            page = "setup"
                        }
                        if (savedDraft.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { resumeGame() },
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = white)
                            ) { Text("REANUDAR PARTIDA", fontWeight = FontWeight.Bold) }
                        }
                        Spacer(Modifier.weight(1f))
                    }

                    "setup" -> {
                        Text("PARTICIPANTES", color = white, fontSize = 20.sp,
                            fontWeight = FontWeight.Black)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = {
                                if (playerCount > 2) {
                                    playerCount--
                                    names = names.take(playerCount)
                                    scores = scores.take(playerCount)
                                    persist()
                                }
                            }) { Text("−", color = white) }
                            Text("  $playerCount JUGADORES  ", color = white,
                                fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = {
                                if (playerCount < 10) {
                                    playerCount++
                                    names = names + ""
                                    scores = scores + listOf(List(9) { "" })
                                    persist()
                                }
                            }) { Text("+", color = white) }
                        }
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                            repeat(playerCount) { index ->
                                OutlinedTextField(
                                    value = names[index],
                                    onValueChange = { value ->
                                        names = names.toMutableList().also { it[index] = value }
                                        persist()
                                    },
                                    label = { Text("Nombre completo " + (index + 1)) },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    singleLine = true,
                                    colors = lightFieldColors()
                                )
                            }
                        }
                        ActionButton("COMENZAR PARTIDA", enabled = allNamesReady) {
                            names = names.map { it.trim() }
                            persist()
                            page = "game"
                        }
                        Text("Los nombres se guardan automáticamente.", color = Color.LightGray,
                            fontSize = 11.sp)
                    }

                    "game" -> {
                        Text("REGISTRO DE PUNTAJES", color = white, fontSize = 17.sp,
                            fontWeight = FontWeight.Black)
                        Text("Escribe puntajes enteros desde cero. Desliza la tabla.",
                            color = Color.LightGray, fontSize = 11.sp)
                        Spacer(Modifier.height(7.dp))
                        Column(
                            Modifier.weight(1f).fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(Modifier.horizontalScroll(rememberScrollState())) {
                                Column(Modifier.width(174.dp)) {
                                    TableCell("NIVELES", header = true)
                                    levels.forEachIndexed { index, level ->
                                        TableCell(level, shaded = index % 2 == 1)
                                    }
                                    TableCell("PUNTAJE FINAL", header = true)
                                    TableCell("PUESTO", header = true)
                                }
                                names.forEachIndexed { playerIndex, playerName ->
                                    Column(Modifier.width(104.dp)) {
                                        TableCell(playerName.ifBlank { "JUGADOR " + (playerIndex + 1) },
                                            playerHeader = true)
                                        levels.forEachIndexed { levelIndex, _ ->
                                            OutlinedTextField(
                                                value = scores[playerIndex][levelIndex],
                                                onValueChange = { value ->
                                                    if (value.isEmpty() ||
                                                        (value.all { it.isDigit() } && value.length <= 7)
                                                    ) {
                                                        scores = scores.toMutableList().also { rows ->
                                                            rows[playerIndex] = rows[playerIndex]
                                                                .toMutableList().also { it[levelIndex] = value }
                                                        }
                                                        persist()
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(52.dp)
                                                    .padding(2.dp),
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Number
                                                ),
                                                textStyle = TextStyle(
                                                    color = black, fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                ),
                                                colors = lightFieldColors(),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                        }
                                        TableCell(totals[playerIndex].toString(), total = true)
                                        val rank = 1 + totals.count { it < totals[playerIndex] }
                                        TableCell(rank.toString() + "°", total = true)
                                    }
                                }
                            }
                        }
                        ActionButton("GUARDAR TABLA DE CLASIFICACIÓN",
                            enabled = allNamesReady && allScoresReady) { page = "ranking" }
                        Text(
                            if (allScoresReady) "Nueve niveles completos"
                            else "La clasificación se habilita al completar los nueve niveles.",
                            color = Color(0xFFFFD6D6), fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                        TextButton(onClick = { persist(); page = "home" }) {
                            Text("INICIO · PARTIDA GUARDADA", color = white)
                        }
                    }

                    "ranking" -> {
                        Text("CLASIFICACIÓN FINAL", color = white, fontSize = 22.sp,
                            fontWeight = FontWeight.Black)
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                            names.indices.sortedBy { totals[it] }.forEachIndexed { position, index ->
                                Card(
                                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = playerColors[position % playerColors.size]
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text((position + 1).toString() + "°", color = white, fontSize = 22.sp,
                                            fontWeight = FontWeight.Black)
                                        Text(names[index], Modifier.weight(1f).padding(start = 12.dp),
                                            color = white, fontWeight = FontWeight.Bold)
                                        Text(totals[index].toString() + " pts", color = white,
                                            fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        ActionButton("FINALIZAR Y LIMPIAR PARTIDA") {
                            savedDraft = ""
                            store("")
                            names = List(4) { "" }
                            scores = List(4) { List(9) { "" } }
                            playerCount = 4
                            page = "home"
                        }
                        TextButton(onClick = { page = "game" }) {
                            Text("VOLVER A LA TABLA", color = white)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = red, contentColor = white,
            disabledContainerColor = Color(0xFF555555),
            disabledContentColor = Color(0xFFBBBBBB)
        )
    ) {
        Text(label, fontWeight = FontWeight.Black, fontSize = 14.sp,
            textAlign = TextAlign.Center)
    }
}

@Composable
private fun TableCell(
    text: String,
    header: Boolean = false,
    playerHeader: Boolean = false,
    shaded: Boolean = false,
    total: Boolean = false
) {
    val background = when {
        header || playerHeader || total -> red
        shaded -> Color(0xFFE5E5E5)
        else -> white
    }
    val foreground = if (header || playerHeader || total) white else black
    Box(
        Modifier.fillMaxWidth().height(52.dp).padding(2.dp)
            .background(background, RoundedCornerShape(8.dp)).padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text, color = foreground,
            fontWeight = FontWeight.Black,
            fontSize = if (header || playerHeader) 11.sp else 10.sp,
            textAlign = TextAlign.Center, maxLines = 2
        )
    }
}

@Composable
private fun lightFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = black, unfocusedTextColor = black,
    focusedContainerColor = white, unfocusedContainerColor = white,
    focusedBorderColor = red, unfocusedBorderColor = Color(0xFFBDBDBD),
    cursorColor = red, focusedLabelColor = red, unfocusedLabelColor = Color.DarkGray
)
