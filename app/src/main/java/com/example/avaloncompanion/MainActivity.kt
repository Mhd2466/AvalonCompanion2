package com.example.avaloncompanion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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

private val Night = Color(0xFF101016)
private val Panel = Color(0xFF1D1B27)
private val Gold = Color(0xFFD6B56D)
private val Red = Color(0xFFB94A55)
private val Green = Color(0xFF4F9B75)
private val Muted = Color(0xFFB7B2C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16, 16, 22)
        window.navigationBarColor = android.graphics.Color.rgb(16, 16, 22)
        setContent { AvalonApp() }
    }
}

private enum class Screen { HOME, MISSION_SETUP, MATCH_SETUP, PASS_DEVICE, VOTE, PASS_NEXT, RESULT, FINISHED, ROLE_SETUP, ROLE_NAMES, ROLE_SELECT, ROLE_PASS, ROLE_REVEAL, ROLE_DONE }
private enum class Role(val title: String, val team: String, val description: String) {
    MERLIN("مرلین", "خیر", "هویت افراد تیم شر را می‌شناسد، اما موردرد را نمی‌شناسد. باید هویتش را از آدمکش پنهان کند."),
    PERCIVAL("پرسیوال", "خیر", "مرلین و مورگانا را به‌عنوان دو گزینه احتمالی مرلین می‌شناسد، اما نمی‌داند کدام‌یک مرلین است."),
    LOYAL("خدمت‌گزار وفادار آرتور", "خیر", "قدرت ویژه‌ای ندارد؛ با استدلال و رأی‌دادن به پیروزی تیم خیر کمک می‌کند."),
    MORGANA("مورگانا", "شر", "برای پرسیوال مانند مرلین دیده می‌شود. طبق قوانین تیم شر، هم‌تیمی‌های قابل‌شناسایی‌اش را می‌بیند."),
    MORDRED("موردرد", "شر", "از دید مرلین پنهان است. طبق قوانین تیم شر، هم‌تیمی‌های قابل‌شناسایی‌اش را می‌بیند."),
    OBERON("اوبرون", "شر", "از دیگر اعضای تیم شر پنهان است و آن‌ها نیز او را نمی‌شناسند."),
    ASSASSIN("آدمکش", "شر", "در پایان بازی می‌تواند هویت مرلین را حدس بزند؛ اجرای این مرحله خارج از اپلیکیشن است."),
    MINION("خدمت‌گزار موردرد", "شر", "قدرت ویژه‌ای ندارد؛ طبق قوانین تیم شر، هم‌تیمی‌های قابل‌شناسایی‌اش را می‌بیند."),
    LOVER("عاشق", "خیر", "هویت معشوق را می‌شناسد و اطلاعات نقش دیگری دریافت نمی‌کند."),
    BELOVED("معشوق", "خیر", "هویت عاشق را می‌شناسد و اطلاعات نقش دیگری دریافت نمی‌کند.")
}

private val missionTable = mapOf(5 to listOf(2,3,2,3,3), 6 to listOf(2,3,4,3,4), 7 to listOf(2,3,3,4,4), 8 to listOf(3,4,4,5,5), 9 to listOf(3,4,4,5,5), 10 to listOf(3,4,4,5,5))
private val evilCounts = mapOf(5 to 2, 6 to 2, 7 to 3, 8 to 3, 9 to 3, 10 to 4)

