package chat.simplex.common.views.x017

import SectionBottomSpacer
import SectionTextFooter
import SectionView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chat.simplex.common.model.*
import chat.simplex.common.platform.*
import chat.simplex.common.ui.theme.*
import chat.simplex.common.views.helpers.*
import chat.simplex.common.views.helpers.DatabaseUtils.ksAppPassword
import chat.simplex.common.views.helpers.DatabaseUtils.ksSelfDestructPassword
import chat.simplex.common.views.localauth.SetAppPasscodeView
import chat.simplex.common.views.usersettings.*
import chat.simplex.res.*
import dev.icerock.moko.resources.compose.painterResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ТЕНЬ (X 0.17): the few settings that matter. Chats: how soon messages disappear in new chats.
// Security: the login and panic passcodes. Notifications and calls: on or off.

/** The disappearing time of new chats, in seconds, or null when messages stay. */
private fun x017DefaultTtl(user: User?): Int? =
  user?.fullPreferences?.timedMessages?.ttl

fun x017TtlText(ttl: Int?): String = if (ttl == null) "Сообщения не исчезают" else "Сообщения исчезают через ${ttl / 60} мин"

private fun x017UpdateUserPreferences(update: (FullChatPreferences) -> FullChatPreferences) {
  val user = chatModel.currentUser.value ?: return
  withBGApi {
    val full = update(user.fullPreferences)
    val updated = chatModel.controller.apiUpdateProfile(user.remoteHostId, user.profile.toProfile().copy(preferences = full.toPreferences()))
    if (updated != null) {
      val (profile, contacts) = updated
      chatModel.updateCurrentUser(user.remoteHostId, profile, full)
      withContext(Dispatchers.Main) {
        contacts.forEach { chatModel.chatsContext.updateContact(user.remoteHostId, it) }
      }
    }
  }
}

@Composable
fun X017ChatsSettingsView() {
  val ttl = x017DefaultTtl(chatModel.currentUser.value)
  ColumnWithScrollBar {
    AppBarTitle("Чаты")
    SectionView("Сообщения исчезают через") {
      val options: List<Int?> = X017_DISAPPEARING_TTLS + listOf(null)
      Column(Modifier.padding(horizontal = DEFAULT_PADDING, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(3).forEach { row ->
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { option ->
              val on = option == ttl
              Box(
                Modifier
                  .weight(if (option == null) 2f else 1f)
                  .height(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .then(if (on) Modifier.background(X017GlassStrong) else Modifier.border(1.dp, X017GlassEdge, RoundedCornerShape(14.dp)))
                  .clickable {
                    x017UpdateUserPreferences { it.copy(timedMessages = TimedMessagesPreference(allow = FeatureAllowed.YES, ttl = option)) }
                  },
                contentAlignment = Alignment.Center
              ) {
                Text(
                  if (option == null) "Не исчезают" else "${option / 60} мин",
                  color = if (on) X017GlassOnStrong else Color.White,
                  fontSize = 15.sp,
                  fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium
                )
              }
            }
            if (row.size < 3 && row.none { it == null }) Spacer(Modifier.weight((3 - row.size).toFloat()))
          }
        }
      }
    }
    SectionTextFooter("Для новых чатов. «Не исчезают» подходит для обычной переписки. В каждом чате срок можно поменять отдельно, сообщения стираются у обоих.")
    SectionBottomSpacer()
  }
}

private fun x017SetPasscode(keychain: DatabaseUtils.KeyStoreItem, prohibited: DatabaseUtils.KeyStoreItem, title: String, reason: String, done: () -> Unit) {
  ModalManager.fullscreen.showCustomModal { close ->
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colors.background.copy(1f), contentColor = LocalContentColor.current) {
      SetAppPasscodeView(
        passcodeKeychain = keychain,
        prohibitedPasscodeKeychain = prohibited,
        title = title,
        reason = reason,
        submit = done,
        cancel = {},
        close = close
      )
    }
  }
}

