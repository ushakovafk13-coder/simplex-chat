package chat.simplex.common.views.x017

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chat.simplex.common.model.*
import chat.simplex.common.model.ChatModel.controller
import chat.simplex.common.platform.Log
import chat.simplex.common.platform.TAG
import chat.simplex.common.ui.theme.*
import chat.simplex.common.views.chatlist.openGroupChat
import chat.simplex.common.views.helpers.*
import chat.simplex.common.views.usersettings.SettingsActionItem
import chat.simplex.res.MR
import dev.icerock.moko.resources.compose.painterResource
import kotlinx.coroutines.*
import kotlinx.datetime.Clock

// ТЕНЬ (X 0.17), stage 6: «Чёрная комната».
// A room is an ordinary SimpleX group of two (no protocol or crypto changes), recognised by a marker in the
// group description. The inviter (owner) creates it and invites a contact; once the contact has joined,
// the owner writes the end time into the group profile, so both phones count down to the same moment.
// The timer is wall-clock: closing the app or losing the network does not stop or extend it.
// When the time is up, or either side presses «Завершить», the owner deletes the group (this notifies the guest),
// the guest leaves and deletes it; group deletion removes all messages and files of the room locally.
object X017BlackRoom {
  const val NAME = "Чёрная комната"
  val DURATIONS: List<Int> = listOf(5 * 60, 15 * 60, 20 * 60, 30 * 60)
  private const val MARKER = "x017room:v1"
  // an invitation that nobody accepted is removed after an hour
  private const val PENDING_TTL_SEC = 60 * 60L
  private val BLOCKED_FILE_EXTENSIONS = setOf(
    "apk", "apks", "xapk", "aab", "dex", "jar", "exe", "msi", "bat", "cmd", "com", "scr", "ps1", "vbs", "js", "jse",
    "wsf", "hta", "lnk", "sh", "bash", "run", "bin", "so", "dll", "dylib", "app", "dmg", "pkg", "deb", "rpm", "iso", "html", "htm", "svg"
  )

  data class Room(val durationSec: Int, val endEpochSec: Long?)

  private val localEnds = java.util.concurrent.ConcurrentHashMap<String, Long>()
  private val closing = mutableSetOf<String>()
  private var ticker: Job? = null

  fun parse(description: String?): Room? {
    if (description == null || !description.startsWith(MARKER)) return null
    val fields = description.split(";").drop(1).mapNotNull {
      val kv = it.split("=", limit = 2)
      if (kv.size == 2) kv[0] to kv[1] else null
    }.toMap()
    val dur = fields["dur"]?.toIntOrNull() ?: return null
    return Room(dur, fields["end"]?.toLongOrNull())
  }

  private fun marker(r: Room): String = "$MARKER;dur=${r.durationSec}" + (r.endEpochSec?.let { ";end=$it" } ?: "")

  fun room(g: GroupInfo): Room? = parse(g.groupProfile.description)

  fun isRoom(cInfo: ChatInfo?): Boolean = cInfo is ChatInfo.Group && room(cInfo.groupInfo) != null

  private fun key(rhId: Long?, g: GroupInfo) = "${rhId ?: ""}#${g.groupId}"

  private fun isHost(g: GroupInfo) = g.membership.memberRole == GroupMemberRole.Owner

  private fun nowSec() = Clock.System.now().epochSeconds

  /** End of the room in epoch seconds, null while the guest has not joined. */
  fun endOf(rhId: Long?, g: GroupInfo): Long? = room(g)?.endEpochSec ?: localEnds[key(rhId, g)]

  fun fileAllowed(cInfo: ChatInfo?, fileName: String): Boolean {
    if (!isRoom(cInfo)) return true
    val ext = fileName.substringAfterLast('.', "").lowercase()
    return ext !in BLOCKED_FILE_EXTENSIONS
  }

  fun fileAllowedInCurrentChat(fileName: String): Boolean {
    val id = ChatModel.chatId.value ?: return true
    val chat = ChatModel.chats.value.firstOrNull { it.id == id } ?: return true
    val ok = fileAllowed(chat.chatInfo, fileName)
    if (!ok) AlertManager.shared.showAlertMsg(NAME, "Этот тип файла нельзя отправить в Чёрную комнату. Можно: текст, фото, картинки, документы.")
    return ok
  }