@Composable fun AvalonApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var playerCount by remember { mutableIntStateOf(5) }
    var playersText by remember { mutableStateOf("5") }
    var teamText by remember { mutableStateOf("2") }
    var matchNumber by remember { mutableIntStateOf(1) }
    var teamSize by remember { mutableIntStateOf(2) }
    var currentVoter by remember { mutableIntStateOf(1) }
    var votes by remember { mutableStateOf(listOf<Boolean>()) }
    var wins by remember { mutableIntStateOf(0) }; var losses by remember { mutableIntStateOf(0) }
    var matchResults by remember { mutableStateOf(listOf<Boolean>()) }
    var error by remember { mutableStateOf("") }

    var roleCountText by remember { mutableStateOf("5") }
    var roleNames by remember { mutableStateOf(listOf<String>()) }
    var selectedRoles by remember { mutableStateOf(setOf(Role.MERLIN, Role.PERCIVAL, Role.MORGANA, Role.ASSASSIN)) }
    var dealtRoles by remember { mutableStateOf(listOf<Role>()) }
    var roleIndex by remember { mutableIntStateOf(0) }
    var roleShown by remember { mutableStateOf(false) }

    fun resetMission() { matchNumber=1; wins=0; losses=0; matchResults= emptyList(); teamText=missionTable[playerCount]!![0].toString(); screen=Screen.MATCH_SETUP; error="" }
    fun finishMatch(v: List<Boolean>) { val ok=v.all{it}; if(ok) wins++ else losses++; matchResults=matchResults+ok; screen=Screen.RESULT }
    fun castVote(v: Boolean) { val next=votes+v; votes=next; if(currentVoter==teamSize) finishMatch(next) else screen=Screen.PASS_NEXT }
    fun prepareNames(n:Int) { roleNames=List(n){""}; roleCountText=n.toString(); error=""; screen=Screen.ROLE_NAMES }

    MaterialTheme(colorScheme=darkColorScheme(primary=Gold, secondary=Red, background=Night, surface=Panel, onPrimary=Night, onBackground=Color.White, onSurface=Color.White)) {
        BackHandler(enabled=screen!=Screen.HOME) {
            screen = when(screen) {
                Screen.MISSION_SETUP, Screen.ROLE_SETUP -> Screen.HOME
                Screen.MATCH_SETUP -> Screen.MISSION_SETUP
                Screen.ROLE_NAMES -> Screen.ROLE_SETUP
                Screen.ROLE_SELECT -> Screen.ROLE_NAMES
                Screen.ROLE_PASS, Screen.ROLE_REVEAL, Screen.ROLE_DONE -> Screen.HOME
                Screen.VOTE, Screen.PASS_NEXT -> screen
                else -> Screen.MATCH_SETUP
            }
        }
        Surface(Modifier.fillMaxSize(), color=Night) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Spacer(Modifier.height(4.dp)); Text("A", color=Gold, fontSize=42.sp, fontWeight=FontWeight.Black); Text("آوالون", color=Gold, fontSize=28.sp, fontWeight=FontWeight.Bold)
                when(screen) {
                    Screen.HOME -> {
                        Text("همراه بازی آوالون", color=Muted)
                        CardPanel {
                            Text("مدیریت مراحل", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Bold)
                            Text("انتخاب اعضای هر مأموریت، رأی‌گیری مخفی و ثبت نتیجه پنج مأموریت.", color=Muted, textAlign=TextAlign.Center)
                            GoldButton("ورود به مدیریت مراحل") { screen=Screen.MISSION_SETUP }
                        }
                        CardPanel {
                            Text("پخش تصادفی نقش‌ها", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Bold)
                            Text("ثبت نام بازیکنان، انتخاب نقش‌ها و نمایش خصوصی اطلاعات هر نقش.", color=Muted, textAlign=TextAlign.Center)
                            GoldButton("ورود به پخش نقش‌ها") { screen=Screen.ROLE_SETUP }
                        }
                    }
                    Screen.MISSION_SETUP -> CardPanel {
                        Text("مدیریت مراحل", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Bold)
                        Text("تعداد بازیکنان را مشخص کن. تعداد اعضای پنج مأموریت خودکار تعیین می‌شود.", color=Muted, textAlign=TextAlign.Center)
                        NumberField("تعداد بازیکنان (۵ تا ۱۰)", playersText) { playersText=it }
                        if(error.isNotBlank()) ErrorText(error)
                        GoldButton("ادامه") { val n=playersText.toIntOrNull(); if(n==null || n !in 5..10) error="تعداد بازیکنان باید بین ۵ تا ۱۰ باشد." else { playerCount=n; resetMission() } }
                    }
                    Screen.MATCH_SETUP -> {
                        ScoreStrip(wins,losses,matchNumber)
                        CardPanel {
                            Text("مأموریت $matchNumber از ۵", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Bold)
                            Text("تعداد اعضای این مأموریت: ${missionTable[playerCount]!![matchNumber-1]} نفر", color=Color.White)
                            Text("اعضای مأموریت را انتخاب کنید و تعدادشان را در صورت نیاز تغییر دهید.", color=Muted, textAlign=TextAlign.Center)
                            NumberField("تعداد رأی‌دهندگان", teamText) { teamText=it }
                            if(error.isNotBlank()) ErrorText(error)
                            GoldButton("شروع رأی‌گیری") { val n=teamText.toIntOrNull(); if(n==null || n !in 1..playerCount) error="تعداد باید بین ۱ تا $playerCount باشد." else {teamSize=n;currentVoter=1;votes= emptyList();error="";screen=Screen.PASS_DEVICE} }
                            OutlinedButton(onClick={screen=Screen.HOME}, modifier=Modifier.fillMaxWidth()) { Text("بازگشت به منوی اصلی") }
                        }
                        History(matchResults)
                    }
                    Screen.PASS_DEVICE -> CardPanel { Text("آماده‌سازی رأی", color=Gold, fontSize=22.sp); Text("گوشی را به شرکت‌کننده شماره $currentVoter بدهید.", color=Color.White, textAlign=TextAlign.Center); Text("مطمئن شوید دیگران صفحه را نمی‌بینند.", color=Muted); GoldButton("من آماده‌ام") { screen=Screen.VOTE } }
                    Screen.VOTE -> CardPanel { Text("رأی شرکت‌کننده $currentVoter", color=Gold, fontSize=22.sp); Text("آیا این مأموریت موفق باشد؟", color=Color.White); Text("رأی تو تا پایان مخفی می‌ماند.", color=Muted); Button(onClick={castVote(true)}, modifier=Modifier.fillMaxWidth().height(56.dp), colors=ButtonDefaults.buttonColors(containerColor=Green)){Text("بله")}; Button(onClick={castVote(false)}, modifier=Modifier.fillMaxWidth().height(56.dp), colors=ButtonDefaults.buttonColors(containerColor=Red)){Text("خیر")} }
                    Screen.PASS_NEXT -> CardPanel { Text("رأی ثبت شد", color=Gold, fontSize=22.sp); Text("گوشی را به نفر بعدی بدهید. نتیجه رأی‌های قبلی نمایش داده نمی‌شود.", color=Muted, textAlign=TextAlign.Center); GoldButton("ادامه") { currentVoter++;screen=Screen.PASS_DEVICE } }
                    Screen.RESULT -> { val ok=matchResults.last(); CardPanel { Text(if(ok)"موفقیت مأموریت" else "شکست مأموریت", color=if(ok)Green else Red, fontSize=24.sp, fontWeight=FontWeight.Bold); Text(if(ok)"همه رأی‌ها بله بود." else "حداقل یک رأی خیر ثبت شد.", color=Muted); ScoreStrip(wins,losses,matchNumber); History(matchResults); if(wins>=3 || losses>=3 || matchNumber==5) GoldButton("بازگشت به منوی اصلی") { screen=Screen.HOME } else GoldButton("مأموریت بعدی") { matchNumber++;teamText=missionTable[playerCount]!![matchNumber-1].toString();screen=Screen.MATCH_SETUP } } }
                    Screen.FINISHED -> Unit
                    Screen.ROLE_SETUP -> CardPanel {
                        Text("پخش نقش‌ها", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Bold)
                        Text("تعداد بازیکنان را وارد کن.", color=Muted)
                        NumberField("تعداد بازیکنان (۵ تا ۱۰)", roleCountText) { roleCountText=it }
                        if(error.isNotBlank()) ErrorText(error)
                        GoldButton("ثبت تعداد و ورود اسامی") { val n=roleCountText.toIntOrNull(); if(n==null || n !in 5..10) error="تعداد بازیکنان باید بین ۵ تا ۱۰ باشد." else prepareNames(n) }
                    }
                    Screen.ROLE_NAMES -> CardPanel {
                        Text("نام بازیکنان", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Bold)
                        Text("اسم هر بازیکن را وارد کن. اسم‌ها باید متفاوت باشند.", color=Muted, textAlign=TextAlign.Center)
                        roleNames.forEachIndexed { i,name -> OutlinedTextField(value=name,onValueChange={v->roleNames=roleNames.toMutableList().also{it[i]=v}},label={Text("بازیکن ${i+1}")},singleLine=true,modifier=Modifier.fillMaxWidth(),colors=fieldColors()) }
                        if(error.isNotBlank()) ErrorText(error)
                        GoldButton("انتخاب نقش‌ها") { val clean=roleNames.map{it.trim()}; if(clean.any{it.isBlank()}) error="نام همه بازیکنان را وارد کن." else if(clean.map{it.lowercase()}.toSet().size!=clean.size) error="نام بازیکنان نباید تکراری باشد." else {roleNames=clean;screen=Screen.ROLE_SELECT;error=""} }
                    }
                    Screen.ROLE_SELECT -> {
                        CardPanel {
                            Text("انتخاب نقش‌های ویژه", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Bold)
                            Text("نقش‌های عادی به‌صورت خودکار برای تکمیل تعداد بازیکنان اضافه می‌شوند.", color=Muted, textAlign=TextAlign.Center)
                            Role.entries.filter{it !in listOf(Role.LOYAL,Role.MINION,Role.LOVER,Role.BELOVED)}.forEach { role -> Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Checkbox(checked=role in selectedRoles,onCheckedChange={checked->selectedRoles=if(checked)selectedRoles+role else selectedRoles-role},colors=CheckboxDefaults.colors(checkedColor=Gold)); Column(Modifier.weight(1f)){Text(role.title,color=Color.White,fontWeight=FontWeight.SemiBold);Text("تیم ${role.team}",color=if(role.team=="شر")Red else Green,fontSize=12.sp)} } }
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Checkbox(checked=Role.LOVER in selectedRoles,onCheckedChange={checked->selectedRoles=if(checked)selectedRoles+Role.LOVER+Role.BELOVED else selectedRoles-Role.LOVER-Role.BELOVED},colors=CheckboxDefaults.colors(checkedColor=Gold));Column{Text("زوج عاشق و معشوق",color=Color.White);Text("هر دو با هم انتخاب می‌شوند و جای دو نقش عادی را می‌گیرند.",color=Muted,fontSize=12.sp)}}
                            val validation=validateRoles(roleNames.size,selectedRoles)
                            Text(validation.first,color=if(validation.second)Green else Red,textAlign=TextAlign.Center)
                            GoldButton("تقسیم تصادفی نقش‌ها") { if(validation.second) { dealtRoles=buildRoleList(roleNames.size,selectedRoles).shuffled(); roleIndex=0;roleShown=false;screen=Screen.ROLE_PASS } else error=validation.first }
                            if(error.isNotBlank()) ErrorText(error)
                        }
                    }
                    Screen.ROLE_PASS -> CardPanel { Text("پخش نقش‌ها", color=Gold, fontSize=22.sp); Text("گوشی را به ${roleNames[roleIndex]} بدهید.", color=Color.White, fontSize=20.sp, textAlign=TextAlign.Center); Text("بازیکنان دیگر صفحه را نبینند.", color=Muted); GoldButton("نمایش نقش من") { roleShown=true;screen=Screen.ROLE_REVEAL } }
                    Screen.ROLE_REVEAL -> {
                        val role=dealtRoles[roleIndex]
                        val info=roleKnowledge(role,roleIndex,roleNames,dealtRoles)
                        CardPanel {
                            Text(roleNames[roleIndex], color=Gold, fontSize=20.sp, fontWeight=FontWeight.Bold)
                            Text("نقش شما: ${role.title}", color=if(role.team=="شر")Red else Green, fontSize=25.sp, fontWeight=FontWeight.Bold)
                            Text("تیم ${role.team}", color=if(role.team=="شر")Red else Green)
                            Divider(color=Gold.copy(alpha=.4f))
                            Text("اطلاعات اختصاصی شما", color=Gold, fontWeight=FontWeight.Bold)
                            Text(info, color=Color.White, textAlign=TextAlign.Center)
                            Divider(color=Gold.copy(alpha=.4f))
                            Text("قدرت نقش", color=Gold, fontWeight=FontWeight.Bold)
                            Text(role.description, color=Muted, textAlign=TextAlign.Center)
                            Text("این اطلاعات فقط همین یک‌بار نمایش داده می‌شود.", color=Red, fontSize=12.sp)
                            GoldButton("مخفی کردن و تحویل گوشی") { roleShown=false; if(roleIndex==roleNames.lastIndex) screen=Screen.ROLE_DONE else {roleIndex++;screen=Screen.ROLE_PASS} }
                        }
                    }
                    Screen.ROLE_DONE -> CardPanel { Text("پخش نقش‌ها تمام شد", color=Gold, fontSize=24.sp, fontWeight=FontWeight.Bold); Text("همه بازیکنان نقش خود را مشاهده کردند. حالا می‌توانید بازی را خارج از اپلیکیشن آغاز کنید.", color=Muted, textAlign=TextAlign.Center); GoldButton("بازگشت به منوی اصلی") { screen=Screen.HOME } }
                }
                Spacer(Modifier.height(10.dp))
                Text("قانون مأموریت: حتی یک رأی «خیر» باعث شکست مأموریت می‌شود.", color=Muted, fontSize=11.sp, textAlign=TextAlign.Center)
            }
        }
    }
}