private fun x017WithCurrentPasscode(title: String, block: () -> Unit) {
  authenticate(title, "Введите текущий пароль входа", oneTime = true) { r ->
    when (r) {
      LAResult.Success -> block()
      is LAResult.Error -> laFailedAlert()
      else -> {}
    }
  }
}

@Composable
fun X017SecurityView() {
  val prefs = chatModel.controller.appPrefs
  val hasLogin = remember { prefs.performLA.state }
  val hasPanic = remember { prefs.selfDestruct.state }
  val panicReason = "Если вас заставят открыть ТЕНЬ, введите его вместо обычного: всё сотрётся, и ТЕНЬ откроется как только что установленная."
  ColumnWithScrollBar {
    AppBarTitle("Безопасность")
    SectionView {
      if (hasLogin.value) {
        SettingsActionItem(painterResource(MR.images.ic_lock), "Сменить пароль входа", {
          x017WithCurrentPasscode("Сменить пароль входа") {
            x017SetPasscode(ksAppPassword, ksSelfDestructPassword, "Новый пароль входа", "Без него ТЕНЬ не откроется.") {
              AlertManager.shared.showAlertMsg("Пароль входа изменён")
            }
          }
        })
        SettingsActionItem(painterResource(MR.images.ic_shield), if (hasPanic.value) "Сменить пароль паники" else "Задать пароль паники", {
          x017WithCurrentPasscode("Пароль паники") {
            x017SetPasscode(ksSelfDestructPassword, ksAppPassword, "Пароль паники", panicReason) {
              prefs.selfDestruct.set(true)
              AlertManager.shared.showAlertMsg(if (hasPanic.value) "Пароль паники изменён" else "Пароль паники задан")
            }
          }
        })
      } else {
        SettingsActionItem(painterResource(MR.images.ic_lock), "Задать пароль входа", {
          x017SetPasscode(ksAppPassword, ksSelfDestructPassword, "Пароль на вход", "Без него ТЕНЬ не откроется. Он нужен каждый раз, когда вы возвращаетесь в приложение.") {
            prefs.laNoticeShown.set(true)
            prefs.laMode.set(LAMode.PASSCODE)
            prefs.laLockDelay.set(0)
            prefs.performLA.set(true)
            chatModel.showAuthScreen.value = true
          }
        })
      }
      SettingsActionItemWithContent(painterResource(MR.images.ic_timer), "Блокировка") {
        Text(if (hasLogin.value) "Сразу при сворачивании" else "Нет пароля", color = Color(0xFFA5A9B2), fontSize = 14.sp)
      }
    }
    SectionTextFooter("Пароль паники стирает все чаты и контакты. После него ТЕНЬ выглядит как только что установленная: без профиля и без пароля.")
    SectionBottomSpacer()
  }
}

/** Calls are a profile preference: off means nobody can call you and you can't call. */
@Composable
fun X017CallsToggle(stopped: Boolean) {
  val user = chatModel.currentUser.value
  val on = user?.fullPreferences?.calls?.allow != FeatureAllowed.NO
  PreferenceToggleWithIcon("Звонки", painterResource(MR.images.ic_videocam), disabled = stopped || user == null, checked = on) { enable ->
    x017UpdateUserPreferences { it.copy(calls = SimpleChatPreference(allow = if (enable) FeatureAllowed.YES else FeatureAllowed.NO)) }
  }
}

@Composable
fun X017NotificationsToggle(stopped: Boolean) {
  val mode = remember { chatModel.controller.appPrefs.notificationsMode.state }
  PreferenceToggleWithIcon("Уведомления", painterResource(MR.images.ic_bolt), disabled = stopped, checked = mode.value != NotificationsMode.OFF) { enable ->
    changeNotificationsMode(if (enable) NotificationsMode.default else NotificationsMode.OFF, chatModel)
  }
}
