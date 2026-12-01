package chat.simplex.common.views.x017

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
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
import chat.simplex.common.AppLock
import chat.simplex.common.model.*
import chat.simplex.common.platform.*
import chat.simplex.common.views.*
import chat.simplex.common.views.helpers.*
import chat.simplex.common.views.helpers.DatabaseUtils.ksAppPassword
import chat.simplex.common.views.helpers.DatabaseUtils.ksSelfDestructPassword
import chat.simplex.common.views.localauth.SetAppPasscodeView
import chat.simplex.common.views.migration.MigrateToDeviceView
import chat.simplex.common.views.migration.MigrationToState
import chat.simplex.common.views.onboarding.*
import chat.simplex.common.views.usersettings.LAMode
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

/** After the name: the app passcode and the panic passcode, then the chat starts with the default notifications,
 *  ТЕНЬ's privacy defaults and the preset servers' conditions accepted. */
@Composable
fun X017AutoSetup(chatModel: ChatModel) {
  var fallback by remember { mutableStateOf(false) }
  // 0: app passcode, 1: panic passcode, 2: finishing
  var step by rememberSaveable { mutableStateOf(if (ChatController.appPrefs.performLA.get()) 2 else 0) }
  if (fallback) {
    OnboardingConditionsView(chatModel)
    return
  }
  LaunchedEffect(Unit) {
    prepareChatBeforeFinishingOnboarding()
    changeNotificationsMode(NotificationsMode.default, chatModel)
  }
  when (step) {
    0 -> X017PasscodeStep(
      title = "Пароль на вход",
      reason = "Без него ТЕНЬ не откроется. Он нужен каждый раз, когда вы возвращаетесь в приложение.",
      keychain = ksAppPassword,
      prohibited = ksSelfDestructPassword,
      onSet = {
        val prefs = ChatController.appPrefs
        prefs.laNoticeShown.set(true)
        prefs.laMode.set(LAMode.PASSCODE)
        prefs.performLA.set(true)
        AppLock.userAuthorized.value = true
        chatModel.showAuthScreen.value = true
        step = 1
      },
      onSkip = {
        ChatController.appPrefs.laNoticeShown.set(true)
        step = 2
      }
    )
    1 -> X017PasscodeStep(
      title = "Пароль паники",
      reason = "Если вас заставят открыть ТЕНЬ, введите его вместо обычного: все чаты и контакты сотрутся, откроется пустая ТЕНЬ.",
      keychain = ksSelfDestructPassword,
      prohibited = ksAppPassword,
      onSet = {
        val prefs = ChatController.appPrefs
        prefs.selfDestruct.set(true)
        prefs.selfDestructDisplayName.set(chatModel.currentUser.value?.displayName)
        step = 2
      },
      onSkip = { step = 2 }
    )
    else -> {
      LaunchedEffect(Unit) {
        var waited = 0
        while ((chatModel.chatRunning.value != true || chatModel.conditions.value.serverOperators.isEmpty()) && waited < 15_000) {
          delay(250)
          waited += 250
        }
        x017PrivacyDefaults(chatModel)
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
  }
}

@Composable
private fun X017PasscodeStep(
  title: String,
  reason: String,
  keychain: DatabaseUtils.KeyStoreItem,
  prohibited: DatabaseUtils.KeyStoreItem,
  onSet: () -> Unit,
  onSkip: () -> Unit
) {
  Surface(Modifier.fillMaxSize(), color = MaterialTheme.colors.background.copy(1f), contentColor = LocalContentColor.current) {
    SetAppPasscodeView(
      passcodeKeychain = keychain,
      prohibitedPasscodeKeychain = prohibited,
      title = title,
      reason = reason,
      submit = onSet,
      cancel = onSkip,
      close = {}
    )
  }
}

/** Fewer traces for a new profile: no delivery receipts, and messages in new chats disappear after 30 minutes. */
internal suspend fun x017PrivacyDefaults(chatModel: ChatModel) {
  val prefs = ChatController.appPrefs
  val user = chatModel.currentUser.value ?: return
  try {
    chatModel.controller.apiSetUserContactReceipts(user, UserMsgReceiptSettings(enable = false, clearOverrides = false))
    chatModel.controller.apiSetUserGroupReceipts(user, UserMsgReceiptSettings(enable = false, clearOverrides = false))
    prefs.privacyDeliveryReceiptsSet.set(true)
    chatModel.currentUser.value = user.copy(sendRcptsContacts = false, sendRcptsSmallGroups = false)
  } catch (e: Exception) {
    Log.e(TAG, "x017PrivacyDefaults receipts: ${e.stackTraceToString()}")
  }
  val u = chatModel.currentUser.value ?: return
  val full = u.fullPreferences.copy(timedMessages = TimedMessagesPreference(allow = FeatureAllowed.YES, ttl = X017_DISAPPEARING_TTLS.last()))
  val updated = chatModel.controller.apiUpdateProfile(u.remoteHostId, u.profile.toProfile().copy(preferences = full.toPreferences()))
  if (updated != null) chatModel.updateCurrentUser(u.remoteHostId, updated.first, full)
}