private fun validateRoles(n:Int, selected:Set<Role>):Pair<String,Boolean> {
    if((Role.LOVER in selected)!=(Role.BELOVED in selected)) return "عاشق و معشوق باید با هم انتخاب شوند." to false
    val special=selected.size
    if(special>n) return "تعداد نقش‌های انتخاب‌شده از تعداد بازیکنان بیشتر است." to false
    val evil=selected.count{it.team=="شر"}
    if(evil>evilCounts[n]!!) return "تعداد نقش‌های شر بیشتر از حد مجاز برای $n بازیکن است." to false
    val goodSpecial=selected.count{it.team=="خیر"}
    val goodTotal=n-evilCounts[n]!!
    if(goodSpecial>goodTotal) return "تعداد نقش‌های خیر بیشتر از ظرفیت تیم خیر است." to false
    return "ترکیب معتبر است: ${goodTotal-goodSpecial} خدمت‌گزار عادی خیر و ${evilCounts[n]!!-evil} خدمت‌گزار عادی شر اضافه می‌شود." to true
}
private fun buildRoleList(n:Int, selected:Set<Role>):List<Role> {
    val evilTarget=evilCounts[n]!!
    val evilSelected=selected.filter{it.team=="شر"}
    val goodSelected=selected.filter{it.team=="خیر"}
    return goodSelected + List(n-evilTarget-goodSelected.size){Role.LOYAL} + evilSelected + List(evilTarget-evilSelected.size){Role.MINION}
}
private fun roleKnowledge(role:Role,index:Int,names:List<String>,roles:List<Role>):String {
    val me=names[index]
    return when(role) {
        Role.MERLIN -> "افراد تیم شر (به‌جز موردرد):\n" + names.indices.filter{roles[it].team=="شر" && roles[it]!=Role.MORDRED}.joinToString("\n"){"${names[it]} — ${roles[it].title}"}.ifBlank{"هیچ‌کس"}
        Role.PERCIVAL -> "دو فردی که ممکن است مرلین باشند:\n" + names.indices.filter{roles[it]==Role.MERLIN || roles[it]==Role.MORGANA}.shuffled().joinToString("\n"){names[it]}.ifBlank{"هیچ‌کس"}
        Role.LOVER -> "معشوق شما: " + names[roles.indexOf(Role.BELOVED)]
        Role.BELOVED -> "عاشق شما: " + names[roles.indexOf(Role.LOVER)]
        Role.OBERON -> "شما اوبرون هستید؛ اعضای دیگر تیم شر برای شما نمایش داده نمی‌شوند."
        else -> if(role.team=="شر") {
            val allies=names.indices.filter{it!=index && roles[it].team=="شر" && roles[it]!=Role.OBERON}
            "هم‌تیمی‌های قابل‌شناسایی شما:\n" + allies.joinToString("\n"){"${names[it]} — ${roles[it].title}"}.ifBlank{"هیچ‌کس"}
        } else "اطلاعات اضافه‌ای برای نقش شما وجود ندارد."
    }
}

