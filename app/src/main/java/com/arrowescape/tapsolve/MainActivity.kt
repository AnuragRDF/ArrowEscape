package com.arrowescape.tapsolve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import escape.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.time.LocalDate
import java.time.ZoneOffset

class Model(app:Application):AndroidViewModel(app){
 private val db=GameDatabase.open(app);private val data=mutableMapOf<String,String>();private val queue=Channel<List<Entry>>(Channel.UNLIMITED)
 var loaded by mutableStateOf(false);private set
 var screen by mutableStateOf("home");var mode by mutableStateOf("Classic");var level by mutableIntStateOf(1);var unlocked by mutableIntStateOf(1);var coins by mutableIntStateOf(100);var wins by mutableIntStateOf(0);var premium by mutableStateOf(false);var dark by mutableStateOf(true);var theme by mutableIntStateOf(0);var owned by mutableStateOf(setOf(0,1));var hint by mutableStateOf<Int?>(null);var notice by mutableStateOf("");var game by mutableStateOf(Game(Engine.level(1)));var busy by mutableStateOf(false);var stars by mutableStateOf(mapOf<Int,Int>());var failed by mutableStateOf(false);var currentDate by mutableStateOf("");var endlessSeed by mutableLongStateOf(1);var bonusAvailable by mutableStateOf(false);var lastReward by mutableIntStateOf(0)
 init{viewModelScope.launch{db.state().all().forEach{data[it.key]=it.value};unlocked=data["unlocked"]?.toIntOrNull()?:1;coins=data["coins"]?.toIntOrNull()?:100;wins=data["wins"]?.toIntOrNull()?:0;premium=data["premium"]=="true";dark=data["dark"]!="false";theme=data["theme"]?.toIntOrNull()?:0;owned=data["owned"]?.split(',')?.mapNotNull{it.toIntOrNull()}?.toSet()?:setOf(0,1);stars=data.filterKeys{it.startsWith("star:")}.mapNotNull{(k,v)->k.substringAfter(':').toIntOrNull()?.let{it to (v.toIntOrNull()?:0)}}.toMap();loaded=true;for(entries in queue)db.state().put(entries)}}
 private fun write(vararg pairs:Pair<String,String>){pairs.forEach{data[it.first]=it.second};queue.trySend(pairs.map{Entry(it.first,it.second)})}
 private fun puzzleKey()=when(mode){"Daily"->"daily:$currentDate";"Endless"->"endless:$endlessSeed";else->"$mode:$level"}
 fun save(){val k=puzzleKey();write("$k:removed" to game.removed.joinToString(","),"$k:mistakes" to game.mistakes.toString(),"$k:hints" to game.hints.toString())}
 fun start(m:String,l:Int=unlocked){if(busy)return;busy=true;mode=m;level=l.coerceIn(1,1000);currentDate=LocalDate.now(ZoneOffset.UTC).toString();if(m=="Endless")endlessSeed=System.currentTimeMillis();val key=puzzleKey();val date=currentDate;val seed=endlessSeed;val lev=level;viewModelScope.launch{val p=withContext(Dispatchers.Default){when(m){"Daily"->Engine.generate(LocalDate.parse(date).toEpochDay(),8,24);"Endless"->Engine.generate(seed,10,36);else->Engine.level(lev)}};val removed=data["$key:removed"]?.split(',')?.mapNotNull{it.toIntOrNull()}.orEmpty();var restored=Game(p);for(id in removed){val next=restored.tap(id);if(next.removed.size==restored.removed.size)break;restored=next};game=if(restored.complete)Game(p) else restored.copy(mistakes=data["$key:mistakes"]?.toIntOrNull()?:0,hints=data["$key:hints"]?.toIntOrNull()?:0);failed=mode=="Challenge"&&game.mistakes>=3;hint=null;notice="Tap an arrow with a clear path";bonusAvailable=false;screen=if(failed)"failed" else "game";busy=false}}
 fun tap(id:Int){if(busy||screen!="game"||game.complete)return;val before=game;game=game.tap(id);if(before==game)return;hint=null;notice=if(game.mistakes>before.mistakes)"Blocked!" else "Arrow escaped";if(game.complete){complete()}else{save();if(mode=="Challenge"&&game.mistakes>=3){failed=true;screen="failed"}}}
 private fun complete(){val key=puzzleKey();val first=data["$key:cleared"]!="true";val rating=game.stars();val old=stars[level]?:0;val amount=when(mode){"Classic"->(rating-old).coerceAtLeast(0)*10;"Daily"->if(first)50 else 0;"Endless"->10;else->if(first)rating*10 else 0};if(mode=="Classic"){stars=stars+(level to maxOf(old,rating));unlocked=maxOf(unlocked,(level+1).coerceAtMost(1000))};coins+=amount;if(first)wins++;lastReward=amount;bonusAvailable=amount>0;val entries=mutableListOf("$key:cleared" to "true","$key:removed" to game.removed.joinToString(","),"$key:mistakes" to game.mistakes.toString(),"$key:hints" to game.hints.toString(),"coins" to coins.toString(),"unlocked" to unlocked.toString(),"wins" to wins.toString());if(mode=="Classic")entries.add("star:$level" to stars.getValue(level).toString());write(*entries.toTypedArray());screen="complete"}
 fun undo(){if(screen=="game"){game=game.undo();hint=null;save()}}
 fun restart(){game=Game(game.puzzle);failed=false;hint=null;screen="game";save()}
 fun requestHint(free:Boolean=false){if(hint!=null||game.complete||screen!="game")return;if(!free&&level>5&&coins<20){notice="Not enough coins. You can still solve or restart.";return};if(!free&&level>5)coins-=20;hint=game.hint();game=game.copy(hints=game.hints+1);val k=puzzleKey();write("coins" to coins.toString(),"$k:hints" to game.hints.toString())}
 fun addCoins(n:Int){coins+=n;write("coins" to coins.toString())}
 fun bonus(){if(!bonusAvailable)return;bonusAvailable=false;addCoins(lastReward)}
 fun updatePremium(v:Boolean){premium=v;write("premium" to v.toString())}
 fun toggleDark(){dark=!dark;write("dark" to dark.toString())}
 fun selectTheme(i:Int){if(i !in owned){val cost=i*150;if(coins<cost)return;coins-=cost;owned=owned+i};theme=i;write("coins" to coins.toString(),"owned" to owned.joinToString(","),"theme" to i.toString())}
 fun recover(){game=game.copy(mistakes=2);failed=false;screen="game";save()}
}
class MainActivity:ComponentActivity(){private val model:Model by viewModels();private lateinit var ads:Ads;private lateinit var billing:Premium
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);ads=Ads(this);billing=Premium(this){model.updatePremium(it)};setContent{LaunchedEffect(model.loaded){if(model.loaded){ads.start();billing.connect()}};EscapeApp(model,ads,billing)}}
 override fun onDestroy(){billing.close();super.onDestroy()}
}
@Composable fun EscapeApp(m:Model,ads:Ads,billing:Premium){val blue=Color(0xFF38BDF8);MaterialTheme(colorScheme=if(m.dark)darkColorScheme(primary=blue,background=Color(0xFF0F172A),surface=Color(0xFF1E293B))else lightColorScheme(primary=Color(0xFF0369A1))){Surface(Modifier.fillMaxSize()){Column(Modifier.safeDrawingPadding().padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally){
 BackHandler(m.screen!="home"){m.screen="home"};if(!m.loaded||m.busy){CircularProgressIndicator();return@Column}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){if(m.screen!="home")TextButton(onClick={m.screen="home"}){Text("‹ Home")}else Text("ARROW ESCAPE",fontWeight=FontWeight.Bold);Text("◉ ${m.coins}",color=Color(0xFFD97706),fontWeight=FontWeight.Bold)}
 when(m.screen){
 "home"->Column(Modifier.verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)){Spacer(Modifier.height(24.dp));Text("ARROW",fontSize=42.sp,fontWeight=FontWeight.Black);Text("ESCAPE",fontSize=48.sp,fontWeight=FontWeight.Black,color=blue);Text("TAP & SOLVE",letterSpacing=4.sp);Spacer(Modifier.height(12.dp));Button(onClick={m.start("Classic")},modifier=Modifier.fillMaxWidth().height(62.dp)){Text("Play • Level ${m.unlocked}",fontSize=20.sp)};OutlinedButton(onClick={m.screen="levels"},modifier=Modifier.fillMaxWidth()){Text("Select level")};for(mode in listOf("Relax","Daily","Challenge","Endless")){val threshold=when(mode){"Daily"->6;"Challenge"->16;"Endless"->26;else->1};OutlinedButton(onClick={m.start(mode)},enabled=m.unlocked>=threshold,modifier=Modifier.fillMaxWidth()){Text(if(m.unlocked>=threshold)mode else "$mode • unlock at level $threshold")}};Row{TextButton(onClick={m.screen="themes"}){Text("Themes")};TextButton(onClick={m.screen="stats"}){Text("Stats")};TextButton(onClick={m.screen="settings"}){Text("Settings")}};TextButton(onClick={m.screen="premium"}){Text(if(m.premium)"Premium active" else "Go premium")}}
 "levels"->{Text("Select level",fontSize=26.sp);LazyVerticalGrid(GridCells.Fixed(5),verticalArrangement=Arrangement.spacedBy(6.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)){items(1000){i->val l=i+1;OutlinedButton(onClick={m.start("Classic",l)},enabled=l<=m.unlocked,contentPadding=PaddingValues(2.dp)){Column(horizontalAlignment=Alignment.CenterHorizontally){Text("$l");Text("★".repeat(m.stars[l]?:0),fontSize=9.sp)}}}}}
 "game"->{Text("${m.mode} • Level ${m.level}",fontSize=24.sp,fontWeight=FontWeight.Bold);Text("${m.game.remaining.size} arrows left • ${m.game.mistakes} mistakes");LinearProgressIndicator(progress={m.game.removed.size.toFloat()/m.game.puzzle.arrows.size},modifier=Modifier.fillMaxWidth().padding(vertical=12.dp));BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){val side=minOf(maxWidth,maxHeight);Board(m.game,m.hint,m.theme,Modifier.size(side)){m.tap(it)}};Text(m.notice);Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){OutlinedButton(onClick={m.requestHint()}){Text("Hint")};OutlinedButton(onClick={m.undo()}){Text("Undo")};OutlinedButton(onClick={m.restart()}){Text("Restart")}};TextButton(enabled=ads.ready,onClick={ads.video({m.requestHint(true)})}){Text("Watch video for a hint")};TextButton(onClick={m.screen="pause"}){Text("Pause")}}
 "pause"->{Text("Paused",fontSize=30.sp);Button(onClick={m.screen="game"}){Text("Resume")};TextButton(onClick={m.restart()}){Text("Restart")}}
 "complete"->{Spacer(Modifier.height(50.dp));Text("LEVEL CLEAR!",fontSize=32.sp,fontWeight=FontWeight.Bold);Text("★".repeat(m.game.stars()),color=Color(0xFFFBBF24),fontSize=50.sp);Text("+${m.lastReward} coins • ${m.game.mistakes} mistakes");Button(onClick={ads.transition(m.wins,m.premium){if(m.mode=="Daily"||m.level==1000)m.screen="home" else m.start(m.mode,m.level+1)}},modifier=Modifier.fillMaxWidth()){Text("Next")};OutlinedButton(enabled=ads.ready&&m.bonusAvailable,onClick={ads.video({m.bonus()})}){Text("Watch video • double reward")}}
 "failed"->{Text("Challenge failed",fontSize=30.sp);Button(onClick={m.restart()}){Text("Restart free")};OutlinedButton(enabled=ads.ready,onClick={ads.video({m.recover()})}){Text("Watch video • extra attempt")}}
 "themes"->{Text("Themes",fontSize=28.sp);for(i in 0..5){OutlinedButton(onClick={m.selectTheme(i)},modifier=Modifier.fillMaxWidth()){Text(listOf("Sky","Ocean","Neon","Galaxy","Sunset","Mint")[i]+if(i==m.theme)" • selected" else if(i in m.owned)" • unlocked" else " • ${i*150} coins")}}}
 "stats"->{Text("Statistics",fontSize=28.sp);Text("Completed puzzles: ${m.wins}");Text("Campaign stars: ${m.stars.values.sum()}");Text("Highest unlocked: ${m.unlocked}");Text("Achievements",fontWeight=FontWeight.Bold);Text(if(m.wins>0)"✓ First Escape" else "○ First Escape");Text(if(m.wins>=100)"✓ Puzzle Master" else "○ Puzzle Master");Text(if(m.stars.values.count{it==3}>=10)"✓ Perfect Ten" else "○ Perfect Ten")}
 "settings"->{Text("Settings",fontSize=28.sp);Row(verticalAlignment=Alignment.CenterVertically){Text("Dark mode");Switch(m.dark,{m.toggleDark()})};if(ads.privacyRequired)Button(onClick={ads.privacy()}){Text("Privacy choices")};Text("Gameplay progress is stored on this device. Ads and purchases require internet.")}
 "premium"->{Text("Premium",fontSize=30.sp);Text("Remove forced ads with a one-time purchase. Optional rewarded ads remain available.");Button(enabled=billing.price!=null&&!m.premium,onClick={billing.buy()}){Text(if(m.premium)"Owned" else billing.price?:"Price unavailable")};TextButton(onClick={billing.restore()}){Text("Restore purchase")};Text(billing.message)}
 }
}}}}
@Composable fun Board(game:Game,hint:Int?,theme:Int,modifier:Modifier,onTap:(Int)->Unit){val colors=listOf(Color(0xFF38BDF8),Color(0xFF34D399),Color(0xFFFBBF24),Color(0xFFA78BFA),Color(0xFFFB7185));val remaining=game.remaining;Canvas(modifier.background(Color(0xFF172337),RoundedCornerShape(16.dp)).pointerInput(game){detectTapGestures{p->val unit=size.width.toFloat()/game.puzzle.size;val c=Cell((p.x/unit).toInt(),(p.y/unit).toInt());remaining.firstOrNull{c in it.cells}?.let{onTap(it.id)}}}){val u=size.width/game.puzzle.size;fun point(c:Cell)=Offset((c.x+.5f)*u,(c.y+.5f)*u)
 for(i in 0..game.puzzle.size){drawLine(Color(0xFF334155),Offset(i*u,0f),Offset(i*u,size.height));drawLine(Color(0xFF334155),Offset(0f,i*u),Offset(size.width,i*u))};for(a in remaining){val color=if(a.id==hint)Color.White else colors[(a.id+theme)%colors.size];val head=point(a.cells.last());val d=Offset(a.direction.dx.toFloat(),a.direction.dy.toFloat());val tip=head+d*(u*.32f);val base=tip-d*(u*.24f);val perp=Offset(-d.y,d.x);val stroke=u*.12f;if(a.cells.size==1)drawLine(color,head-d*(u*.3f),tip,stroke,StrokeCap.Round)else{a.cells.zipWithNext().forEach{(x,y)->drawLine(color,point(x),point(y),stroke,StrokeCap.Round)};drawLine(color,head,tip,stroke,StrokeCap.Round)};drawLine(color,tip,base+perp*(u*.19f),stroke,StrokeCap.Round);drawLine(color,tip,base-perp*(u*.19f),stroke,StrokeCap.Round)}}}
