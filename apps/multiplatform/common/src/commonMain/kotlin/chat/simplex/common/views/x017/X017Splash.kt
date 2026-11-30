package chat.simplex.common.views.x017

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chat.simplex.common.platform.font
import kotlinx.coroutines.delay

// ТЕНЬ (X 0.17), D13: splash «Из тени» — the word ТЕНЬ comes out of a blur over ~2.4 s,
// in Unbounded 500, grey #a3a6ac with a layered «volume» shadow, on a dark background.
private val SplashBackground = Color(0xFF0E0F11)
private val SplashText = Color(0xFFA3A6AC)

private var x017SplashShown = false

@Composable
fun X017Splash() {
  if (x017SplashShown) return
  var visible by remember { mutableStateOf(true) }
  if (!visible) return
  val unbounded = FontFamily(font("Unbounded", "unbounded_medium", FontWeight.Medium))
  val reveal = remember { Animatable(0f) }
  val fade = remember { Animatable(1f) }
  LaunchedEffect(Unit) {
    reveal.animateTo(1f, tween(2400, easing = FastOutSlowInEasing))
    delay(300)
    fade.animateTo(0f, tween(400))
    x017SplashShown = true
    visible = false
  }
  Box(
    Modifier.fillMaxSize().alpha(fade.value).background(SplashBackground),
    contentAlignment = Alignment.Center
  ) {
    val r = reveal.value
    val style = TextStyle(fontFamily = unbounded, fontWeight = FontWeight.Medium, fontSize = 56.sp, letterSpacing = 4.sp)
    Box(Modifier.blur(((1f - r) * 24f).dp).alpha(r)) {
      // the «thickness»: darker copies shifted down and right, from the back to the front
      for (i in 6 downTo 1) {
        Text("ТЕНЬ", style = style, color = Color(0xFF2A2C30).copy(alpha = 0.55f + i * 0.05f), modifier = Modifier.offset((i * 0.8f).dp, (i * 1.2f).dp))
      }
      Text("ТЕНЬ", style = style, color = SplashText)
    }
  }
}
