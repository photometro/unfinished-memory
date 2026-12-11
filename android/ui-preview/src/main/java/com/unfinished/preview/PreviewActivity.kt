package com.unfinished.preview

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.core.view.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog

data class LaunchReview(val screen:String="home",val dark:Boolean?=null,val scale:Float?=null,val serial:Long=System.nanoTime())
class PreviewActivity:ComponentActivity(){
    private var request by mutableStateOf(LaunchReview())
    private fun read(i:Intent)=LaunchReview(i.getStringExtra("screen")?:"home",
        if(i.hasExtra("dark"))i.getBooleanExtra("dark",false)else null,
        if(i.hasExtra("ui_scale"))i.getFloatExtra("ui_scale",1f).coerceIn(1f,2f)else null)
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window,false)
        window.statusBarColor=android.graphics.Color.TRANSPARENT
        window.navigationBarColor=android.graphics.Color.TRANSPARENT
        window.isNavigationBarContrastEnforced=false
        request=read(intent)
        setContent { ReviewApp(request) }
    }
    override fun onNewIntent(intent:Intent){super.onNewIntent(intent);setIntent(intent);request=read(intent)}
}

data class ReviewPage(val id:String,val title:String,val group:String)
val reviewPages=listOf(
    "home|安静首页|开始","encounter|遇见首页|开始","welcome|首次使用|开始",
    "write|笔记|留下","journal|自由手帐|留下","components|手帐组件|留下","photos|加入照片|留下","photo-manage|整理照片|留下",
    "ai-consent|AI 排版授权|留下","ai-preview|候选预览|留下","convert|转回笔记|留下","drafts|草稿|留下",
    "seal|封存确认|封存","preview|原样预览|封存","clues|线索与逐图授权|封存","context|可选背景|封存","sealed|封存完成|封存",
    "recall|先回忆一下|遇见","original|揭晓原记录|遇见","response|此刻回应|遇见","revisit-done|相遇完成|遇见",
    "past|记忆列表|过去","memory|原始记录|过去","history|回忆与回应|过去",
    "settings|设置|设置","appearance|外观与阅读|设置","encounter-settings|遇见偏好|设置","notifications|通知|设置",
    "ai-settings|AI 提供方|设置","privacy|内容与隐私|设置","data|数据管理|设置","about|关于未完成|设置",
    "loading|加载中|状态与规范","save-error|保存失败|状态与规范","empty|空状态|状态与规范","offline|离线状态|状态与规范","system|图标与组件|状态与规范"
).map { val s=it.split('|');ReviewPage(s[0],s[1],s[2]) }

class ReviewSession {
    var title by mutableStateOf("")
    var body by mutableStateOf("")
    var photos by mutableIntStateOf(0)
    var journalItems by mutableIntStateOf(0)
    var journalSelected by mutableStateOf(false)
    var plan by mutableIntStateOf(0)
    var recall by mutableStateOf("")
    var response by mutableStateOf("")
    var cueShown by mutableStateOf(false)
    var stopped by mutableStateOf(false)
    var authPhoto by mutableStateOf(false)
    var aiAgree by mutableStateOf(false)
    var query by mutableStateOf("")
    var filter by mutableIntStateOf(0)
    var place by mutableStateOf("")
    var people by mutableStateOf("")
}

