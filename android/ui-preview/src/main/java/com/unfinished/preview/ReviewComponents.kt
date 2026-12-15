package com.unfinished.preview

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

private val iconPaths=mapOf(
    "search" to "M21 21 L16 16 M18 10 A8 8 0 1 1 2 10 A8 8 0 0 1 18 10",
    "add" to "M12 5v14M5 12h14", "more" to "M12 5h.01M12 12h.01M12 19h.01",
    "bell" to "M18 8 A6 6 0 0 0 6 8 C6 15 3 15 3 17 H21 C21 15 18 15 18 8 M10 21 H14",
    "refresh" to "M20 7 V12 H15 M20 12 A8 8 0 1 0 18 18",
    "cloud" to "M6 18 A5 5 0 0 1 6 8 A7 7 0 0 1 19 9 A4.5 4.5 0 0 1 18 18 H6",
    "eye" to "M2 12 S6 5 12 5 S22 12 22 12 S18 19 12 19 S2 12 2 12 M15 12 A3 3 0 1 1 9 12 A3 3 0 0 1 15 12",
    "photo" to "M3 4h18v16H3V4m0 12l6-6 5 5 3-3 4 4M16 8h.01",
    "warning" to "M12 3L2 21h20L12 3zm0 6v5m0 3h.01", "stop" to "M5 5h14v14H5z",
    "folder" to "M3 6h7l2 2h9v12H3z", "layers" to "M12 3L2 8l10 5 10-5-10-5zM2 12l10 5 10-5M2 16l10 5 10-5",
    "back" to "M20 12H4m6-6l-6 6 6 6", "forward" to "M4 12h16m-6-6l6 6-6 6",
    "close" to "M5 5l14 14M19 5L5 19", "check" to "M4 12l5 5L20 6",
    "delete" to "M3 6h18M8 6V3h8v3M5 6l1 15h12l1-15M10 10v7M14 10v7",
    "rotate" to "M20 4 V10 H14 M20 10 A8 8 0 1 0 19 18", "text" to "M4 4h16M12 4v16M8 20h8",
    "history" to "M3 4 V10 H9 M3 10 A9 9 0 1 1 4 18 M12 5 V12 L16 14",
    "description" to "M6 2h8l4 4v16H6zM14 2v5h4M9 12h6M9 16h6",
    "lock" to "M5 10 H19 V21 H5 Z M8 10 V6 A4 4 0 0 1 16 6 V10", "bookmark" to "M6 3h12v18l-6-4-6 4z",
    "notes" to "M4 5h16M4 10h16M4 15h10M4 20h7", "draw" to "M3 21l4-1L21 6l-4-4L3 16v5zm12-17l4 4",
    "list" to "M4 6h.01M4 12h.01M4 18h.01M9 6h11M9 12h11M9 18h11",
    "down" to "M12 4v15m-6-6 6 6 6-6",
    "info" to "M12 11 V17 M12 7 H12.01 M22 12 A10 10 0 1 1 2 12 A10 10 0 0 1 22 12",
    "security" to "M12 2l8 4v6c0 5-8 10-8 10S4 17 4 12V6l8-4z",
    "palette" to "M21 12 A9 9 0 1 0 12 21 H14 A2 2 0 0 0 14 17 H13 A2 2 0 0 1 13 13 H19 A2 2 0 0 0 21 12 Z M7 9 H7.01 M10 6 H10.01 M15 6 H15.01",
    "calendar" to "M3 5h18v16H3zM7 2v6M17 2v6M3 10h18",
    "sticky" to "M3 3h18v12l-6 6H3V3m12 18v-6h6",
    "spark" to "M12 2l3 7 7 3-7 3-3 7-3-7-7-3 7-3 3-7z",
    "settings" to "M9 3 H15 L16 7 L20 8 L21 14 L17 16 L16 21 H9 L8 16 L4 14 L5 8 L9 7 L10 3 Z M15 12 A3 3 0 1 1 9 12 A3 3 0 0 1 15 12"
)

@Composable
fun UiIcon(name:String, modifier:Modifier=Modifier.size(24.dp), color:Color=LocalContentColor.current) {
    val path=remember(name) { PathParser().parsePathString(iconPaths[name]?:iconPaths.getValue("notes")).toPath() }
    Canvas(modifier) {
        scale(size.width/24f,size.height/24f,pivot=androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(path,color,style=Stroke(1.8f,cap=StrokeCap.Round,join=StrokeJoin.Round))
        }
    }
}

@Composable
fun UiIconButton(label:String, icon:String, tonal:Boolean=false, highlight:Boolean=false, action:()->Unit) {
    val interactions=remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val reduced=LocalReduced.current
    val radius by animateDpAsState(if(pressed&&!reduced)14.dp else 24.dp,spring(.8f,600f),label="icon press")
    val size by animateFloatAsState(if(pressed&&!reduced) .94f else 1f,spring(.8f,600f),label="icon scale")
    IconButton(onClick=action,modifier=Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp)
        .graphicsLayer{scaleX=size;scaleY=size}
        .then(if(tonal || highlight || pressed)Modifier.background(if(highlight)MaterialTheme.colorScheme.primaryContainer else if(tonal)MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.secondaryContainer,RoundedCornerShape(radius)) else Modifier)
        .semantics { contentDescription=label },interactionSource=interactions) { UiIcon(icon,Modifier.size(22.dp)) }
}

