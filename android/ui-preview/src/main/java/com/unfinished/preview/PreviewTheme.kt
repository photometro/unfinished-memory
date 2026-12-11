package com.unfinished.preview

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import org.json.JSONObject

/** Values exported from the approved 8812 prototype; no wallpaper substitution. */
object ReviewTokens {
    val page = 24.dp
    val group = 28.dp
    val button = 28.dp
    val small = 8.dp
    val buttonMin = 56.dp
    val paper = Color(0xFFFFFDF8)
    val paperInk = Color(0xFF3A3040)
    val lilac = Color(0xFFE8DFF1)
    val brandPale = Color(0xFFD4E3FF)
    val brandBlue = Color(0xFF3866A0)
    const val spatialDamping = .8f
    const val spatialStiffness = 380f
}

private fun JSONObject.color(key: String) = Color(android.graphics.Color.parseColor(getString(key)))
private fun scheme(j: JSONObject, dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary=j.color("primary"), onPrimary=j.color("onPrimary"),
        primaryContainer=j.color("primaryContainer"), onPrimaryContainer=j.color("onPrimaryContainer"),
        secondary=j.color("secondary"), onSecondary=j.color("onSecondary"),
        secondaryContainer=j.color("secondaryContainer"), onSecondaryContainer=j.color("onSecondaryContainer"),
        tertiary=j.color("tertiary"), onTertiary=j.color("onTertiary"),
        tertiaryContainer=j.color("tertiaryContainer"), onTertiaryContainer=j.color("onTertiaryContainer"),
        background=j.color("surface"), onBackground=j.color("onSurface"),
        surface=j.color("surface"), onSurface=j.color("onSurface"),
        surfaceVariant=j.color("surfaceContainerHighest"), onSurfaceVariant=j.color("onSurfaceVariant"),
        surfaceContainerLowest=j.color("surfaceContainerLowest"), surfaceContainerLow=j.color("surfaceContainerLow"),
        surfaceContainer=j.color("surfaceContainer"), surfaceContainerHigh=j.color("surfaceContainerHigh"),
        surfaceContainerHighest=j.color("surfaceContainerHighest"),
        outline=j.color("outline"), outlineVariant=j.color("outlineVariant"),
        error=j.color("error"), onError=j.color("onError"), errorContainer=j.color("errorContainer"), onErrorContainer=j.color("onErrorContainer"),
        inverseSurface=j.color("inverseSurface"), inverseOnSurface=j.color("inverseOnSurface")
    )
}

@OptIn(ExperimentalTextApi::class)
private val ReviewFont = FontFamily(*listOf(400,500,550,600,650,700,750,800,850).map { weight ->
    Font(R.font.noto_sans_sc_variable, FontWeight(weight), variationSettings=FontVariation.Settings(FontVariation.weight(weight)))
}.toTypedArray())

private fun type(size: Int, height: Int, weight: Int=400) = TextStyle(
    fontFamily=ReviewFont, fontSize=size.sp, lineHeight=height.sp, fontWeight=FontWeight(weight), letterSpacing=0.sp
)
val ReviewTypography = Typography(
    displayLarge=type(57,66,800), displayMedium=type(45,54,750), displaySmall=type(36,44,700),
    headlineLarge=type(32,42,650), headlineMedium=type(28,38,650), headlineSmall=type(24,34,600),
    titleLarge=type(22,30,600), titleMedium=type(16,24,550), titleSmall=type(14,22,550),
    bodyLarge=type(16,28), bodyMedium=type(14,24), bodySmall=type(12,20),
    labelLarge=type(14,20,600), labelMedium=type(12,18,550), labelSmall=type(11,16,500)
)

val LocalCookie = staticCompositionLocalOf<Shape> { RoundedCornerShape(48.dp) }
val LocalReduced = staticCompositionLocalOf { false }

@Composable
fun ReviewTheme(dark: Boolean, palette: String, scale: Float, reduced: Boolean, content: @Composable () -> Unit) {
    val context=LocalContext.current
    val tokens=remember { JSONObject(context.assets.open("design-tokens.json").bufferedReader().use { it.readText() }) }
    val colors=remember(dark,palette) { scheme(tokens.getJSONObject("palettes").getJSONObject(palette).getJSONObject(if(dark)"dark" else "light"),dark) }
    val cookie=remember { CookieShape(tokens.getString("cookie7")) }
    val density=LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density,density.fontScale*scale), LocalCookie provides cookie, LocalReduced provides reduced) {
        MaterialTheme(colorScheme=colors,typography=ReviewTypography,shapes=Shapes(
            extraSmall=RoundedCornerShape(4.dp),small=RoundedCornerShape(8.dp),medium=RoundedCornerShape(16.dp),
            large=RoundedCornerShape(24.dp),extraLarge=RoundedCornerShape(28.dp)),content=content)
    }
}

/** Same sampled cookie7 outline as the approved Web clip-path. */
private class CookieShape(svg: String): Shape {
    private val points=Regex("-?\\d+(?:\\.\\d+)?").findAll(svg).map { it.value.toFloat() }.toList().chunked(2)
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val p=Path()
        points.forEachIndexed { i, xy ->
            val x=(.5f+xy[0]*.5f)*size.width
            val y=(.5f+xy[1]*.5f)*size.height
            if(i==0)p.moveTo(x,y) else p.lineTo(x,y)
        }
        p.close()
        return Outline.Generic(p)
    }
}