  val theme: ThemeModeOverride by lazy {
    ThemeModeOverride(
      mode = DefaultThemeMode.DARK,
      colors = ThemeColors(
        primary = "#ffc9ccd2",
        background = "#ff000000",
        surface = "#ff0b0b0c",
        title = "#ffe6e7ea",
        sentMessage = "#ff1a1b1e",
        sentQuote = "#ff26282c",
        receivedMessage = "#ff111214",
        receivedQuote = "#ff1f2023",
      ),
      wallpaper = ThemeWallpaper(background = "#ff000000")
    )
  }

  fun create(rhId: Long?, contact: Contact, durationSec: Int) {
    withBGApi {
      val prefs = GroupPreferences(
        timedMessages = TimedMessagesGroupPreference(GroupFeatureEnabled.ON, durationSec),
        directMessages = RoleGroupPreference(GroupFeatureEnabled.OFF),
        fullDelete = GroupPreference(GroupFeatureEnabled.ON),
        reactions = GroupPreference(GroupFeatureEnabled.ON),
        voice = RoleGroupPreference(GroupFeatureEnabled.OFF),
        files = RoleGroupPreference(GroupFeatureEnabled.ON),
        simplexLinks = RoleGroupPreference(GroupFeatureEnabled.OFF),
        history = GroupPreference(GroupFeatureEnabled.OFF),
      )
      val profile = GroupProfile(
        displayName = NAME,
        fullName = "",
        shortDescr = null,
        description = marker(Room(durationSec, null)),
        groupPreferences = prefs
      )
      val g = controller.apiNewGroup(rhId, contact.contactConnIncognito, profile)
      if (g == null) {
        AlertManager.shared.showAlertMsg(NAME, "Не удалось создать комнату.")
        return@withBGApi
      }
      withContext(Dispatchers.Main) { ChatModel.chatsContext.updateGroup(rhId, g) }
      val m = controller.apiAddMember(rhId, g.groupId, contact.contactId, GroupMemberRole.Member)
      if (m == null) {
        deleteLocally(rhId, g, notify = false)
        return@withBGApi
      }
      ensureTicker()
      withContext(Dispatchers.Main) { openGroupChat(rhId, g.groupId) }
    }
  }

  fun confirmEnd(rhId: Long?, g: GroupInfo) {
    AlertManager.shared.showAlertDialog(
      title = "Завершить комнату?",
      text = "Все сообщения и файлы комнаты будут удалены у обоих.",
      confirmText = "Завершить",
      destructive = true,
      onConfirm = { withBGApi { close(rhId, g) } }
    )
  }

  /** Called for every event from the core, before the regular handling. */
  fun onEvent(rhId: Long?, r: CR, isActiveUser: (UserLike) -> Boolean) {
    ensureTicker()
    when (r) {
      is CR.JoinedGroupMember -> if (isActiveUser(r.user)) later { onMemberConnected(rhId, r.groupInfo) }
      is CR.ConnectedToGroupMember -> if (isActiveUser(r.user)) later { onMemberConnected(rhId, r.groupInfo) }
      is CR.UserJoinedGroup -> if (isActiveUser(r.user)) later { onUserJoined(rhId, r.groupInfo) }
      is CR.LeftMember -> if (isActiveUser(r.user) && room(r.groupInfo) != null) later { close(rhId, r.groupInfo) }
      is CR.GroupDeleted -> if (isActiveUser(r.user) && room(r.groupInfo) != null) later { close(rhId, r.groupInfo) }
      else -> {}
    }
  }

  private fun later(action: suspend () -> Unit) {
    CoroutineScope(Dispatchers.Default).launch {
      // let the regular handler update the chat model first
      delay(500)
      try { action() } catch (e: Exception) { Log.e(TAG, "X017BlackRoom: ${e.stackTraceToString()}") }
    }
  }

  private suspend fun onMemberConnected(rhId: Long?, g: GroupInfo) {
    val r = room(g) ?: return
    val k = key(rhId, g)
    if (!isHost(g) || r.endEpochSec != null || localEnds[k] != null) return
    val end = nowSec() + r.durationSec
    if (localEnds.putIfAbsent(k, end) != null) return
    val updated = controller.apiUpdateGroup(rhId, g.groupId, g.groupProfile.copy(description = marker(r.copy(endEpochSec = end))), false)
    if (updated != null) withContext(Dispatchers.Main) { ChatModel.chatsContext.updateGroup(rhId, updated) }
  }

  private fun onUserJoined(rhId: Long?, g: GroupInfo) {
    val r = room(g) ?: return
    val k = key(rhId, g)
    if (r.endEpochSec == null && localEnds[k] == null) localEnds[k] = nowSec() + r.durationSec
  }