@Composable
fun UiButton(label:String, modifier:Modifier=Modifier, icon:String?=null, kind:String="filled", enabled:Boolean=true, action:()->Unit) {
    val interactions=remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val reduced=LocalReduced.current
    val radius by animateDpAsState(if(pressed&&!reduced)16.dp else ReviewTokens.button,
        spring(dampingRatio=ReviewTokens.spatialDamping,stiffness=ReviewTokens.spatialStiffness),label="button corners")
    val scale by animateFloatAsState(if(pressed&&!reduced) .97f else 1f,spring(.8f,600f),label="button press")
    val body:@Composable RowScope.()->Unit={
        if(icon!=null){UiIcon(icon,Modifier.size(20.dp));Spacer(Modifier.width(8.dp))}
        Text(label,style=MaterialTheme.typography.labelLarge)
    }
    val m=modifier.heightIn(min=ReviewTokens.buttonMin).graphicsLayer{scaleX=scale;scaleY=scale}
    when(kind){
        "outlined" -> OutlinedButton(action,m,enabled,shape=RoundedCornerShape(radius),interactionSource=interactions,content=body)
        "text" -> TextButton(action,m,enabled,interactionSource=interactions,content=body)
        "tonal" -> FilledTonalButton(action,m,enabled,shape=RoundedCornerShape(radius),interactionSource=interactions,content=body)
        else -> Button(action,m,enabled,shape=RoundedCornerShape(radius),interactionSource=interactions,content=body)
    }
}

@Composable
fun UiIntro(title:String, sub:String="") {
    Text(title,style=MaterialTheme.typography.headlineLarge,modifier=Modifier.padding(top=16.dp,bottom=16.dp))
    if(sub.isNotEmpty())Text(sub,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(bottom=16.dp))
}

@Composable
fun UiNotice(text:String, icon:String="info") {
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow,RoundedCornerShape(16.dp)).padding(16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        UiIcon(icon,Modifier.padding(top=2.dp).size(22.dp),MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun UiSection(label:String, content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().padding(top=24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text(label,style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
        content()
    }
}

@Composable
fun UiGroup(content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(ReviewTokens.group)),verticalArrangement=Arrangement.spacedBy(2.dp),content=content)
}

@Composable
fun UiRow(title:String, sub:String="", icon:String="", trailing:String="forward", action:()->Unit) {
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow).clickable(onClick=action)
        .heightIn(min=76.dp).padding(16.dp).semantics(mergeDescendants=true){},verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
        if(icon.isNotEmpty())UiIcon(icon,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            if(sub.isNotEmpty())Text(sub,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if(trailing.isNotEmpty())UiIcon(trailing,Modifier.size(20.dp),MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun UiToggle(title:String, sub:String="", checked:Boolean, changed:(Boolean)->Unit) {
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow).padding(16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            if(sub.isNotEmpty())Text(sub,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked,changed,modifier=Modifier.semantics { contentDescription=title },thumbContent=if(checked){{UiIcon("check",Modifier.size(16.dp))}}else null)
    }
}

@Composable
fun UiSegments(labels:List<String>,selected:Int,changed:(Int)->Unit) {
    val large=androidx.compose.ui.platform.LocalDensity.current.fontScale>1.6f
    if(large) {
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            labels.forEachIndexed{i,t->Segment(t,i==selected,Modifier.fillMaxWidth()){changed(i)}}
        }
    }else Row(Modifier.fillMaxWidth().selectableGroup(),horizontalArrangement=Arrangement.spacedBy(2.dp)) {
        labels.forEachIndexed{i,t->Segment(t,i==selected,Modifier.weight(1f)){changed(i)}}
    }
}

@Composable
private fun Segment(label:String,selected:Boolean,modifier:Modifier,action:()->Unit){
    val corner by animateDpAsState(if(selected)28.dp else 8.dp,spring(.8f,380f),label="selection corners")
    Surface(onClick=action,modifier=modifier.semantics { this.selected=selected; role=Role.RadioButton },
        color=if(selected)MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,shape=RoundedCornerShape(corner)) {
        Row(Modifier.heightIn(min=48.dp).padding(horizontal=8.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center){
            if(selected){UiIcon("check",Modifier.size(17.dp));Spacer(Modifier.width(6.dp))}
            Text(label,style=MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun UiField(label:String,value:String,change:(String)->Unit,placeholder:String="",lines:Int=1){
    OutlinedTextField(value,change,Modifier.fillMaxWidth(),label={Text(label)},placeholder={Text(placeholder)},
        minLines=lines,maxLines=if(lines==1)1 else 12,singleLine=lines==1,shape=RoundedCornerShape(12.dp),textStyle=MaterialTheme.typography.bodyLarge)
}
