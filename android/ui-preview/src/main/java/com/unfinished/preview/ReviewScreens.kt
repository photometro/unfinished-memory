package com.unfinished.preview

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

private const val demoTitle="沿着海边，走了很久"
private const val demoFirst="下午没有安排，沿着海边一直走。"
private const val demoBody="风把衣角吹得鼓起来，远处有一艘很小的船。走累了，就在台阶上坐了一会儿。\n\n也没有发生什么特别的事。只是这一刻，想留久一点。"

@Composable
fun ReviewScreen(r:String,s:ReviewSession,go:(String)->Unit,back:()->Unit,notify:(String)->Unit,catalog:()->Unit,
    dark:Boolean,setDark:(Boolean)->Unit,palette:String,setPalette:(String)->Unit,scale:Float,setScale:(Float)->Unit,
    reduced:Boolean,setReduced:(Boolean)->Unit){
    val title=when(r){
        "write","journal"->"留下一段";"seal"->"封存这一段";"preview"->"原样预览";"clues"->"线索与照片";"context"->"可选背景"
        "sealed"->"已经收好";"original"->"那一天";"response"->"此刻回应";"past","empty"->"过去";"memory"->"原始记录"
        "loading"->"正在收好";"save-error"->"尚未封存";"offline"->"离线也能留下";else->reviewPages.firstOrNull{it.id==r}?.title?:r
    }
    BoxWithConstraints(Modifier.fillMaxSize()){
    val fixedLayoutMinimum = if (LocalDensity.current.fontScale > 1.5f) 440.dp else 260.dp
    val short = maxHeight.value < fixedLayoutMinimum.value
    Column(Modifier.fillMaxSize().then(if(short)Modifier.verticalScroll(rememberScrollState())else Modifier)){
        Row(Modifier.fillMaxWidth().heightIn(min=64.dp).padding(horizontal=12.dp),verticalAlignment=Alignment.CenterVertically){
            UiIconButton("返回","back",action=back)
            Text(title,style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f).padding(horizontal=4.dp))
            when(r){
                "write","journal"-> TextButton({notify("UI 预览：本轮输入只在当前演示会话中保留，尚未接入真实草稿保存。");go("home")}){Text("存草稿")}
                "recall"->UiIconButton("这次相遇的其他操作","more"){notify("UI 预览：可以停止回忆或暂缓七天。");s.stopped=true}
                "past"->UiIconButton("查看草稿","description"){go("drafts")}
                "memory"->UiIconButton("记录信息","info"){notify("这是用于 UI 验收的虚构记录。")}
                "settings"->UiIconButton("页面验收目录","layers",action=catalog)
            }
        }
        if(r=="write"){
            NoteEditor(s,go,notify,if(short)Modifier.height(400.dp)else Modifier.weight(1f))
        }else if(r=="journal"){
            JournalEditor(s,go,if(short)Modifier.height(400.dp)else Modifier.weight(1f))
        }else{
            key(r){Column((if(short)Modifier.height(400.dp)else Modifier.weight(1f)).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=24.dp).padding(bottom=24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                when(r){
                    "welcome"->{
                        Spacer(Modifier.height(24.dp));Image(painterResource(R.drawable.brand_mark),"未完成图标",Modifier.size(84.dp))
                        UiIntro("把当下留下来，\n让记忆慢慢回来。","一句话、一张照片，或一页手帐，都可以留给未来的自己。")
                        UiSection("从这里开始"){InfoLine("notes","轻松留下，不必写得完整。");InfoLine("history","未来，再遇见过去的自己。");InfoLine("lock","查看与离开，都由你决定。")}
                        UiNotice("当前为原生 UI 验收版，使用虚构样例；尚未接入真实保存、AI、通知和同步。")
                    }
                    "components"->{
                        UiIntro("放下一点，\n属于你的东西。","选择组件，回到画布继续布置。")
                        UiSegments(listOf("全部","文字","装饰"),0){ }
                        for(pair in listOf("文字" to "text","便签" to "sticky","胶带" to "layers","印记" to "calendar").chunked(2)){
                            Row(horizontalArrangement=Arrangement.spacedBy(16.dp)){
                                pair.forEach{(name,icon)->Surface(onClick={s.journalItems++;s.journalSelected=true;go("journal")},modifier=Modifier.weight(1f),shape=RoundedCornerShape(20.dp),color=MaterialTheme.colorScheme.surfaceContainerLow){
                                    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                                        Box(Modifier.fillMaxWidth().height(92.dp).background(ReviewTokens.lilac,RoundedCornerShape(4.dp)),contentAlignment=Alignment.Center){if(name=="便签")Text("记住这一刻",color=ReviewTokens.paperInk)else UiIcon(icon,color=ReviewTokens.paperInk)}
                                        Text(name,style=MaterialTheme.typography.titleMedium)
                                        Text("加入画布后可以调整",style=MaterialTheme.typography.bodySmall)
                                    }
                                }}
                            }
                        }
                    }
                    "photos"->{
                        UiIntro("把这一刻，\n也留在画面里。","本轮先用示例照片检查选择页和图文布局。")
                        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                            listOf(R.drawable.shore,R.drawable.sea).forEach{res->Surface(onClick={s.photos++;go("write")},modifier=Modifier.weight(1f),shape=RoundedCornerShape(20.dp)){
                                Image(painterResource(res),"选择示例照片",Modifier.height(190.dp),contentScale=ContentScale.Crop)
                            }}
                        }
                        UiButton("选择手机中的照片",Modifier.fillMaxWidth(),"photo","outlined"){notify("系统相册导入将在功能轮次接入。本轮可使用上方示例照片检查 UI。")}
                        UiNotice("照片默认不授权为回忆线索。","lock")
                    }
                    "photo-manage"->{
                        Text("可调整顺序、逐张设置线索授权。",style=MaterialTheme.typography.bodyMedium)
                        repeat(2){i->Surface(shape=RoundedCornerShape(20.dp),color=MaterialTheme.colorScheme.surfaceContainerLow){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
                                Image(painterResource(if(i==0)R.drawable.shore else R.drawable.sea),"照片 ${i+1}",Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),contentScale=ContentScale.Crop)
                                Text("照片 ${i+1}",style=MaterialTheme.typography.titleMedium,modifier=Modifier.weight(1f))
                                UiIconButton("移除照片 ${i+1}","delete"){notify("已预览移除操作；本轮不修改真实照片。")}
                            }
                            UiToggle("允许作为回忆线索",checked=s.authPhoto){s.authPhoto=it}
                        }}}
                    }
                    "ai-consent"->{
                        UiIntro("换一种方式，\n留下同一刻。","AI 只整理当前稿的表达，不替你编写经历。原稿会一直保留，候选由你决定采用。")
                        UiNotice("发送范围：当前文字与本次选定的照片。不会读取整个记忆库。","lock")
                        UiField("想要的感觉（可不填）",s.place,{s.place=it},"例如：安静一点，留出更多空白",3)
                        UiToggle("我同意使用当前内容生成候选","本轮为本地版式演示，不发送网络请求",s.aiAgree){s.aiAgree=it}
                    }
                    "ai-preview"->{
                        Text("先看看，再决定。原稿仍然保留。",style=MaterialTheme.typography.bodyMedium)
                        JournalPaper(true)
                    }
                    "convert"->{
                        UiIntro("留下内容，\n调整阅读顺序。","转回笔记后，文字与照片都会保留。先确认这次的阅读顺序。")
                        UiGroup{UiRow("1   $demoFirst",trailing="more"){};UiRow("2   海边的照片",icon="photo",trailing="more"){};UiRow("3   只是这一刻，想留久一点。",trailing="more"){}}
                    }
                    "drafts"->{
                        UiIntro("还没写完，\n也没关系。")
                        UiGroup{UiRow("还没写完的傍晚","2026年12月10日 · 笔记","description"){s.title="还没写完的傍晚";s.body="下班绕了一点远路，想再走一会儿。";go("write")}}
                        UiNotice("这里使用演示草稿，旧版 App 的真实资料未被读取。")
                    }
                    "seal"->{
                        UiIntro("把这一刻，\n留给未来。")
                        Surface(color=MaterialTheme.colorScheme.primaryContainer,shape=RoundedCornerShape(28.dp)){
                            Column(Modifier.fillMaxWidth().padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                                Row(horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically){UiIcon("notes");Text(s.title.ifBlank{demoTitle},style=MaterialTheme.typography.titleMedium)}
                                Text("笔记 · ${s.photos.coerceAtLeast(1)} 张照片",style=MaterialTheme.typography.bodySmall)
                                Text(s.body.ifBlank{demoFirst}.take(90),style=MaterialTheme.typography.bodyMedium)
                                UiButton("原样预览",icon="eye",kind="text"){go("preview")}
                            }
                        }
                        UiSection("以后，怎样再见"){
                            UiChoice("偶然遇见","未来符合规则的某个时机，不承诺最晚日期。",s.plan==0){s.plan=0}
                            UiChoice("留给某一天","选择一个未来日期，到时再决定是否打开。",s.plan==1){s.plan=1}
                            if(s.plan==1)UiField("未来日期",s.people.ifBlank{"2027-01-01"},{s.people=it})
                            UiChoice("静静保存","留在过去，想看时自己打开。",s.plan==2){s.plan=2}
                        }
                        UiGroup{UiRow("线索与照片授权","可跳过，照片逐张决定","lock"){go("clues")};UiRow("补充一点背景","地点、人物，都可以不填","notes"){go("context")}}
                    }
                    "preview","memory","original"->{
                        Row(Modifier.padding(top=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){UiIcon("lock",Modifier.size(18.dp));Text(if(r=="preview")"封存前预览"else"原始记录 · 保持封存时的样子",style=MaterialTheme.typography.bodySmall)}
                        RecordPaper(s)
                        if(r=="original"&&s.recall.isNotBlank())UiSection("查看原记录之前，我记得……"){Text(s.recall)}
                    }
                    "clues"->{
                        UiIntro("留一点方向，\n不提前说出答案。","线索可跳过。候选只有你主动采用后才会保留。")
                        UiSegments(listOf("海风","台阶","不采用"),2){}
                        UiField("自己写一条线索（可不填）",s.place,{s.place=it},"给未来的自己一点方向")
                        UiSection("照片授权"){
                            Image(painterResource(R.drawable.shore),"海边照片",Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(20.dp)),contentScale=ContentScale.Crop)
                            UiToggle("允许这张照片用作线索","默认关闭，由你逐张决定",s.authPhoto){s.authPhoto=it}
                        }
                    }
                    "context"->{
                        UiIntro("愿意的话，\n再留一点背景。","只填写你想留下的部分。以后可通过这些信息查找，不搜索正文。")
                        UiField("地点（可不填）",s.place,{s.place=it},"当时在哪里")
                        UiField("人物（可不填）",s.people,{s.people=it},"和谁在一起")
                    }
                    "sealed"->{
                        Outcome("bookmark","这一刻，\n已经收好。","以后，等它在合适的时候回来。")
                        UiNotice("UI 效果演示：本轮没有执行真实封存。")
                    }
                    "recall"->{
                        Row(Modifier.fillMaxWidth().padding(top=16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically){
                            UiIcon("history",Modifier.size(28.dp),MaterialTheme.colorScheme.primary)
                            Column{Text("50 天前",style=MaterialTheme.typography.titleMedium);Text("2026 年 10 月 21 日",style=MaterialTheme.typography.bodySmall)}
                        }
                        UiIntro("关于那一天，\n你还记得什么？","一点点也好。想不起来，也可以直接打开。")
                        UiField("我记得……",s.recall,{s.recall=it},"",5)
                        Text("这不是测试，不需要答对。",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        if(s.cueShown)UiNotice("海风 · 台阶","history")
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            UiButton(if(s.stopped)"已停止提示"else"给一点线索",Modifier.weight(1f),kind="tonal",enabled=!s.stopped){s.cueShown=true}
                            UiButton("停止回忆",Modifier.weight(1f),kind="text",enabled=!s.stopped){s.stopped=true}
                        }
                    }
                    "response"->{
                        UiIntro("现在的你，\n有什么想说的？","回忆与此刻的回应会分开保存，不会改写当时。")
                        UiField("写给此刻，也写给那时",s.response,{s.response=it},"也可以什么都不写。",7)
                    }
                    "revisit-done"->Outcome("history","和那时的你，\n又靠近了一点。","当时的记录、这次的回忆，\n还有此刻的回应，各自留下。")
                    "past"->{
                        OutlinedTextField(s.query,{s.query=it},Modifier.fillMaxWidth().padding(top=12.dp),placeholder={Text("搜标题、日期、地点或人物",style=MaterialTheme.typography.bodyMedium)},leadingIcon={UiIcon("search")},shape=CircleShape,singleLine=true)
                        UiSegments(listOf("全部","笔记","手帐"),s.filter){s.filter=it}
                        val entries=listOf(Triple("21","10 月",demoTitle),Triple("08","10 月","回家路上的一场雨"),Triple("12","09 月","没有标题的一段"))
                            .filterIndexed{i,e->(s.filter==0||(s.filter==2)==(i==1))&&(s.query.isBlank()||e.third.contains(s.query)||"海边 2026-10-21".contains(s.query))}
                        Text("${entries.size} 段记录",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        if(entries.isEmpty())EmptyPanel("没有找到这段记忆","试试标题、日期或主动填写的地点。","清除搜索",{s.query=""})
                        entries.forEach{(day,month,t)->MemoryRow(day,month,t){go("memory")}}
                    }
                    "history"->{
                        Text("原始记录、回忆与回应分别保存。",style=MaterialTheme.typography.bodyMedium)
                        UiSection("2026 年 12 月 10 日 · 这次相遇"){
                            Text("看原记录之前，我记得",style=MaterialTheme.typography.titleMedium)
                            Text(s.recall.ifBlank{"那天好像有很大的风。"},style=MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(16.dp));Text("此刻的回应",style=MaterialTheme.typography.titleMedium)
                            Text(s.response.ifBlank{"原来，平常的一天也值得再遇见。"},style=MaterialTheme.typography.bodyLarge)
                        }
                    }
                    "settings"->{
                        UiIntro("用你喜欢的方式。")
                        UiSection("阅读与外观"){UiGroup{UiRow("外观与阅读",if(dark)"深色模式"else"浅色模式","palette"){go("appearance")};UiToggle("减少动态效果","关闭位移与回弹，保留状态反馈",reduced,setReduced)}}
                        UiSection("相遇的方式"){UiGroup{UiRow("遇见偏好","偶然遇见、暂缓与时间","history"){go("encounter-settings")};UiRow("通知","只提示有一次相遇，不展示原文","bell"){go("notifications")}}}
                        UiSection("内容与连接"){UiGroup{UiRow("AI 提供方","可选，不影响本地记录","spark"){go("ai-settings")};UiRow("内容与隐私","线索、照片与发送范围","security"){go("privacy")};UiRow("数据管理","本轮演示内容说明","folder"){go("data")}}}
                        UiGroup{UiRow("关于未完成","留一段今天，遇见一段过去","info"){go("about")}}
                        UiGroup{UiRow("页面验收目录","37 个原生视图 · 仅本测试版","layers",action=catalog)}
                    }
                    "appearance"->{
                        UiSection("主色"){
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                                listOf(Triple("iris","纸间紫",Color(0xFF665079)),Triple("sea","晴海蓝",ReviewTokens.brandBlue),Triple("sage","浅岸绿",Color(0xFF526E60))).forEach{(id,label,color)->
                                    Surface(onClick={setPalette(id)},modifier=Modifier.weight(1f).semantics{selected=palette==id},shape=RoundedCornerShape(20.dp),color=if(palette==id)MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow){
                                        Column(Modifier.padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)){
                                            Box(Modifier.size(44.dp).background(color,CircleShape),contentAlignment=Alignment.Center){if(palette==id)UiIcon("check",color=Color.White)}
                                            Text(label,style=MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                        UiSection("明暗"){UiSegments(listOf("浅色","深色"),if(dark)1 else 0){setDark(it==1)}}
                        UiSection("阅读字号"){UiSegments(listOf("标准","较大","200%"),if(scale>=2f)2 else if(scale>1f)1 else 0){setScale(listOf(1f,1.25f,2f)[it])}}
                        Surface(color=MaterialTheme.colorScheme.surfaceContainerLow,shape=RoundedCornerShape(28.dp),modifier=Modifier.padding(top=16.dp)){
                            Column(Modifier.padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
                                Text("效果预览",style=MaterialTheme.typography.labelMedium)
                                Text("让这一刻，\n留下来。",style=MaterialTheme.typography.headlineLarge)
                                Text("功能界面跟随配色，已封存的纸页保留原样。",style=MaterialTheme.typography.bodyLarge)
                                UiButton("主要操作"){notify("正在预览当前配色。")}
                                UiButton("次要操作",kind="tonal"){notify("正在预览当前配色。")}
                            }
                        }
                    }
                    "encounter-settings"->{
                        UiIntro("让相遇，自然而然。")
                        DemoToggle("允许偶然遇见","不保证每次打开都有，也不承诺最晚日期",true)
                        UiSection("暂缓"){Text("暂缓七天",style=MaterialTheme.typography.titleMedium);Text("这次不方便时，先把相遇放一放。",style=MaterialTheme.typography.bodyLarge)}
                        UiSection("固定日期与静存"){Text("每段记忆在封存前单独选择。固定日期到期后只出现邀请，不自动揭开原文；静静保存的内容仍可在过去查阅。",style=MaterialTheme.typography.bodyLarge)}
                        UiNotice("本轮开关仅用于 UI 预览，不改变真实业务设置。","lock")
                    }
                    "notifications"->{
                        UiIntro("有相遇时，\n轻轻提醒一下。")
                        DemoToggle("允许相遇提醒","通知不显示记忆正文或照片")
                        Surface(color=MaterialTheme.colorScheme.surfaceContainerHigh,shape=RoundedCornerShape(24.dp),modifier=Modifier.padding(vertical=20.dp)){
                            Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){InfoLine("bell","未完成");Text("有一段过去，想和你见面。",style=MaterialTheme.typography.bodyLarge);Text("现在",style=MaterialTheme.typography.bodySmall)}
                        }
                        UiNotice("UI 验收版不会请求通知权限或发出真实通知。")
                    }
                    "ai-settings"->{
                        Text("只在你主动发起排版时使用。不配置，也能记录、做手帐、封存和查阅。",style=MaterialTheme.typography.bodyLarge)
                        var endpoint by remember{mutableStateOf("")};var model by remember{mutableStateOf("")};var apiKey by remember{mutableStateOf("")}
                        UiField("服务地址",endpoint,{endpoint=it},"https://example.com/v1")
                        UiField("模型名称",model,{model=it},"填写提供方的模型名称")
                        OutlinedTextField(apiKey,{apiKey=it},Modifier.fillMaxWidth(),label={Text("API Key")},placeholder={Text("请勿输入真实密钥")},visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation(),singleLine=true)
                        UiNotice("配置界面仅演示，不保存密钥、不发起网络请求。","lock")
                    }
                    "privacy"->{
                        UiIntro("每一步，\n都由你决定。")
                        PrivacyItem("lock","先留在本机","核心记录与查阅不要求登录，也不依赖 AI 在线。")
                        PrivacyItem("history","提示与原文分开","候选线索只有主动采用才会保存；照片逐张授权，默认不用于回忆线索。")
                        PrivacyItem("spark","只发送当前内容","排版前说明发送范围，不授权读取整个记忆库。")
                        UiNotice("当前为原生 UI 演示，尚未接入资料库或外部服务。")
                    }
                    "data"->{
                        UiSection("本轮演示内容"){
                            Text("3",style=MaterialTheme.typography.displayMedium,color=MaterialTheme.colorScheme.primary);Text("段虚构记录",style=MaterialTheme.typography.bodyMedium)
                            UiGroup{UiRow("导出功能","功能轮次接入","folder"){notify("首轮只验收 UI，尚未接入真实导出。")}}
                        }
                        UiSection("云端与其他设备"){InfoLine("cloud","尚未接入同步");Text("保存在本机，不等于已经备份到云端。",style=MaterialTheme.typography.bodyLarge)}
                        UiNotice("旧版 App 的资料库保留，本轮未读取、清理或迁移。","lock")
                    }
                    "about"->{
                        Column(Modifier.fillMaxWidth().padding(vertical=40.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(24.dp)){
                            Image(painterResource(R.drawable.brand_mark),"未完成图标",Modifier.size(110.dp))
                            Text("未完成",style=MaterialTheme.typography.headlineLarge)
                            Text("把当下留下来，\n让记忆在合适的时候回来。",style=MaterialTheme.typography.bodyLarge,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                            Text("0.5.0-ui1 · 原生 UI 验收版",style=MaterialTheme.typography.bodySmall)
                        }
                        UiGroup{UiRow("页面验收目录","37 个原生页面和状态","layers",action=catalog);UiRow("图标与组件","这套界面的共用语言","notes"){go("system")}}
                    }
                    "system"->{
                        UiIntro("形状各司其职。","同一套颜色、文字和操作反馈。")
                        UiSection("文字角色"){
                            Text("留在今天",style=MaterialTheme.typography.displayMedium)
                            Text("一段记忆的标题",style=MaterialTheme.typography.headlineLarge)
                            Text("线索与照片授权",style=MaterialTheme.typography.titleLarge)
                            Text("正文用于表达完整内容。中文优先阅读，不依赖装饰字形。",style=MaterialTheme.typography.bodyLarge)
                        }
                        UiSection("按钮与状态"){
                            UiButton("主要操作",icon="check"){};UiButton("次要操作",kind="tonal"){};UiButton("描边操作",kind="outlined"){};UiButton("文字操作",kind="text"){};UiButton("尚不可用",enabled=false){}
                        }
                        UiSection("图标"){
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){listOf("notes","draw","history","photo","lock","palette").forEach{UiIcon(it)}}
                        }
                    }
                    "loading"->{
                        Spacer(Modifier.height(64.dp))
                        Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){Surface(shape=LocalCookie.current,color=MaterialTheme.colorScheme.primaryContainer,modifier=Modifier.size(96.dp)){Box(contentAlignment=Alignment.Center){UiIcon("bookmark",Modifier.size(36.dp))}}}
                        UiIntro("正在收好这一段","内容仍在这里，保存完成后再离开。")
                        if(reduced)LinearProgressIndicator(progress={.55f},modifier=Modifier.fillMaxWidth())else LinearProgressIndicator(modifier=Modifier.fillMaxWidth())
                        Text("UI 加载状态预览",style=MaterialTheme.typography.bodySmall)
                    }
                    "save-error"->{
                        Spacer(Modifier.height(64.dp));UiIcon("warning",Modifier.size(48.dp),MaterialTheme.colorScheme.error)
                        UiIntro("这次没有收好。","文字、照片和选择都还在。\n可以重试，也可以先回去编辑。")
                        UiButton("重新保存",Modifier.fillMaxWidth(),"refresh"){go("sealed")}
                        UiButton("返回编辑",Modifier.fillMaxWidth(),kind="outlined"){go("write")}
                    }
                    "empty"->EmptyPanel("这里，还是空白。","不必等到特别的日子。\n一句话，也可以成为以后的一次相遇。","留下一段",{go("write")})
                    "offline"->{
                        UiNotice("当前为离线状态预览。")
                        Spacer(Modifier.height(40.dp));UiIcon("notes",Modifier.size(48.dp),MaterialTheme.colorScheme.primary)
                        UiIntro("这一刻，照样能留下。","需要外部 AI 的排版单独等待联网。")
                        UiButton("开始记录",Modifier.fillMaxWidth()){go("write")}
                        UiButton("AI 排版暂不可用",Modifier.fillMaxWidth(),kind="outlined",enabled=false){}
                    }
                }
            }}
        }
        ReviewFooter(r,s,go,notify)
    }
    }
}

