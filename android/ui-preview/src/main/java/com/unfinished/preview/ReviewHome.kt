package com.unfinished.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ReviewHome(encounter:Boolean,label:String,go:(String)->Unit){
    Column(Modifier.fillMaxSize()){
        Row(Modifier.fillMaxWidth().heightIn(min=64.dp).padding(start=28.dp,end=24.dp),verticalAlignment=Alignment.CenterVertically){
            Text(LocalDate.now().format(DateTimeFormatter.ofPattern("M 月 d 日  ·  EEEE",Locale.CHINA)),style=MaterialTheme.typography.labelMedium,modifier=Modifier.weight(1f))
            UiIconButton("设置","settings",true){go("settings")}
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()){
            val w=maxWidth
            val h=maxHeight
            val flexible=h<560.dp||LocalDensity.current.fontScale>1.5f
            if(flexible){
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(28.dp)){
                    HomeHeadline(encounter)
                    if(encounter)Invitation(Modifier.fillMaxWidth().heightIn(min=300.dp),label,flat=true){go("recall")}
                    RecordShape(Modifier.fillMaxWidth().heightIn(min=270.dp),false,flat=true){go("write")}
                    PastShape(Modifier.size(w*.52f).align(Alignment.End)){go("past")}
                    Spacer(Modifier.height(12.dp))
                }
            }else Box(Modifier.fillMaxSize()){
                Box(Modifier.padding(start=28.dp,top=20.dp)){HomeHeadline(encounter)}
                if(encounter){
                    RecordShape(Modifier.offset(x=w*.08f,y=h*.60f).size(w*.49f,w*.47f),true){go("write")}
                    PastShape(Modifier.offset(x=w*.62f,y=h*.79f).size(w*.32f)){go("past")}
                    Invitation(Modifier.offset(x=w*.24f,y=h*.20f).size(w*.72f),label){go("recall")}
                }else{
                    RecordShape(Modifier.offset(x=w*.08f,y=h*.27f).size(w*.76f,w*.70f),false){go("write")}
                    PastShape(Modifier.offset(x=w*.56f,y=h*.67f).size(w*.40f)){go("past")}
                }
            }
        }
    }
}

@Composable
private fun HomeHeadline(encounter:Boolean){
    val large=LocalDensity.current.fontScale>1.5f
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
        Text(if(encounter)"遇见，"else"今天，",style=MaterialTheme.typography.displayLarge.copy(fontSize=if(large)48.sp else 57.sp,lineHeight=if(large)56.sp else 66.sp,fontWeight=FontWeight(850),letterSpacing=(-2.5).sp))
        Text(if(encounter)"过去的自己。"else"想记点什么？",style=MaterialTheme.typography.headlineSmall.copy(fontWeight=FontWeight.Normal))
    }
}

@Composable
private fun RecordShape(modifier:Modifier,small:Boolean,flat:Boolean=false,action:()->Unit){
    val interaction=remember{MutableInteractionSource()};val pressed by interaction.collectIsPressedAsState();val reduced=LocalReduced.current
    val rotation by animateFloatAsState(if(flat)0f else if(small)5f else if(pressed&&!reduced)-3f else -6f,spring(.8f,600f),label="record rotation")
    val scale by animateFloatAsState(if(pressed&&!reduced).98f else 1f,spring(.8f,600f),label="record press")
    val corner by animateDpAsState(if(pressed&&!reduced)32.dp else if(small)32.dp else 48.dp,spring(.8f,600f),label="record corner")
    Surface(onClick=action,interactionSource=interaction,modifier=modifier.graphicsLayer{rotationZ=rotation;scaleX=scale;scaleY=scale},
        shape=RoundedCornerShape(corner),color=MaterialTheme.colorScheme.primaryContainer,contentColor=MaterialTheme.colorScheme.onPrimaryContainer){
        Box(Modifier.fillMaxSize().graphicsLayer{rotationZ=-rotation}.padding(if(small)24.dp else 32.dp)){
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text("留下一段",style=if(small)MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge.copy(fontWeight=FontWeight(750)))
                Text("文字，或一页手帐",style=MaterialTheme.typography.labelMedium)
            }
            Box(Modifier.size(if(small)32.dp else 44.dp).align(Alignment.BottomStart).background(MaterialTheme.colorScheme.onPrimaryContainer,CircleShape),contentAlignment=Alignment.Center){
                UiIcon("forward",Modifier.size(if(small)20.dp else 24.dp),MaterialTheme.colorScheme.primaryContainer)
            }
        }
    }
}

@Composable
private fun PastShape(modifier:Modifier,action:()->Unit){
    val interaction=remember{MutableInteractionSource()};val pressed by interaction.collectIsPressedAsState();val reduced=LocalReduced.current
    val scale by animateFloatAsState(if(pressed&&!reduced).96f else 1f,spring(.8f,600f),label="past press")
    Surface(onClick=action,interactionSource=interaction,modifier=modifier.graphicsLayer{scaleX=scale;scaleY=scale},shape=CircleShape,color=MaterialTheme.colorScheme.secondaryContainer,contentColor=MaterialTheme.colorScheme.onSecondaryContainer){
        Column(Modifier.fillMaxSize().padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp,Alignment.CenterVertically)){
            UiIcon("history",Modifier.size(26.dp))
            Text("过去",style=MaterialTheme.typography.headlineSmall.copy(fontWeight=FontWeight(650)))
        }
    }
}

@Composable
private fun Invitation(modifier:Modifier,label:String,flat:Boolean=false,action:()->Unit){
    val interaction=remember{MutableInteractionSource()};val pressed by interaction.collectIsPressedAsState();val reduced=LocalReduced.current
    val scale by animateFloatAsState(if(pressed&&!reduced).96f else 1f,spring(.8f,600f),label="invitation press")
    Surface(onClick=action,interactionSource=interaction,modifier=modifier.graphicsLayer{scaleX=scale;scaleY=scale},shape=if(flat)RoundedCornerShape(48.dp)else LocalCookie.current,color=MaterialTheme.colorScheme.tertiaryContainer,contentColor=MaterialTheme.colorScheme.onTertiaryContainer){
        Column(Modifier.fillMaxSize().padding(28.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp,Alignment.CenterVertically)){
            Text("一段过去的记录",style=MaterialTheme.typography.labelMedium)
            Text("先回忆一下",style=MaterialTheme.typography.headlineSmall.copy(fontWeight=FontWeight(750)))
            Text(label,style=MaterialTheme.typography.labelMedium)
            UiIcon("forward",Modifier.padding(top=12.dp).size(26.dp))
        }
    }
}