private fun parentOf(route:String)=when(route){
    "home","encounter","welcome","write","journal","past","settings","system","empty","offline"->"home"
    "components","photos","photo-manage","ai-consent","drafts","seal","preview","save-error","loading"->"write"
    "clues","context","sealed"->"seal"
    "ai-preview"->"ai-consent"
    "convert"->"journal"
    "recall"->"encounter"
    "original"->"recall"
    "response"->"original"
    "revisit-done"->"home"
    "memory"->"past"
    "history"->"memory"
    else->"settings"
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
fun ReviewApp(request:LaunchReview){
    val context=LocalContext.current
    val prefs=remember{context.getSharedPreferences("ui-review-8812",0)}
    var route by rememberSaveable{mutableStateOf("home")}
    var backStack by rememberSaveable{mutableStateOf(arrayListOf<String>())}
    var dark by rememberSaveable{mutableStateOf(prefs.getBoolean("dark",false))}
    var palette by rememberSaveable{mutableStateOf(prefs.getString("palette","sea")?:"sea")}
    var scale by rememberSaveable{mutableFloatStateOf(prefs.getFloat("scale",1f))}
    var reduced by rememberSaveable{mutableStateOf(prefs.getBoolean("reduced",false))}
    var catalog by rememberSaveable{mutableStateOf(false)}
    var message by remember{mutableStateOf<String?>(null)}
    val session=remember{ReviewSession()}
    val focus=LocalFocusManager.current
    val keyboard=LocalSoftwareKeyboardController.current
    val go:(String)->Unit={next->
        focus.clearFocus();keyboard?.hide()
        if(next!=route){
            backStack=when{
                next=="home"->arrayListOf()
                backStack.lastOrNull()==next->ArrayList(backStack.dropLast(1))
                else->ArrayList(backStack+route)
            }
            route=next
        }
    }
    val back:()->Unit={
        focus.clearFocus();keyboard?.hide()
        if(backStack.isNotEmpty()){route=backStack.last();backStack=ArrayList(backStack.dropLast(1))}
        else route=parentOf(route)
    }
    LaunchedEffect(request){
        route=request.screen.takeIf{it=="catalog"||reviewPages.any{p->p.id==it}}?:"home"
        backStack=arrayListOf()
        if(route=="catalog"){catalog=true;route="home"}
        request.dark?.let{dark=it};request.scale?.let{scale=it}
    }
    LaunchedEffect(dark,palette,scale,reduced){prefs.edit().putBoolean("dark",dark).putString("palette",palette).putFloat("scale",scale).putBoolean("reduced",reduced).apply()}
    BackHandler(catalog||route!="home"){if(catalog)catalog=false else back()}
    ReviewTheme(dark,palette,scale,reduced){
        val view=LocalView.current
        SideEffect {
            val window=(view.context as android.app.Activity).window
            WindowCompat.getInsetsController(window,view).apply{isAppearanceLightStatusBars=!dark;isAppearanceLightNavigationBars=!dark}
        }
        Surface(Modifier.fillMaxSize().semantics { testTagsAsResourceId=true },color=MaterialTheme.colorScheme.surface){
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding(),contentAlignment=Alignment.TopCenter){
                AnimatedContent(route,modifier=Modifier.widthIn(max=520.dp).fillMaxSize().semantics { contentDescription="页面:$route" },label="page transition",
                    transitionSpec={
                        if(reduced)EnterTransition.None togetherWith ExitTransition.None
                        else (fadeIn(spring(1f,1600f))+slideInHorizontally(spring(.9f,700f)){it/24}) togetherWith fadeOut(spring(1f,1600f))
                    }){screen->
                    if(screen=="home"||screen=="encounter") ReviewHome(screen=="encounter",go)
                    else ReviewScreen(screen,session,go,back,{message=it},{catalog=true},dark,{dark=it},palette,{palette=it},scale,{scale=it},reduced,{reduced=it})
                }
                if(message!=null)AlertDialog(onDismissRequest={message=null},title={Text("UI 验收版")},text={Text(message!!)},confirmButton={TextButton({message=null}){Text("知道了")}})
            }
        }
        if(catalog)Dialog(onDismissRequest={catalog=false}){
            Surface(shape=MaterialTheme.shapes.extraLarge,color=MaterialTheme.colorScheme.surface,modifier=Modifier.fillMaxWidth().fillMaxHeight(.9f)){
                Column(Modifier.padding(20.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){Text("页面验收",style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f));UiIconButton("关闭","close"){catalog=false}}
                    Text("37 个原生视图 · 演示内容",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(top=12.dp)){
                        reviewPages.groupBy{it.group}.forEach{(group,pages)->
                            UiSection(group){UiGroup{pages.forEach{page->UiRow(page.title,icon="notes"){catalog=false;go(page.id)}}}}
                        }
                    }
                }
            }
        }
    }
}
