package com.arrowescape.tapsolve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.graphics.Brush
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
 private val audio=MusicalAudio(app); private val db=GameDatabase.open(app);private val data=mutableMapOf<String,String>();private val queue=Channel<List<Entry>>(Channel.UNLIMITED)
 var sound by mutableStateOf(true); private set
 var vibration by mutableStateOf(true); private set
 var combo by mutableIntStateOf(0); private set
 var loaded by mutableStateOf(false);private set
 var screen by mutableStateOf("home");var mode by mutableStateOf("Classic");var level by mutableIntStateOf(1);var unlocked by mutableIntStateOf(1);var coins by mutableIntStateOf(100);var wins by mutableIntStateOf(0);var premium by mutableStateOf(false);var motion by mutableStateOf(true); private set
 var giftAvailable by mutableStateOf(false); private set
 var dark by mutableStateOf(false);var theme by mutableIntStateOf(0);var owned by mutableStateOf(ThemeRules.free);var hint by mutableStateOf<Int?>(null);var notice by mutableStateOf("");var game by mutableStateOf(Game(Engine.level(1)));var busy by mutableStateOf(false);var stars by mutableStateOf(mapOf<Int,Int>());var failed by mutableStateOf(false);var currentDate by mutableStateOf("");var endlessSeed by mutableLongStateOf(1);var bonusAvailable by mutableStateOf(false);var lastReward by mutableIntStateOf(0)
 init{viewModelScope.launch{db.state().all().forEach{data[it.key]=it.value};unlocked=data["unlocked"]?.toIntOrNull()?:1;coins=data["coins"]?.toIntOrNull()?:100;wins=data["wins"]?.toIntOrNull()?:0;premium=data["premium"]=="true";val previousOwned=data["owned"]?.split(',')?.mapNotNull{it.toIntOrNull()}?.toSet().orEmpty();val migrated=data["paletteVersion"]!="2";owned=if(migrated)ThemeRules.migrate(previousOwned) else previousOwned+ThemeRules.free;theme=if(migrated)0 else (data["theme"]?.toIntOrNull()?:0).takeIf{it in owned&&it in palettes.indices}?:0;dark=paletteAt(theme).dark;motion=data["motion"]!="false";refreshGift();if(migrated)write("paletteVersion" to "2","theme" to theme.toString(),"owned" to owned.joinToString(","),"dark" to dark.toString());stars=data.filterKeys{it.startsWith("star:")}.mapNotNull{(k,v)->k.substringAfter(':').toIntOrNull()?.let{it to (v.toIntOrNull()?:0)}}.toMap();sound=data["sound"]!="false";vibration=data["vibration"]!="false";loaded=true;for(entries in queue)db.state().put(entries)}}
 private fun write(vararg pairs:Pair<String,String>){pairs.forEach{data[it.first]=it.second};queue.trySend(pairs.map{Entry(it.first,it.second)})}
 private fun puzzleKey()=when(mode){"Daily"->"daily:$currentDate";"Endless"->"endless:$endlessSeed";else->"$mode:$level"}
 fun save(){val k=puzzleKey();write("$k:removed" to game.removed.joinToString(","),"$k:mistakes" to game.mistakes.toString(),"$k:hints" to game.hints.toString())}
 fun start(m:String,l:Int=unlocked){if(busy)return;audio.stop();combo=0;busy=true;mode=m;level=l.coerceIn(1,1000);currentDate=LocalDate.now(ZoneOffset.UTC).toString();if(m=="Endless")endlessSeed=System.currentTimeMillis();val key=puzzleKey();val date=currentDate;val seed=endlessSeed;val lev=level;viewModelScope.launch{val p=withContext(Dispatchers.Default){when(m){"Daily"->Engine.generate(LocalDate.parse(date).toEpochDay(),8,24);"Endless"->Engine.generate(seed,10,36);else->Engine.level(lev)}};val removed=data["$key:removed"]?.split(',')?.mapNotNull{it.toIntOrNull()}.orEmpty();var restored=Game(p);for(id in removed){val next=restored.tap(id);if(next.removed.size==restored.removed.size)break;restored=next};game=if(restored.complete)Game(p) else restored.copy(mistakes=data["$key:mistakes"]?.toIntOrNull()?:0,hints=data["$key:hints"]?.toIntOrNull()?:0);failed=mode=="Challenge"&&game.mistakes>=3;hint=null;notice="Tap an arrow with a clear path";bonusAvailable=false;screen=if(failed)"failed" else "game";busy=false}}
 fun tap(id:Int){if(busy||screen!="game"||game.complete)return;val before=game;game=game.tap(id);if(before==game)return;hint=null;if(game.mistakes>before.mistakes){combo=0;notice="Blocked!";if(sound)audio.effect(R.raw.blocked);if(vibration)audio.vibrate(false)}else{combo++;notice=if(combo%8==0)"Musical combo!" else "Arrow escaped";if(sound)audio.note(game.removed.size-1);if(vibration)audio.vibrate(true)};if(game.complete){complete();if(sound)audio.celebrate(game.stars()==3)}else{save();if(mode=="Challenge"&&game.mistakes>=3){failed=true;screen="failed"}}}
 private fun complete(){val key=puzzleKey();val first=data["$key:cleared"]!="true";val rating=game.stars();val old=stars[level]?:0;val amount=when(mode){"Classic"->(rating-old).coerceAtLeast(0)*10;"Daily"->if(first)50 else 0;"Endless"->10;else->if(first)rating*10 else 0};if(mode=="Classic"){stars=stars+(level to maxOf(old,rating));unlocked=maxOf(unlocked,(level+1).coerceAtMost(1000))};coins+=amount;if(first)wins++;lastReward=amount;bonusAvailable=amount>0;val entries=mutableListOf("$key:cleared" to "true","$key:removed" to game.removed.joinToString(","),"$key:mistakes" to game.mistakes.toString(),"$key:hints" to game.hints.toString(),"coins" to coins.toString(),"unlocked" to unlocked.toString(),"wins" to wins.toString());if(mode=="Classic")entries.add("star:$level" to stars.getValue(level).toString());write(*entries.toTypedArray());screen="complete"}
 fun undo(){if(screen=="game"){val previous=game;game=game.undo();if(previous!=game){combo=0;if(sound)audio.effect(R.raw.undo)};hint=null;save()}}
 fun restart(){audio.stop();combo=0;game=Game(game.puzzle);failed=false;hint=null;screen="game";save()}
 fun requestHint(free:Boolean=false){if(hint!=null||game.complete||screen!="game")return;if(!free&&level>5&&coins<20){notice="Not enough coins. You can still solve or restart.";return};if(!free&&level>5)coins-=20;hint=game.hint();if(hint!=null&&sound)audio.effect(R.raw.hint);game=game.copy(hints=game.hints+1);val k=puzzleKey();write("coins" to coins.toString(),"$k:hints" to game.hints.toString())}
 fun addCoins(n:Int){if(n>0&&sound)audio.effect(R.raw.coin);coins+=n;write("coins" to coins.toString())}
 fun bonus(){if(!bonusAvailable)return;bonusAvailable=false;addCoins(lastReward)}
 fun updatePremium(v:Boolean){premium=v;write("premium" to v.toString())}
 fun toggleSound(){sound=!sound;if(!sound)audio.stop();write("sound" to sound.toString())}
 fun toggleVibration(){vibration=!vibration;write("vibration" to vibration.toString())}
 fun previewSound(){if(sound)audio.preview()}
 fun stopAudio(){audio.stop()}
 override fun onCleared(){audio.close();super.onCleared()}
 fun toggleMotion(){motion=!motion;write("motion" to motion.toString())}
 fun menuSound(){if(sound)audio.note(0)}
 fun refreshGift(){giftAvailable=ThemeRules.dailyGiftAvailable(LocalDate.now(ZoneOffset.UTC).toString(),data["giftDate"])}
 fun claimDailyGift(){val today=LocalDate.now(ZoneOffset.UTC).toString();if(!ThemeRules.dailyGiftAvailable(today,data["giftDate"]))return;coins+=25;giftAvailable=false;write("coins" to coins.toString(),"giftDate" to today);if(sound)audio.effect(R.raw.coin)}
 fun toggleDark(){selectTheme(if(dark)0 else 3)}
 fun selectTheme(i:Int){val selection=ThemeRules.select(i,coins,owned)?:return;coins=selection.coins;owned=selection.owned;theme=selection.selected;dark=paletteAt(theme).dark;write("coins" to coins.toString(),"owned" to owned.joinToString(","),"theme" to i.toString(),"dark" to dark.toString());menuSound()}
 fun recover(){game=game.copy(mistakes=2);failed=false;screen="game";save()}
}
class MainActivity:ComponentActivity(){private val model:Model by viewModels();private lateinit var ads:Ads;private lateinit var billing:Premium
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);ads=Ads(this);billing=Premium(this){model.updatePremium(it)};setContent{LaunchedEffect(model.loaded){if(model.loaded){ads.start();billing.connect()}};EscapeApp(model,ads,billing)}}
 override fun onResume(){super.onResume();model.refreshGift()}
 override fun onStop(){model.stopAudio();super.onStop()}
 override fun onDestroy(){billing.close();super.onDestroy()}
}
@Composable fun EscapeApp(m:Model,ads:Ads,billing:Premium){val p=paletteAt(m.theme);val blue=p.primary;val animatedBackground by animateColorAsState(p.bg,label="theme background");val background=if(m.motion)animatedBackground else p.bg;MaterialTheme(colorScheme=p.scheme()){Surface(Modifier.fillMaxSize(),color=background){Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(background,p.arrows[2].copy(alpha=.08f)))).safeDrawingPadding().padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally){
 LaunchedEffect(m.screen,m.loaded){if(m.loaded&&m.screen=="home")m.refreshGift()}
 BackHandler(m.screen!="home"){m.screen="home"};if(!m.loaded||m.busy){CircularProgressIndicator();return@Column}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){if(m.screen!="home")TextButton(onClick={m.screen="home"}){Text("‹ Home")}else Text("ARROW ESCAPE",fontWeight=FontWeight.Bold);Text("◉ ${m.coins}",color=p.ink,fontWeight=FontWeight.Bold)}
 when(m.screen){
 "home"->ColorfulHome(m)
 "levels"->{Text("Select level",fontSize=26.sp);LazyVerticalGrid(GridCells.Fixed(5),verticalArrangement=Arrangement.spacedBy(6.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)){items(1000){i->val l=i+1;OutlinedButton(onClick={m.start("Classic",l)},enabled=l<=m.unlocked,contentPadding=PaddingValues(2.dp)){Column(horizontalAlignment=Alignment.CenterHorizontally){Text("$l");Text("★".repeat(m.stars[l]?:0),fontSize=9.sp)}}}}}
 "game"->{Text("${m.mode} • Level ${m.level}",fontSize=24.sp,fontWeight=FontWeight.Bold);Text("${m.game.remaining.size} arrows left • ${m.game.mistakes} mistakes");LinearProgressIndicator(progress={m.game.removed.size.toFloat()/m.game.puzzle.arrows.size},modifier=Modifier.fillMaxWidth().padding(vertical=12.dp));BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){val side=minOf(maxWidth,maxHeight);Board(m.game,m.hint,m.theme,Modifier.size(side)){m.tap(it)}};Text(m.notice);if(m.combo>0)Text("Musical combo: ${(m.combo-1)%8+1}/8",color=blue);Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){OutlinedButton(onClick={m.requestHint()}){Text("Hint")};OutlinedButton(onClick={m.undo()}){Text("Undo")};OutlinedButton(onClick={m.restart()}){Text("Restart")}};TextButton(enabled=ads.ready,onClick={ads.video({m.requestHint(true)})}){Text("Watch video for a hint")};TextButton(onClick={m.screen="pause"}){Text("Pause")}}
 "pause"->{Text("Paused",fontSize=30.sp);Button(onClick={m.screen="game"}){Text("Resume")};TextButton(onClick={m.restart()}){Text("Restart")}}
 "complete"->{Celebration(p,m.motion);Text("LEVEL CLEAR!",fontSize=32.sp,fontWeight=FontWeight.Bold);Text("★".repeat(m.game.stars()),color=Color(0xFFFBBF24),fontSize=50.sp);Text("+${m.lastReward} coins • ${m.game.mistakes} mistakes");Button(onClick={ads.transition(m.wins,m.premium){if(m.mode=="Daily"||m.level==1000)m.screen="home" else m.start(m.mode,m.level+1)}},modifier=Modifier.fillMaxWidth()){Text("Next")};OutlinedButton(enabled=ads.ready&&m.bonusAvailable,onClick={ads.video({m.bonus()})}){Text("Watch video • double reward")}}
 "failed"->{Text("Challenge failed",fontSize=30.sp);Button(onClick={m.restart()}){Text("Restart free")};OutlinedButton(enabled=ads.ready,onClick={ads.video({m.recover()})}){Text("Watch video • extra attempt")}}
 "themes"->ThemeShop(m,ads)
 "stats"->{Text("Statistics",fontSize=28.sp);Text("Completed puzzles: ${m.wins}");Text("Campaign stars: ${m.stars.values.sum()}");Text("Highest unlocked: ${m.unlocked}");Text("Achievements",fontWeight=FontWeight.Bold);Text(if(m.wins>0)"✓ First Escape" else "○ First Escape");Text(if(m.wins>=100)"✓ Puzzle Master" else "○ Puzzle Master");Text(if(m.stars.values.count{it==3}>=10)"✓ Perfect Ten" else "○ Perfect Ten")}
 "settings"->{Text("Settings",fontSize=28.sp);Row(verticalAlignment=Alignment.CenterVertically){Text("Midnight mode");Switch(m.dark,{m.toggleDark()})};Row(verticalAlignment=Alignment.CenterVertically){Text("Animations");Switch(m.motion,{m.toggleMotion()})};Row(verticalAlignment=Alignment.CenterVertically){Text("Marimba sound");Switch(m.sound,{m.toggleSound()})};Row(verticalAlignment=Alignment.CenterVertically){Text("Vibration");Switch(m.vibration,{m.toggleVibration()})};OutlinedButton(enabled=m.sound,onClick={m.previewSound()}){Text("Preview Do Re Mi Fa So La Ti Do")};if(ads.privacyRequired)Button(onClick={ads.privacy()}){Text("Privacy choices")};Text("Gameplay progress is stored on this device. Ads and purchases require internet.")}
 "premium"->{Text("Premium",fontSize=30.sp);Text("Remove forced ads with a one-time purchase. Optional rewarded ads remain available.");Button(enabled=billing.price!=null&&!m.premium,onClick={billing.buy()}){Text(if(m.premium)"Owned" else billing.price?:"Price unavailable")};TextButton(onClick={billing.restore()}){Text("Restore purchase")};Text(billing.message)}
 }
}}}}
@Composable fun Board(game:Game,hint:Int?,theme:Int,modifier:Modifier,onTap:(Int)->Unit){val p=paletteAt(theme);val colors=p.arrows;val remaining=game.remaining;Canvas(modifier.background(p.surface,RoundedCornerShape(16.dp)).pointerInput(game){detectTapGestures{p->val unit=size.width.toFloat()/game.puzzle.size;val c=Cell((p.x/unit).toInt(),(p.y/unit).toInt());remaining.firstOrNull{c in it.cells}?.let{onTap(it.id)}}}){val u=size.width/game.puzzle.size;fun point(c:Cell)=Offset((c.x+.5f)*u,(c.y+.5f)*u)
 for(i in 0..game.puzzle.size){drawLine(p.ink.copy(alpha=.13f),Offset(i*u,0f),Offset(i*u,size.height));drawLine(p.ink.copy(alpha=.13f),Offset(0f,i*u),Offset(size.width,i*u))};for(a in remaining){val color=if(a.id==hint)p.ink else colors[a.id%colors.size];val head=point(a.cells.last());val d=Offset(a.direction.dx.toFloat(),a.direction.dy.toFloat());val tip=head+d*(u*.32f);val base=tip-d*(u*.24f);val perp=Offset(-d.y,d.x);val stroke=u*.12f;if(a.cells.size==1)drawLine(color,head-d*(u*.3f),tip,stroke,StrokeCap.Round)else{a.cells.zipWithNext().forEach{(x,y)->drawLine(color,point(x),point(y),stroke,StrokeCap.Round)};drawLine(color,head,tip,stroke,StrokeCap.Round)};drawLine(color,tip,base+perp*(u*.19f),stroke,StrokeCap.Round);drawLine(color,tip,base-perp*(u*.19f),stroke,StrokeCap.Round)}}}
