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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val levels=listOf("1 GRUPO","1 ESCALERA","2 GRUPOS","1 ESCALERA Y 1 GRUPO","2 ESCALERAS","3 GRUPOS","1 ESCALERA Y 2 GRUPOS","2 ESCALERAS Y 1 GRUPO","TODO")
private val colors=listOf(Color(0xFF7451C8),Color(0xFF08A99A),Color(0xFFFF963D),Color(0xFFE65378),Color(0xFF3988D8))
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val p=getSharedPreferences("telefunque",MODE_PRIVATE);setContent{GameApp(p.getString("draft","")!!,{p.edit().putString("draft",it).apply()})}}}
@Composable private fun GameApp(saved:String,store:(String)->Unit){
 var page by remember{mutableStateOf("home")}
 var n by remember{mutableIntStateOf(4)}
 var names by remember{mutableStateOf(List(4){""})}
 var scores by remember{mutableStateOf(List(4){List(9){""}})}
 val done=names.all{it.isNotBlank()}&&scores.all{r->r.size==9&&r.all{it.isNotBlank()&&it.toIntOrNull()!=null}}
 fun persist(){val a=JSONArray();names.forEachIndexed{i,name->val s=JSONArray();scores[i].forEach(s::put);a.put(JSONObject().put("name",name).put("scores",s))};store(JSONObject().put("players",a).toString())}
 fun resume(){try{val a=JSONObject(saved).getJSONArray("players");n=a.length().coerceIn(2,10);names=(0 until n).map{a.getJSONObject(it).optString("name")};scores=(0 until n).map{i->val s=a.getJSONObject(i).getJSONArray("scores");(0 until 9).map{s.optString(it,"")}};page="game"}catch(_:Exception){}}
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFFFC857))){
 Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17123D),Color(0xFF33205E),Color(0xFF102D50))))){
 Column(Modifier.fillMaxSize().padding(14.dp)){
 Text("🃏 TELEFUNQUE",fontSize=27.sp,fontWeight=FontWeight.Black,color=Color.White)
 Text("¡Que gane el mejor!",color=Color(0xFFFFD166))
 Spacer(Modifier.height(15.dp))
 when(page){
 "home"->{Text("¿Listos para jugar?",fontSize=24.sp,color=Color.White,fontWeight=FontWeight.Bold);Spacer(Modifier.height(16.dp));Button(onClick={n=4;names=List(4){""};scores=List(4){List(9){""}};page="setup"},modifier=Modifier.fillMaxWidth().height(55.dp)){Text("NUEVA PARTIDA")};if(saved.isNotBlank()){Spacer(Modifier.height(10.dp));Button(onClick={resume()},modifier=Modifier.fillMaxWidth().height(55.dp)){Text("REANUDAR PARTIDA")}}}
 "setup"->{Text("PARTICIPANTES",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold);Row(verticalAlignment=Alignment.CenterVertically){OutlinedButton(onClick={if(n>2){n--;names=names.take(n)}}){Text("-")};Text("  "+n+" jugadores  ",color=Color.White);OutlinedButton(onClick={if(n<10){n++;names=names+""}}){Text("+")}};Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){repeat(n){i->OutlinedTextField(names[i],{v->names=names.toMutableList().also{it[i]=v}},label={Text("Nombre completo "+(i+1))},modifier=Modifier.fillMaxWidth().padding(3.dp),singleLine=true)}};Button(onClick={if(names.all{it.isNotBlank()}&&names.map{it.trim().lowercase()}.distinct().size==n){names=names.map{it.trim()};scores=List(n){List(9){""}};persist();page="game"}},modifier=Modifier.fillMaxWidth().height(55.dp)){Text("COMENZAR")}}
 "game"->{Text("REGISTRO DE PUNTAJES",color=Color.White,fontWeight=FontWeight.Bold);Text("Ingresa enteros desde cero. Desliza la tabla.",color=Color.White,fontSize=11.sp);Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){Row(Modifier.horizontalScroll(rememberScrollState())){Column(Modifier.width(158.dp)){Cell("NIVEL");levels.forEachIndexed{i,l->Cell((i+1).toString()+". "+l,if(i%2==0)Color(0xFF33265F) else Color(0xFF40316F))};Cell("TOTAL");Cell("PUESTO")};names.forEachIndexed{p,name->Column(Modifier.width(100.dp)){Cell(name,colors[p%colors.size]);levels.forEachIndexed{l,_->OutlinedTextField(scores[p][l],{v->if(v.isEmpty()||(v.all{it.isDigit()}&&v.length<8)){scores=scores.toMutableList().also{rows->rows[p]=rows[p].toMutableList().also{it[l]=v}};persist()}},modifier=Modifier.height(54.dp).fillMaxWidth().padding(2.dp),singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),textStyle=androidx.compose.ui.text.TextStyle(color=Color.White,fontSize=14.sp))};val total=scores[p].sumOf{it.toIntOrNull()?:0};Cell(total.toString(),Color(0xFF087F79));Cell((1+scores.map{r->r.sumOf{it.toIntOrNull()?:0}}.count{it<total}).toString()+"°",Color(0xFF6243A8))}}}};Button(onClick={if(done)page="ranking"},enabled=done,modifier=Modifier.fillMaxWidth().height(55.dp)){Text("GUARDAR TABLA DE CLASIFICACIÓN")};Text(if(done)"Nueve niveles completos" else "Completa todos los puntajes de los nueve niveles",color=Color(0xFFFFD166),fontSize=11.sp);TextButton(onClick={page="home"}){Text("Inicio · progreso guardado",color=Color.White)}}
 "ranking"->{Text("CLASIFICACIÓN FINAL",fontSize=22.sp,color=Color.White,fontWeight=FontWeight.Bold);Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){names.indices.sortedBy{scores[it].sumOf{s->s.toInt()}}.forEachIndexed{pos,i->Card(Modifier.fillMaxWidth().padding(4.dp),colors=CardDefaults.cardColors(containerColor=colors[pos%colors.size])){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Text((pos+1).toString()+"°",color=Color.White,fontSize=22.sp);Text(names[i],Modifier.weight(1f).padding(start=10.dp),color=Color.White,fontWeight=FontWeight.Bold);Text(scores[i].sumOf{it.toInt()}.toString()+" pts",color=Color.White)}}}};Button(onClick={page="home";store("")},modifier=Modifier.fillMaxWidth().height(55.dp)){Text("FINALIZAR Y LIMPIAR PARTIDA")};TextButton(onClick={page="game"}){Text("Volver",color=Color.White)}}
 }
 }
 }
 }
}
@Composable private fun Cell(t:String,c:Color=Color(0xFF49377C)){Box(Modifier.fillMaxWidth().height(52.dp).padding(2.dp).background(c,RoundedCornerShape(8.dp)).padding(3.dp),contentAlignment=Alignment.Center){Text(t,color=Color.White,fontWeight=FontWeight.Bold,fontSize=11.sp,maxLines=2)}}