@Composable private fun CardPanel(content:@Composable ColumnScope.()->Unit){Card(Modifier.fillMaxWidth().border(1.dp,Gold.copy(alpha=.35f),RoundedCornerShape(20.dp)),colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp)){Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(14.dp),content=content)}}
@Composable private fun fieldColors()=OutlinedTextFieldDefaults.colors(focusedBorderColor=Gold,focusedLabelColor=Gold,unfocusedBorderColor=Muted,focusedTextColor=Color.White,unfocusedTextColor=Color.White)
@Composable private fun NumberField(label:String,value:String,onValue:(String)->Unit){OutlinedTextField(value=value,onValueChange={onValue(it.filter(Char::isDigit).take(2))},label={Text(label)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth(),colors=fieldColors())}
@Composable private fun GoldButton(label:String,onClick:()->Unit){Button(onClick=onClick,modifier=Modifier.fillMaxWidth().height(54.dp),colors=ButtonDefaults.buttonColors(containerColor=Gold,contentColor=Night),shape=RoundedCornerShape(14.dp)){Text(label,fontSize=16.sp,fontWeight=FontWeight.Bold)}}
@Composable private fun ScoreStrip(wins:Int,losses:Int,match:Int){Row(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(14.dp)).padding(12.dp),horizontalArrangement=Arrangement.SpaceEvenly){Column(horizontalAlignment=Alignment.CenterHorizontally){Text("پیروزی",color=Green);Text("$wins",color=Color.White,fontSize=22.sp)};Column(horizontalAlignment=Alignment.CenterHorizontally){Text("مأموریت",color=Gold);Text("$match / 5",color=Color.White,fontSize=22.sp)};Column(horizontalAlignment=Alignment.CenterHorizontally){Text("شکست",color=Red);Text("$losses",color=Color.White,fontSize=22.sp)}}}
@Composable private fun History(results:List<Boolean>){if(results.isNotEmpty())Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(14.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){Text("نتایج مأموریت‌ها",color=Gold,fontWeight=FontWeight.Bold);results.forEachIndexed{i,v->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("مأموریت ${i+1}",color=Color.White);Text(if(v)"موفق" else "شکست",color=if(v)Green else Red)}}}}
@Composable private fun ErrorText(text:String){Text(text,color=Color(0xFFFF8585),textAlign=TextAlign.Center,fontSize=13.sp)}