private fun parentRoute(r:String)=when(r){
    "write","journal","past","settings","welcome","empty","offline","system"->"home"
    "seal","preview","drafts","photos","photo-manage","components","ai-consent","save-error","loading"->"write"
    "clues","context","sealed"->"seal";"ai-preview"->"ai-consent";"convert"->"journal";"recall"->"encounter";"original"->"recall";"response"->"original";"memory"->"past";"history"->"memory";"revisit-done"->"home";else->"settings"
}

@Composable
private fun ReviewFooter(r:String,s:ReviewSession,go:(String)->Unit,notify:(String)->Unit){
    val has=r in listOf("welcome","write","journal","photo-manage","ai-consent","ai-preview","convert","seal","preview","clues","context","sealed","recall","original","response","revisit-done","memory","ai-settings","loading")
    if(!has)return
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal=24.dp).padding(top=12.dp,bottom=16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
        when(r){
            "welcome"->UiButton("开始留下",Modifier.fillMaxWidth(),"forward"){go("home")}
            "write"->{
                if(LocalDensity.current.fontScale>1.5f){
                    Surface(color=MaterialTheme.colorScheme.surfaceContainerLow,shape=RoundedCornerShape(24.dp)){
                        Column(Modifier.fillMaxWidth().padding(8.dp)){
                            Row(verticalAlignment=Alignment.CenterVertically){UiButton("照片",Modifier.weight(1f),"photo","text"){go("photos")};UiIconButton("更多笔记操作","more"){go("drafts")}}
                            UiButton("AI 排成手帐",Modifier.fillMaxWidth(),"spark","text",s.body.isNotBlank()||s.photos>0){go("ai-consent")}
                        }
                    }
                }else Surface(color=MaterialTheme.colorScheme.surfaceContainerLow,shape=CircleShape){
                    Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically){
                        UiButton("照片",Modifier.weight(1f),"photo","text"){go("photos")}
                        UiButton("AI 排成手帐",Modifier.weight(1.7f),"spark","text",s.body.isNotBlank()||s.photos>0){go("ai-consent")}
                        UiIconButton("更多笔记操作","more"){go("drafts")}
                    }
                }
                UiButton("去封存",Modifier.fillMaxWidth(),"forward",enabled=s.body.isNotBlank()||s.photos>0){go("seal")}
            }
            "journal"->{
                Surface(color=MaterialTheme.colorScheme.surfaceContainerHigh,shape=CircleShape){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){
                    UiIconButton("加入文字","text"){s.journalItems++;s.journalSelected=true}
                    UiIconButton("加入照片","photo"){s.journalItems++;s.journalSelected=true}
                    UiIconButton("组件","sticky"){go("components")}
                    UiIconButton("更多手帐操作","more"){go("convert")}
                }}
                UiButton("去封存",Modifier.fillMaxWidth(),"forward",enabled=s.journalItems>0){go("seal")}
            }
            "photo-manage"->UiButton("完成整理",Modifier.fillMaxWidth(),"check"){go("write")}
            "ai-consent"->UiButton("生成候选版式",Modifier.fillMaxWidth(),"spark",enabled=s.aiAgree){go("ai-preview")}
            "ai-preview"->{UiButton("采用这个版式",Modifier.fillMaxWidth(),"check"){s.journalItems=3;go("journal")};UiButton("保留原稿",Modifier.fillMaxWidth(),kind="text"){go("write")}}
            "convert"->UiButton("确认转回笔记",Modifier.fillMaxWidth(),"check"){s.title=demoTitle;s.body="$demoFirst\n\n$demoBody";go("write")}
            "seal"->UiButton("确认封存",Modifier.fillMaxWidth(),"bookmark"){go("sealed")}
            "preview"->UiButton("返回封存确认",Modifier.fillMaxWidth(),"back","outlined"){go("seal")}
            "clues","context"->UiButton("保留并返回",Modifier.fillMaxWidth(),"check"){go("seal")}
            "sealed"->UiButton("回到今天",Modifier.fillMaxWidth(),"forward"){go("home")}
            "recall"->{UiButton(if(s.recall.isBlank())"直接打开原记录"else"保留回忆，打开原记录",Modifier.fillMaxWidth(),"forward"){go("original")};UiButton("暂缓七天",Modifier.fillMaxWidth(),kind="text"){notify("UI 预览：已展示暂缓出口，尚未调度真实事件。");go("home")}}
            "original"->UiButton("写下此刻的回应",Modifier.fillMaxWidth(),"forward"){go("response")}
            "response"->{UiButton("保存回应并完成",Modifier.fillMaxWidth(),"check",enabled=s.response.isNotBlank()){go("revisit-done")};UiButton("这次先不写",Modifier.fillMaxWidth(),kind="text"){go("revisit-done")}}
            "revisit-done"->UiButton("回到今天",Modifier.fillMaxWidth(),"forward"){go("home")}
            "memory"->UiButton("查看回忆与回应",Modifier.fillMaxWidth(),"history","outlined"){go("history")}
            "ai-settings"->UiButton("保存演示配置",Modifier.fillMaxWidth(),"check"){notify("本轮只预览配置页面，不保存密钥或连接服务。")}
            "loading"->UiButton("返回编辑",Modifier.fillMaxWidth(),kind="outlined"){go("write")}
        }
    }
}