  private fun ensureTicker() {
    if (ticker?.isActive == true) return
    ticker = CoroutineScope(Dispatchers.Default).launch {
      while (isActive) {
        try { tick() } catch (e: Exception) { Log.e(TAG, "X017BlackRoom tick: ${e.message}") }
        delay(3000)
      }
    }
  }

  private suspend fun tick() {
    val rooms = withContext(Dispatchers.Main) {
      ChatModel.chats.value.mapNotNull { c ->
        val ci = c.chatInfo
        if (ci is ChatInfo.Group && room(ci.groupInfo) != null) c.remoteHostId to ci.groupInfo else null
      }
    }
    val now = nowSec()
    for ((rhId, g) in rooms) {
      val end = endOf(rhId, g)
      val expired = if (end != null) now >= end else now >= g.createdAt.epochSeconds + PENDING_TTL_SEC
      if (expired) close(rhId, g)
    }
  }

  suspend fun close(rhId: Long?, g: GroupInfo) {
    val k = key(rhId, g)
    synchronized(closing) { if (!closing.add(k)) return }
    try {
      if (isHost(g)) {
        deleteLocally(rhId, g, notify = true)
      } else {
        if (g.membership.memberCurrent) controller.apiLeaveGroup(rhId, g.groupId)
        deleteLocally(rhId, g, notify = false)
      }
      localEnds.remove(k)
    } finally {
      synchronized(closing) { closing.remove(k) }
    }
  }

  private suspend fun deleteLocally(rhId: Long?, g: GroupInfo, notify: Boolean) {
    val ok = controller.apiDeleteChat(rhId, ChatType.Group, g.groupId, ChatDeleteMode.Full(notify = notify))
    withContext(Dispatchers.Main) {
      if (ChatModel.chatId.value == g.id) ChatModel.chatId.value = null
      if (ok) ChatModel.chatsContext.removeChat(rhId, g.id)
    }
  }
}

private fun remainingText(sec: Long): String {
  val s = sec.coerceAtLeast(0)
  return "%d:%02d".format(s / 60, s % 60)
}

/** Room bar above the compose field: remaining time and «Завершить». */
@Composable
fun X017RoomBar(chatInfo: ChatInfo?, rhId: Long?) {
  if (chatInfo !is ChatInfo.Group) return
  val g = chatInfo.groupInfo
  if (X017BlackRoom.room(g) == null) return
  var now by remember { mutableStateOf(Clock.System.now().epochSeconds) }
  LaunchedEffect(g.groupId) {
    while (true) {
      now = Clock.System.now().epochSeconds
      delay(1000)
    }
  }
  val end = X017BlackRoom.endOf(rhId, g)
  val text = if (end == null) "${X017BlackRoom.NAME} · ждём собеседника" else "${X017BlackRoom.NAME} · осталось ${remainingText(end - now)}"
  Row(
    Modifier.fillMaxWidth().background(Color.Black).padding(horizontal = 12.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(text, Modifier.weight(1f), color = Color(0xFFC9CCD2), fontSize = 14.sp)
    TextButton({ X017BlackRoom.confirmEnd(rhId, g) }) {
      Text("Завершить", color = Color(0xFFE5534B), fontSize = 14.sp)
    }
  }
}

/** Entry in contact info: choose the room duration and send the invitation. */
@Composable
fun X017BlackRoomButton(rhId: Long?, contact: Contact, close: () -> Unit) {
  SettingsActionItem(
    painterResource(MR.images.ic_timer),
    X017BlackRoom.NAME,
    click = { showX017RoomDurations(rhId, contact, close) }
  )
}

private fun showX017RoomDurations(rhId: Long?, contact: Contact, close: () -> Unit) {
  AlertManager.shared.showAlertDialogButtonsColumn(
    title = X017BlackRoom.NAME,
    text = "Собеседник получит приглашение. Таймер пойдёт, когда войдёте оба. Потом всё в комнате удалится у обоих.",
    parseHtml = false
  ) {
    Column {
      X017BlackRoom.DURATIONS.forEach { d ->
        SectionItemView({
          AlertManager.shared.hideAlert()
          close()
          X017BlackRoom.create(rhId, contact, d)
        }) {
          Text("${d / 60} минут", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = MaterialTheme.colors.primary)
        }
      }
      SectionItemView({ AlertManager.shared.hideAlert() }) {
        Text(generalGetString(MR.strings.cancel_verb), Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = MaterialTheme.colors.primary)
      }
    }
  }
}
