package com.arrowescape.tapsolve

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.*
import escape.ThemeRules

internal data class Palette(val name:String,val bg:Color,val surface:Color,val ink:Color,val primary:Color,val accent:Color,val arrows:List<Color>,val dark:Boolean=false) {
    fun scheme() = if(dark) darkColorScheme(primary=primary,onPrimary=Color(0xFF161126),secondary=accent,background=bg,onBackground=ink,surface=surface,onSurface=ink,surfaceVariant=surface,onSurfaceVariant=ink,outline=ink.copy(alpha=.55f)) else lightColorScheme(primary=primary,onPrimary=Color.White,secondary=accent,background=bg,onBackground=ink,surface=surface,onSurface=ink,surfaceVariant=bg,onSurfaceVariant=ink,outline=ink.copy(alpha=.55f))
}
private fun palette(name:String,bg:Long,surface:Long,ink:Long,primary:Long,accent:Long,vararg arrows:Long,dark:Boolean=false)=Palette(name,Color(bg),Color(surface),Color(ink),Color(primary),Color(accent),arrows.map{Color(it)},dark)
internal val palettes=listOf(
    palette("Candy Pop",0xFFFFF1FA,0xFFFFFFFF,0xFF633394,0xFF7C3AED,0xFFBE185D,0xFFDB2777,0xFF7C3AED,0xFF0284C7,0xFF047857,0xFFB45309),
    palette("Rainbow Melody",0xFFEEF2FF,0xFFFFFFFF,0xFF3730A3,0xFF4F46E5,0xFFBE185D,0xFFDC2626,0xFFB45309,0xFF15803D,0xFF0369A1,0xFF9333EA),
    palette("Ocean Splash",0xFFE0F7FF,0xFFFFFFFF,0xFF075985,0xFF0369A1,0xFF0F766E,0xFF0284C7,0xFF0F766E,0xFF6366F1,0xFFB45309,0xFFBE185D),
    palette("Midnight Dark",0xFF0F172A,0xFF1E293B,0xFFF8FAFC,0xFF38BDF8,0xFF34D399,0xFF38BDF8,0xFF34D399,0xFFFBBF24,0xFFA78BFA,0xFFFB7185,dark=true),
    palette("Tropical Paradise",0xFFE3FFF4,0xFFFFFFFF,0xFF115E59,0xFF0F766E,0xFFC2410C,0xFFC2410C,0xFF0F766E,0xFFB45309,0xFFBE185D,0xFF0369A1),
    palette("Sunset Glow",0xFFFFF0DF,0xFFFFFAF3,0xFF9A3412,0xFFC2410C,0xFFBE185D,0xFFBE185D,0xFFC2410C,0xFFB45309,0xFF9333EA,0xFFB91C1C),
    palette("Neon Galaxy",0xFF21113E,0xFF382459,0xFFFDF4FF,0xFFF0ABFC,0xFF22D3EE,0xFFF472B6,0xFF22D3EE,0xFFA3E635,0xFFC084FC,0xFFFBBF24,dark=true)
)
internal fun paletteAt(id:Int)=palettes.getOrElse(id){palettes.first()}