@Composable
private fun NoteEditor(s:ReviewSession,go:(String)->Unit,notify:(String)->Unit,modifier:Modifier){
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=24.dp)){
        UiSegments(listOf("笔记","自由手帐"),0){if(it==1)go("journal")}
        Row(Modifier.padding(top=20.dp,bottom=22.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            UiIcon("calendar",Modifier.size(16.dp),MaterialTheme.colorScheme.onSurfaceVariant)
            Text("2026年12月11日",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        BasicTextField(s.title,{s.title=it},Modifier.fillMaxWidth().heightIn(min=48.dp).semantics{contentDescription="标题（可不填）"},textStyle=MaterialTheme.typography.headlineSmall.copy(color=MaterialTheme.colorScheme.onSurface),
            cursorBrush=SolidColor(MaterialTheme.colorScheme.primary),decorationBox={inner->Box{if(s.title.isEmpty())Text("标题",style=MaterialTheme.typography.headlineSmall,color=MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=.55f));inner()}})
        Spacer(Modifier.height(20.dp))
        BasicTextField(s.body,{s.body=it},Modifier.fillMaxWidth().heightIn(min=200.dp).semantics{contentDescription="笔记正文"},textStyle=MaterialTheme.typography.bodyLarge.copy(color=MaterialTheme.colorScheme.onSurface),
            cursorBrush=SolidColor(MaterialTheme.colorScheme.primary),decorationBox={inner->Box{if(s.body.isEmpty())Text("写下这一刻……",style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=.6f));inner()}})
        repeat(s.photos.coerceAtMost(3)){Image(painterResource(R.drawable.shore),"笔记中的示例照片",Modifier.fillMaxWidth().padding(vertical=12.dp).height(210.dp).clip(RoundedCornerShape(12.dp)),contentScale=ContentScale.Crop)}
        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun JournalEditor(s:ReviewSession,go:(String)->Unit,modifier:Modifier){
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=16.dp)){
        UiSegments(listOf("笔记","自由手帐"),1){if(it==0)go("write")}
        Row(Modifier.fillMaxWidth().padding(vertical=16.dp),horizontalArrangement=Arrangement.SpaceBetween){Text("自由画布",style=MaterialTheme.typography.labelMedium);Text("从空白开始",style=MaterialTheme.typography.labelMedium)}
        Box(Modifier.fillMaxWidth().heightIn(min=500.dp).border(1.dp,MaterialTheme.colorScheme.outlineVariant,RoundedCornerShape(4.dp)).background(ReviewTokens.paper)){
            if(s.journalItems==0)Column(Modifier.fillMaxWidth().padding(horizontal=32.dp,vertical=90.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(20.dp)){
                UiIcon("add",Modifier.size(40.dp),ReviewTokens.paperInk.copy(alpha=.65f));Text("空白的一页，\n从你放下的第一样东西开始。",color=ReviewTokens.paperInk,style=MaterialTheme.typography.titleLarge,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                Text("下方工具栏可以加入文字、照片和组件",color=ReviewTokens.paperInk,style=MaterialTheme.typography.bodySmall)
            }else{
                Column(Modifier.padding(24.dp),verticalArrangement=Arrangement.spacedBy(28.dp)){
                    Text("回家路上\n一场小雨",color=ReviewTokens.paperInk,style=MaterialTheme.typography.headlineLarge)
                    Surface(onClick={s.journalSelected=!s.journalSelected},color=ReviewTokens.lilac,modifier=Modifier.rotate(-4f).then(if(s.journalSelected)Modifier.border(2.dp,MaterialTheme.colorScheme.primary)else Modifier)){
                        Text("躲进街角的小店。\n雨停以后，路面像一张擦亮的镜子。",color=ReviewTokens.paperInk,modifier=Modifier.padding(24.dp),style=MaterialTheme.typography.bodyLarge)
                    }
                    if(s.journalItems>1)Image(painterResource(R.drawable.shore),"示例手帐照片",Modifier.fillMaxWidth().height(170.dp).rotate(3f),contentScale=ContentScale.Crop)
                }
            }
        }
        if(s.journalSelected)Surface(color=MaterialTheme.colorScheme.surfaceContainerHigh,shape=RoundedCornerShape(24.dp),modifier=Modifier.padding(top=16.dp)){
            Column(Modifier.padding(16.dp)){
                Text("已选中 · 便签",style=MaterialTheme.typography.titleMedium)
                Row{UiButton("修改文字",kind="text"){go("components")};UiIconButton("旋转","rotate"){};UiIconButton("删除","delete"){s.journalItems=0;s.journalSelected=false}}
                Slider(value=.4f,onValueChange={},modifier=Modifier.semantics{contentDescription="组件大小预览"})
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun UiChoice(title:String,sub:String,selected:Boolean,action:()->Unit){
    Surface(onClick=action,modifier=Modifier.fillMaxWidth().semantics{this.selected=selected;role=Role.RadioButton},shape=RoundedCornerShape(24.dp),
        color=if(selected)MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border=if(selected)BorderStroke(1.dp,MaterialTheme.colorScheme.outline)else null){
        Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
            RadioButton(selected,null)
            Column(verticalArrangement=Arrangement.spacedBy(4.dp)){Text(title,style=MaterialTheme.typography.titleMedium);Text(sub,style=MaterialTheme.typography.bodySmall)}
        }
    }
}

@Composable
private fun RecordPaper(s:ReviewSession){
    Surface(color=ReviewTokens.paper,contentColor=ReviewTokens.paperInk,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("2026年10月21日",style=MaterialTheme.typography.bodySmall);Text("笔记",style=MaterialTheme.typography.bodySmall)}
            Text(s.title.ifBlank{demoTitle},style=MaterialTheme.typography.headlineSmall)
            Text(s.body.ifBlank{demoFirst},style=MaterialTheme.typography.bodyLarge)
            Image(painterResource(R.drawable.shore),"记录中的海边照片",Modifier.fillMaxWidth().height(220.dp),contentScale=ContentScale.Crop)
            Text(demoBody,style=MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun JournalPaper(sample:Boolean){
    Surface(color=ReviewTokens.paper,contentColor=ReviewTokens.paperInk,shape=RoundedCornerShape(4.dp)){
        Column(Modifier.fillMaxWidth().padding(24.dp),verticalArrangement=Arrangement.spacedBy(24.dp)){
            Text(demoTitle,style=MaterialTheme.typography.headlineLarge)
            Image(painterResource(R.drawable.shore),"候选中的海边照片",Modifier.fillMaxWidth().height(210.dp).rotate(-3f),contentScale=ContentScale.Crop)
            Surface(color=ReviewTokens.lilac,modifier=Modifier.rotate(3f)){Text(demoFirst,style=MaterialTheme.typography.bodyLarge,modifier=Modifier.padding(24.dp),color=ReviewTokens.paperInk)}
            Text(demoBody,style=MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun Outcome(icon:String,title:String,sub:String){
    Column(Modifier.fillMaxWidth().padding(top=44.dp,bottom=24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(28.dp)){
        Surface(shape=if(icon=="history")CircleShape else LocalCookie.current,color=MaterialTheme.colorScheme.primaryContainer,modifier=Modifier.size(112.dp)){
            Box(contentAlignment=Alignment.Center){UiIcon(icon,Modifier.size(42.dp),MaterialTheme.colorScheme.onPrimaryContainer)}
        }
        Text(title,style=MaterialTheme.typography.displayMedium,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
        Text(sub,style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun EmptyPanel(title:String,sub:String,label:String,action:()->Unit){
    Column(Modifier.fillMaxWidth().padding(top=64.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(24.dp)){
        UiIcon("folder",Modifier.size(48.dp),MaterialTheme.colorScheme.primary)
        Text(title,style=MaterialTheme.typography.headlineLarge)
        Text(sub,style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
        UiButton(label,icon="forward",action=action)
    }
}

@Composable
private fun MemoryRow(day:String,month:String,title:String,action:()->Unit){
    Surface(onClick=action,modifier=Modifier.fillMaxWidth(),color=Color.Transparent){
        Row(Modifier.padding(vertical=20.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(20.dp)){
            Column(Modifier.width(48.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(day,style=MaterialTheme.typography.headlineLarge);Text(month,style=MaterialTheme.typography.bodySmall)}
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)){
                Text(title,style=MaterialTheme.typography.titleMedium)
                Text("2026年${month.replace(" 月","")} · 笔记",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                if(title==demoTitle)Text("海边",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            UiIcon("forward",Modifier.size(20.dp))
        }
    }
}

@Composable
private fun InfoLine(icon:String,text:String){Row(horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically){UiIcon(icon,color=MaterialTheme.colorScheme.primary);Text(text,style=MaterialTheme.typography.bodyLarge)}}
@Composable
private fun PrivacyItem(icon:String,title:String,text:String){Column(Modifier.padding(vertical=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){UiIcon(icon,color=MaterialTheme.colorScheme.primary);Text(title,style=MaterialTheme.typography.titleLarge);Text(text,style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)}}
@Composable
private fun DemoToggle(title:String,sub:String,initial:Boolean=false){var checked by remember{mutableStateOf(initial)};UiToggle(title,sub,checked){checked=it}}
