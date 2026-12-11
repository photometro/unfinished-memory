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
import com.unfinished.app.data.CaptureDraft
import com.unfinished.app.data.LocalCaptureGateway
import com.unfinished.app.data.MemoryRepository
import com.unfinished.app.data.MemoryEntity
import com.unfinished.app.data.EncounterProjection
import com.unfinished.app.data.ReadRequest
import com.unfinished.app.data.CaptureCue
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.delay
import com.unfinished.app.data.VisibleReceipt
import com.unfinished.app.data.AppLockStore
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.unfinished.app.ai.AiProviderConfig
import com.unfinished.app.ai.AiProviderConfigStore
import com.unfinished.app.ai.CueSuggestionProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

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
        setContent {
            val lock=remember { AppLockStore(applicationContext) }
            var unlocked by remember { mutableStateOf(!lock.isEnabled()) }
            if(unlocked) ReviewApp(request) else {
                var pin by remember { mutableStateOf("") }
                var error by remember { mutableStateOf(false) }
                ReviewTheme(false,"sea",1f,false) {
                    Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.surface) {
                        Column(Modifier.fillMaxSize().padding(32.dp),verticalArrangement=Arrangement.Center) {
                            Text("解锁未完成",style=MaterialTheme.typography.headlineMedium)
                            OutlinedTextField(pin,{pin=it;error=false},label={Text("PIN")},visualTransformation=PasswordVisualTransformation(),singleLine=true,isError=error)
                            if(error)Text("PIN 不正确",color=MaterialTheme.colorScheme.error)
                            Button(onClick={if(lock.verify(pin))unlocked=true else error=true},modifier=Modifier.padding(top=16.dp)){Text("解锁")}
                        }
                    }
                }
            }
        }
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
    var draft by mutableStateOf(CaptureDraft())
    val saveLock = Mutex()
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
    var contextMatches by mutableStateOf<Set<String>>(emptySet())
    var searching by mutableStateOf(false)
    var filter by mutableIntStateOf(0)
    var place by mutableStateOf("")
    var people by mutableStateOf("")
    var fixedDateText by mutableStateOf("")
    var clue by mutableStateOf("")
    var memories by mutableStateOf<List<MemoryEntity>>(emptyList())
    var selected by mutableStateOf<MemoryEntity?>(null)
    var encounter by mutableStateOf<EncounterProjection?>(null)
    var readRequest by mutableStateOf<ReadRequest?>(null)
    var original by mutableStateOf<String?>(null)
    var readPhotos by mutableStateOf<List<com.unfinished.app.data.CapturePhoto>>(emptyList())
    var history by mutableStateOf<List<com.unfinished.app.data.RecallHistoryDetail>>(emptyList())
    var busy by mutableStateOf(false)
    var commandBusy by mutableStateOf(false)
    var draftLoaded by mutableStateOf(false)
    var randomEnabled by mutableStateOf(true)
    var aiBase by mutableStateOf("")
    var aiModel by mutableStateOf("")
    var aiKey by mutableStateOf("")
    var lockPin by mutableStateOf("")
    var lockEnabled by mutableStateOf(false)
    var cueText by mutableStateOf<String?>(null)
    var sealConfirmed by mutableStateOf(false)
    var importPhoto: () -> Unit = {}
    var dismissImportError: (Int) -> Unit = {}
    var removePhoto: (String) -> Unit = {}
    var movePhoto: (String,Int) -> Unit = { _,_ -> }
    var photoAuth: (String,Boolean) -> Unit = { _,_ -> }
    var openMemory: (MemoryEntity) -> Unit = {}
    var action: (String) -> Unit = {}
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
    val repository=remember { MemoryRepository(context) }
    val gateway=remember { LocalCaptureGateway(context,repository) }
    val aiStore=remember { AiProviderConfigStore(context) }
    val lockStore=remember { AppLockStore(context) }
    val scope=rememberCoroutineScope()
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if(uris.isNotEmpty()) scope.launch {
            session.saveLock.withLock {
                session.busy=true
                try {
                    var draft=gateway.saveDraft(session.draft.copy(title=session.title,text=session.body))
                    require(draft.photos.size+uris.size<=20){"这一段最多留下 20 张照片。"}
                    val pending=uris.mapIndexed{index,_->"照片 ${index+1} 尚未确认导入，请重新选择或移除这一项。 [${java.util.UUID.randomUUID()}]"}
                    draft=gateway.saveDraft(draft.copy(importErrors=draft.importErrors+pending))
                    for((index,uri) in uris.withIndex()) {
                        try {
                            gateway.importPhoto(draft.id,uri)
                            draft=gateway.loadDraft(draft.id) ?: error("照片已导入，但草稿暂时无法读取。")
                            draft=gateway.saveDraft(draft.copy(importErrors=draft.importErrors.filterNot{it==pending[index]}))
                        } catch(e:kotlinx.coroutines.CancellationException) { throw e
                        } catch(e:Exception) {
                            draft=gateway.loadDraft(draft.id) ?: draft
                            val problem="照片 ${index+1} 未能导入：${e.message?:"请重试"}"
                            draft=gateway.saveDraft(draft.copy(importErrors=draft.importErrors.filterNot{it==pending[index]}+problem))
                            message="部分照片导入失败，请重新选择或移除失败提示。"
                        }
                    }
                    session.draft=draft
                } catch(e:kotlinx.coroutines.CancellationException){throw e}
                catch(e:Exception){message=e.message?:"照片导入失败，请重试。"}
                finally {session.busy=false}
            }
        }
    }
    DisposableEffect(repository){onDispose { repository.closeObservations() }}
    val focus=LocalFocusManager.current
    val keyboard=LocalSoftwareKeyboardController.current
    val go:(String)->Unit={next->
        focus.clearFocus();keyboard?.hide()
        if(next=="write"&&!session.draftLoaded)session.busy=true
        if(next!=route){
            backStack=when{
                next=="home"->arrayListOf()
                backStack.lastOrNull()==next->ArrayList(backStack.dropLast(1))
                else->ArrayList(backStack+route)
            }
            route=next
        }
    }
    val saveDraft:(Boolean)->Unit={seal->
        scope.launch {
            session.saveLock.withLock {
                if(session.busy) return@withLock
                session.busy=true
                try {
                    val policy=when(session.plan){1->"FIXED_DATE";2->"QUIET";else->"SERENDIPITY"}
                    val date=if(session.plan==1) runCatching { java.time.LocalDate.parse(session.fixedDateText).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() }.getOrNull() else null
                    if(seal && session.plan==1) require(date!=null && date>System.currentTimeMillis()){ "请按 YYYY-MM-DD 输入未来日期。" }
                    val cues=session.draft.cues.filterNot{it.id=="${session.draft.id}:self"} +
                        if(session.clue.isBlank()) emptyList() else listOf(CaptureCue(id="${session.draft.id}:self",value=session.clue.trim().take(80)))
                    val current=session.draft.copy(title=session.title,text=session.body,policy=policy,fixedDate=date,fixedDateText=session.fixedDateText,place=session.place,people=session.people,cues=cues)
                    if(seal){
                        gateway.seal(current)
                        session.sealConfirmed=true;session.draft=CaptureDraft();session.title="";session.body="";session.clue="";session.place="";session.people="";session.plan=0;session.fixedDateText="";go("sealed")
                    } else {
                        session.draft=gateway.saveDraft(current)
                        message="草稿已保存。";go("home")
                    }
                }catch(e:kotlinx.coroutines.CancellationException){throw e}
                catch(e:Exception){message=e.message?:"保存失败，请重试。"}
                finally {session.busy=false}
            }
        }
    }
    val restoreDraft:()->Unit={scope.launch {
        try { val draft=gateway.latestDraft(); if(draft==null)message="还没有已保存的草稿。" else {
            session.draft=draft;session.title=draft.title;session.body=draft.text;session.photos=0
            session.plan=when(draft.policy){"FIXED_DATE"->1;"QUIET"->2;else->0};session.fixedDateText=draft.fixedDateText.ifBlank{draft.fixedDate?.let{java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()}.orEmpty()};session.people=draft.people;session.place=draft.place;session.clue=draft.cues.firstOrNull{it.id=="${draft.id}:self"}?.value.orEmpty();go("write")
        }}catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(e:Exception){message=e.message?:"读取草稿失败，请重试。"}
    }}
    session.importPhoto={picker.launch("image/*")}
    fun updatePhotos(transform:(List<com.unfinished.app.data.CapturePhoto>)->List<com.unfinished.app.data.CapturePhoto>) {
        scope.launch { session.saveLock.withLock {
            try { session.draft=gateway.saveDraft(session.draft.copy(title=session.title,text=session.body,photos=transform(session.draft.photos))) }
            catch(e:kotlinx.coroutines.CancellationException){throw e}
            catch(e:Exception){message=e.message?:"照片修改未保存，请重试。"}
        }}
    }
    session.removePhoto={id->updatePhotos{it.filterNot{p->p.id==id}}}
    session.dismissImportError={index->scope.launch { session.saveLock.withLock {
        try {session.draft=gateway.saveDraft(session.draft.copy(title=session.title,text=session.body,importErrors=session.draft.importErrors.filterIndexed{i,_->i!=index}))}
        catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(e:Exception){message=e.message?:"未能更新照片状态。"}
    }}}
    session.photoAuth={id,allowed->updatePhotos{it.map{p->if(p.id==id)p.copy(cueAllowed=allowed)else p}}}
    session.movePhoto={id,direction->updatePhotos{photos->
        val list=photos.toMutableList();val index=list.indexOfFirst{it.id==id};val next=index+direction
        if(index>=0 && next in list.indices){val item=list.removeAt(index);list.add(next,item)};list
    }}
    session.openMemory={memory->scope.launch {
        try {session.selected=memory;session.readRequest=repository.archiveRequest(memory.id);session.original=repository.readOriginal(memory.id);session.readPhotos=gateway.loadDraft(memory.id)?.photos.orEmpty();go("memory")}
        catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(e:Exception){message=e.message?:"记录暂时无法打开。"}
    }}
    LaunchedEffect(repository) {
        try {repository.state.collect { projection->
            session.memories=projection.memories;session.encounter=projection.encounter;session.randomEnabled=projection.randomEnabled
        }} catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(e:Exception){message=e.message?:"资料库暂时不可用。"}
    }
    LaunchedEffect(session.query,session.memories) {
        val query=session.query.trim()
        if(query.isBlank()){session.contextMatches=emptySet();session.searching=false;return@LaunchedEffect}
        session.contextMatches=emptySet()
        session.searching=true
        try {
            delay(250)
            val matches=mutableSetOf<String>()
            session.memories.filter{it.state in listOf("SEALED","ARCHIVED")}.forEach{memory->
                if(repository.matchesCaptureContext(memory.id,query)) matches.add(memory.id)
            }
            session.contextMatches=matches
        }catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(_:Exception){message="部分背景信息暂时无法搜索。"}
        finally{session.searching=false}
    }
    LaunchedEffect(Unit) {
        try {val config=aiStore.read();session.aiBase=config.baseUrl;session.aiModel=config.model;session.aiKey=config.apiKey;session.lockEnabled=lockStore.isEnabled()}
        catch(e:Exception){message="设置暂时无法读取。"}
    }
    session.action={action->scope.launch {
        if(session.commandBusy)return@launch
        session.commandBusy=true
        try {
            val encounter=session.encounter
            when(action){
                "random"->repository.setRandomEnabled(!session.randomEnabled)
                "recall"->{requireNotNull(encounter);repository.beginRecall(encounter.session.id);session.recall=repository.recallInput(encounter.session.id);session.stopped=encounter.session.cueEngineStopped
                    if(encounter.session.state in listOf("REVEAL_REQUESTED","REVEALED")) {session.selected=encounter.memory;session.readRequest=repository.requestReveal(encounter.session.id);session.original=repository.readOriginal(encounter.memory.id);session.readPhotos=gateway.loadDraft(encounter.memory.id)?.photos.orEmpty();go("original")} else go("recall")}
                "cue"->{requireNotNull(encounter);if(!encounter.session.snapshotLocked&&!encounter.session.cueEngineStopped)repository.saveRecallInput(encounter.session.id,session.recall,"PARTIAL");val cue=repository.nextCue(encounter.session.id);session.cueText=cue?.value;if(cue==null)message="这段记忆没有更多线索。"}
                "stop"->{requireNotNull(encounter);if(!encounter.session.snapshotLocked&&!encounter.session.cueEngineStopped)repository.saveRecallInput(encounter.session.id,session.recall,"PARTIAL");repository.stopRecall(encounter.session.id);session.stopped=true}
                "reveal"->{requireNotNull(encounter);if(session.recall.isNotBlank()&&!encounter.session.snapshotLocked&&!encounter.session.cueEngineStopped)repository.answer(encounter.session.id,session.recall,"PARTIAL");session.selected=encounter.memory;session.readRequest=repository.requestReveal(encounter.session.id);session.original=repository.readOriginal(encounter.memory.id);session.readPhotos=gateway.loadDraft(encounter.memory.id)?.photos.orEmpty();go("original")}
                "defer"->{requireNotNull(encounter);repository.defer(encounter.event.id);go("home")}
                "finish"->{requireNotNull(encounter);repository.complete(encounter.session.id,session.response.takeIf{it.isNotBlank()});session.response="";session.recall="";session.stopped=false;session.cueText=null;go("revisit-done")}
                "history"->{val id=requireNotNull(session.selected).id;session.history=repository.recallHistoryDetails(id);go("history")}
                "ai-save"->{aiStore.save(AiProviderConfig(session.aiBase,session.aiModel,session.aiKey));message="AI 配置已保存在本机。"}
                "ai-test"->{aiStore.save(AiProviderConfig(session.aiBase,session.aiModel,session.aiKey));message=if(CueSuggestionProvider(aiStore).testConnection())"连接成功。" else "连接失败，请检查配置。"}
                "lock"->{if(session.lockEnabled){require(lockStore.verify(session.lockPin)){"PIN 不正确。"};lockStore.disable();session.lockEnabled=false;message="本地锁已关闭。"}else{require(session.lockPin.length>=4 && session.lockPin.all{it.isDigit()}){"请输入至少 4 位数字 PIN。"};lockStore.setPin(session.lockPin);session.lockEnabled=true;message="本地锁已启用。"};session.lockPin=""}
            }
        }catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(e:Exception){message=e.message?:"操作未完成，请重试。"}
        finally {session.commandBusy=false}
    }}
    val back:()->Unit={
        focus.clearFocus();keyboard?.hide()
        if(route=="write" && (session.title.isNotBlank() || session.body.isNotBlank() || session.draft.photos.isNotEmpty())) saveDraft(false)
        else if(backStack.isNotEmpty()){route=backStack.last();backStack=ArrayList(backStack.dropLast(1))}
        else route=parentOf(route)
    }
    val lifecycleOwner=LocalLifecycleOwner.current
    val currentRoute by rememberUpdatedState(route)
    DisposableEffect(lifecycleOwner,repository) {
        val observer=LifecycleEventObserver { _,event->
            if(event==Lifecycle.Event.ON_RESUME)scope.launch { try {repository.schedule()}catch(e:kotlinx.coroutines.CancellationException){throw e}catch(_:Exception){message="相遇状态暂时无法刷新。"} }
            if(event==Lifecycle.Event.ON_STOP && currentRoute in setOf("write","seal","context","clues","photos","photo-manage","drafts") && session.draftLoaded && (session.body.isNotBlank()||session.title.isNotBlank()||session.draft.photos.isNotEmpty())) {
                val id=session.draft.id
                scope.launch { session.saveLock.withLock {
                    if(session.draft.id==id&&!session.draft.sealed) try {
                        val policy=when(session.plan){1->"FIXED_DATE";2->"QUIET";else->"SERENDIPITY"}
                        val date=if(session.plan==1)runCatching{java.time.LocalDate.parse(session.fixedDateText).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()}.getOrNull()else null
                        val cues=session.draft.cues.filterNot{it.id=="$id:self"}+if(session.clue.isBlank())emptyList() else listOf(CaptureCue(id="$id:self",value=session.clue.trim().take(80)))
                        session.draft=gateway.saveDraft(session.draft.copy(title=session.title,text=session.body,place=session.place,people=session.people,policy=policy,fixedDate=date,fixedDateText=session.fixedDateText,cues=cues))
                    }catch(e:kotlinx.coroutines.CancellationException){throw e}catch(_:Exception){message="草稿自动保存失败，请返回检查。"}
                }}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(route) {
        if(route=="write"&&!session.draftLoaded) {
            session.busy=true
            try {
                val draft=gateway.latestDraft()
                if(draft!=null){session.draft=draft;session.title=draft.title;session.body=draft.text;session.place=draft.place;session.people=draft.people;session.fixedDateText=draft.fixedDateText.ifBlank{draft.fixedDate?.let{java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()}.orEmpty()};session.plan=when(draft.policy){"FIXED_DATE"->1;"QUIET"->2;else->0};session.clue=draft.cues.firstOrNull{it.id=="${draft.id}:self"}?.value.orEmpty()}
                session.draftLoaded=true
            }catch(e:kotlinx.coroutines.CancellationException){throw e}
            catch(e:Exception){message=e.message?:"草稿读取失败，请返回后重试。"}
            finally {session.busy=false}
        }
    }
    LaunchedEffect(route,session.title,session.body,session.place,session.people,session.clue,session.fixedDateText,session.plan,session.draft.cues,session.draft.occurredDate,session.draft.provenance,session.draft.preference) {
        if(route !in setOf("write","seal","context","clues") || session.draft.sealed) return@LaunchedEffect
        if(session.title.isBlank() && session.body.isBlank() && session.draft.photos.isEmpty()) return@LaunchedEffect
        val id=session.draft.id
        delay(800)
        session.saveLock.withLock {
            if(session.draft.id!=id || session.draft.sealed) return@withLock
            try {
                val policy=when(session.plan){1->"FIXED_DATE";2->"QUIET";else->"SERENDIPITY"}
                val date=if(session.plan==1)runCatching{java.time.LocalDate.parse(session.fixedDateText).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()}.getOrNull()else null
                val cues=session.draft.cues.filterNot{it.id=="$id:self"} + if(session.clue.isBlank())emptyList() else listOf(CaptureCue(id="$id:self",value=session.clue.trim().take(80)))
                session.draft=gateway.saveDraft(session.draft.copy(title=session.title,text=session.body,place=session.place,people=session.people,policy=policy,fixedDate=date,fixedDateText=session.fixedDateText,cues=cues))
            }catch(e:kotlinx.coroutines.CancellationException){throw e}
            catch(e:Exception){message=e.message?:"自动保存失败，内容仍在编辑页，请重试。"}
        }
    }
    LaunchedEffect(route,session.recall,session.encounter?.session?.id) {
        val current=session.encounter?.session
        if(route!="recall" || current==null || current.cueEngineStopped || current.snapshotLocked)return@LaunchedEffect
        delay(600)
        try {repository.saveRecallInput(current.id,session.recall,"PARTIAL")}
        catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(_:Exception){if(session.encounter?.session?.snapshotLocked!=true)message="回忆内容尚未保存，请重试。"}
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
                    if(screen=="home"||screen=="encounter") {
                        val encounter=session.encounter
                        val home:@Composable ()->Unit={ReviewHome(encounter!=null,encounter?.memory?.let{com.unfinished.app.data.V1Rules.displayLabel(it)}.orEmpty()){next->if(next=="recall")session.action("recall") else go(next)}}
                        if(encounter!=null)VisibleReceipt("shore:${encounter.event.id}",onVisible={repository.shoreVisible(encounter.event.id)},content=home) else home()
                    }
                    else ReviewScreen(screen,session,go,back,{message=it},{catalog=true},dark,{dark=it},palette,{palette=it},scale,{scale=it},reduced,{reduced=it},saveDraft,restoreDraft,gateway,repository)
                }
                if(message!=null)AlertDialog(onDismissRequest={message=null},title={Text("提示")},text={Text(message!!)},confirmButton={TextButton({message=null}){Text("知道了")}})
            }
        }
        if(catalog)Dialog(onDismissRequest={catalog=false}){
            Surface(shape=MaterialTheme.shapes.extraLarge,color=MaterialTheme.colorScheme.surface,modifier=Modifier.fillMaxWidth().fillMaxHeight(.9f)){
                Column(Modifier.padding(20.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){Text("页面验收",style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f));UiIconButton("关闭","close"){catalog=false}}
                    Text("37 个原生视图 · 演示内容",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(top=12.dp)){
                        reviewPages.groupBy{it.group}.forEach{(group,pages)->
                            UiSection(group){UiGroup{pages.forEach{page->UiRow(page.title,icon="notes"){if(page.id=="sealed")session.sealConfirmed=false;catalog=false;go(page.id)}}}}
                        }
                    }
                }
            }
        }
    }
}
