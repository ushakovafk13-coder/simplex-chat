package chat.simplex.common.views.x017

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chat.simplex.common.model.*
import chat.simplex.common.platform.*
import chat.simplex.common.views.*
import chat.simplex.common.views.helpers.*
import chat.simplex.common.views.migration.MigrateToDeviceView
import chat.simplex.common.views.migration.MigrationToState
import chat.simplex.common.views.onboarding.*
import chat.simplex.common.views.usersettings.changeNotificationsMode
import kotlinx.coroutines.delay

// ТЕНЬ «Стекло»: the first start asks only for a name. SimpleX's intro, network and conditions
// screens are replaced: the default servers and notification mode are kept, as SimpleX offers them.

private val X017Mute = Color(0xFFA5A9B2)

@Composable
fun X017Logo(size: Int = 44) {
  val unbounded = FontFamily(font("Unbounded", "unbounded_medium", FontWeight.Medium))
  val style = TextStyle(fontFamily = unbounded, fontWeight = FontWeight.Medium, fontSize = size.sp, letterSpacing = 4.sp)
  Box {
    for (i in 6 downTo 1) {
      Text("ТЕНЬ", style = style, color = Color(0xFF2A2C30).copy(alpha = 0.55f + i * 0.05f), modifier = Modifier.offset((i * 0.7f).dp, (i * 1.1f).dp))
    }
    Text("ТЕНЬ", style = style, color = Color(0xFFA3A6AC))
  }
}

@Composable
fun X017FirstRun(chatModel: ChatModel) {
  val displayName = rememberSaveable { mutableStateOf("") }
  val name = displayName.value.trim()
  val canCreate = name.isNotEmpty() && mkValidName(name) == name
  LaunchedEffect(Unit) { setLastVersionDefault(chatModel) }
  Box(Modifier.fillMaxSize()) {
    X017GlassBackground()
    Column(
      Modifier.fillMaxSize().systemBarsPadding().imePadding().padding(horizontal = 28.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      X017Logo()
      Spacer(Modifier.height(18.dp))
      Text(
        "Здесь нет номера телефона и почты. Вас найдут только те, кого вы пригласите.",
        color = X017Mute, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 20.sp
      )
      Spacer(Modifier.height(28.dp))
      Text("Как вас называть", Modifier.fillMaxWidth(), color = X017Mute, fontSize = 13.sp)
      Spacer(Modifier.height(6.dp))
      Box(Modifier.fillMaxWidth().x017Glass().padding(horizontal = 16.dp, vertical = 4.dp)) {
        ProfileNameField(displayName, "Имя", { it.trim() == mkValidName(it) })
      }
      Spacer(Modifier.height(16.dp))
      Box(
        Modifier
          .fillMaxWidth()
          .height(52.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(if (canCreate) X017GlassStrong else X017GlassFill)
          .clickable(enabled = canCreate) { createProfileOnboarding(chatModel, displayName.value) {} },
        contentAlignment = Alignment.Center
      ) {
        Text(
          "Создать профиль",
          color = if (canCreate) X017GlassOnStrong else X017Mute,
          fontSize = 16.sp, fontWeight = FontWeight.SemiBold
        )
      }
      Spacer(Modifier.height(8.dp))
      Text(
        "Перенести с другого телефона",
        Modifier
          .clip(RoundedCornerShape(16.dp))
          .clickable {
            if (chatModel.migrationState.value == null) {
              chatModel.migrationState.value = MigrationToState.PasteOrScanLink
            }
            ModalManager.fullscreen.showCustomModal(animated = false) { close -> MigrateToDeviceView(close) }
          }
          .padding(horizontal = 14.dp, vertical = 10.dp),
        color = X017Mute, fontSize = 15.sp
      )
    }
  }
}

/** After the name: starts the chat, keeps the default notifications and accepts the preset servers' conditions. */
@Composable
fun X017AutoSetup(chatModel: ChatModel) {
  var fallback by remember { mutableStateOf(false) }
  if (fallback) {
    OnboardingConditionsView(chatModel)
    return
  }
  LaunchedEffect(Unit) {
    prepareChatBeforeFinishingOnboarding()
    changeNotificationsMode(NotificationsMode.default, chatModel)
    var waited = 0
    while (chatModel.conditions.value.serverOperators.isEmpty() && waited < 15_000) {
      delay(250)
      waited += 250
    }
    val ops = chatModel.conditions.value.serverOperators
    if (ops.isEmpty()) {
      fallback = true
    } else {
      val ids = OnboardingSharedState.selectedOperatorIds.ifEmpty { ops.filter { it.enabled }.map { it.operatorId }.toSet() }
      if (ids.isEmpty()) fallback = true else acceptConditions(ids)
    }
  }
  Box(Modifier.fillMaxSize()) {
    X017GlassBackground()
    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
      X017Logo(size = 32)
      Spacer(Modifier.height(24.dp))
      CircularProgressIndicator(Modifier.size(28.dp), color = Color.White, strokeWidth = 2.dp)
      Spacer(Modifier.height(14.dp))
      Text("Готовим ТЕНЬ…", color = X017Mute, fontSize = 15.sp)
    }
  }
}