@Composable private fun motionPhase(enabled:Boolean):Float {
    if(!enabled)return 0f
    val transition=rememberInfiniteTransition(label="decorations")
    val phase by transition.animateFloat(0f,1f,infiniteRepeatable(tween(4200,easing=LinearEasing)),label="phase")
    return phase
}
@Composable internal fun FloatingArrows(p:Palette,animated:Boolean,modifier:Modifier=Modifier) {
    val phase=motionPhase(animated)
    Canvas(modifier){
        for(i in 0..4){
            val x=size.width*(.1f+i*.2f)
            val y=size.height*(if(i%2==0).35f else .65f)+sin((phase*2*PI+i).toDouble()).toFloat()*size.height*.1f
            val r=size.height*.17f
            val c=p.arrows[i]
            drawCircle(c.copy(alpha=.13f),r*1.55f,Offset(x,y))
            rotate(i*90f,Offset(x,y)){
                drawLine(c,Offset(x-r,y),Offset(x+r,y),r*.29f,StrokeCap.Round)
                drawLine(c,Offset(x+r,y),Offset(x+r*.2f,y-r*.65f),r*.29f,StrokeCap.Round)
                drawLine(c,Offset(x+r,y),Offset(x+r*.2f,y+r*.65f),r*.29f,StrokeCap.Round)
            }
        }
    }
}
@Composable internal fun ColorfulHome(m:Model) {
    val p=paletteAt(m.theme)
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit){entered=true}
    val scale by animateFloatAsState(if(entered||!m.motion)1f else .9f,label="logo")
    val phase=motionPhase(m.motion)
    val pulse=if(m.motion) .98f+.02f*sin(phase*2*PI).toFloat() else 1f
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){
        Spacer(Modifier.height(12.dp))
        Column(Modifier.graphicsLayer{scaleX=scale;scaleY=scale},horizontalAlignment=Alignment.CenterHorizontally){
            Text("ARROW",fontSize=38.sp,fontWeight=FontWeight.Black,color=p.ink,letterSpacing=2.sp)
            Text("ESCAPE",fontSize=46.sp,fontWeight=FontWeight.Black,color=p.primary)
            Text("MUSICAL ESCAPE",fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=3.sp,color=p.ink)
        }
        Box(Modifier.fillMaxWidth().height(86.dp)){
            FloatingArrows(p,m.motion,Modifier.fillMaxSize())
            Text("♪",Modifier.align(Alignment.TopStart).offset(x=15.dp),color=p.accent,fontSize=25.sp)
            Text("♫",Modifier.align(Alignment.BottomEnd).offset(x=(-12).dp),color=p.primary,fontSize=25.sp)
        }
        Text("Tap. Think. Make Music!",color=p.ink,fontSize=15.sp)
        Button(onClick={m.menuSound();m.start("Classic")},modifier=Modifier.fillMaxWidth().height(70.dp).graphicsLayer{scaleX=pulse;scaleY=pulse},shape=RoundedCornerShape(22.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.Transparent),contentPadding=PaddingValues(0.dp)){
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(p.primary,p.accent))),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Text("▶  PLAY",fontSize=24.sp,fontWeight=FontWeight.Black,color=Color.White);Text("Continue level ${m.unlocked}",color=Color.White,fontSize=13.sp)}}
        }
        ElevatedCard(onClick={m.claimDailyGift()},enabled=m.giftAvailable,modifier=Modifier.fillMaxWidth(),colors=CardDefaults.elevatedCardColors(containerColor=p.surface)){
            Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){Text("🎁",fontSize=26.sp);Column(Modifier.weight(1f).padding(start=10.dp)){Text(if(m.giftAvailable)"Daily gift" else "Gift collected",fontWeight=FontWeight.Bold,color=p.ink);Text(if(m.giftAvailable)"Claim 25 free coins" else "Come back tomorrow (UTC)",fontSize=12.sp,color=p.ink)}}
        }
        val modes=listOf(Triple("Daily","★",6),Triple("Relax","☘",1),Triple("Challenge","ϟ",16),Triple("Endless","∞",26))
        for(row in modes.chunked(2)) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
            for((mode,icon,threshold) in row){val available=m.unlocked>=threshold;ElevatedCard(onClick={m.menuSound();m.start(mode)},enabled=available,modifier=Modifier.weight(1f),colors=CardDefaults.elevatedCardColors(containerColor=p.surface)){
                Column(Modifier.fillMaxWidth().padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(icon,fontSize=27.sp,color=p.arrows[modes.indexOfFirst{it.first==mode}]);Text(if(mode=="Daily")"Daily Puzzle" else mode,fontWeight=FontWeight.Bold,color=p.ink);Text(if(available)"Play now" else "Unlock level $threshold",fontSize=11.sp,color=p.ink)}
            }}
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){listOf("Levels" to "levels","Themes" to "themes","Stats" to "stats","Settings" to "settings").forEach{(label,screen)->TextButton(onClick={m.menuSound();m.screen=screen},contentPadding=PaddingValues(4.dp)){Text(label,fontSize=12.sp)}}}
        TextButton(onClick={m.menuSound();m.screen="premium"}){Text(if(m.premium)"Premium active" else "Go premium")}
    }
}
@Composable internal fun ThemeShop(m:Model,ads:Ads){
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Text("Color your escape",fontSize=27.sp,fontWeight=FontWeight.Black)
        Text("Choose a palette for the home screen and puzzle board.")
        palettes.forEachIndexed{i,p->
            ElevatedCard(modifier=Modifier.fillMaxWidth(),colors=CardDefaults.elevatedCardColors(containerColor=p.bg)){
                Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){Text(p.name,Modifier.weight(1f),fontWeight=FontWeight.Bold,color=p.ink);if(i==m.theme)Text("✓ Selected",color=p.ink,fontSize=12.sp)}
                    Row(Modifier.fillMaxWidth().height(20.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)){p.arrows.forEach{Box(Modifier.weight(1f).fillMaxHeight().background(it,RoundedCornerShape(6.dp)))}}
                    val cost=ThemeRules.prices[i]
                    Button(onClick={m.selectTheme(i)},enabled=i!=m.theme&&(i in m.owned||m.coins>=cost),colors=ButtonDefaults.buttonColors(containerColor=p.primary,contentColor=if(p.dark)Color(0xFF161126)else Color.White),modifier=Modifier.fillMaxWidth()){
                        Text(if(i==m.theme)"Current theme" else if(i in m.owned)"Apply theme" else "Unlock • $cost coins")
                    }
                }
            }
        }
        OutlinedButton(onClick={ads.video({m.addCoins(30)})},enabled=ads.ready,modifier=Modifier.fillMaxWidth()){Text("Watch video • +30 coins")}
    }
}
@Composable internal fun Celebration(p:Palette,motion:Boolean){
    val phase=motionPhase(motion)
    Canvas(Modifier.fillMaxWidth().height(100.dp)){
        for(i in 0..34){val x=size.width*((i*37%101)/101f);val y=size.height*((i*.173f+phase)%1f);rotate(i*31f+phase*360,Offset(x,y)){drawRect(p.arrows[i%5],Offset(x,y),androidx.compose.ui.geometry.Size(7.dp.toPx(),4.dp.toPx()))}}
    }
}
