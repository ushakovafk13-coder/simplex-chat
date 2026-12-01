package chat.simplex.common.views.x017

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chat.simplex.common.platform.*
import chat.simplex.common.ui.theme.*
import chat.simplex.common.views.helpers.*
import chat.simplex.common.views.newchat.*
import chat.simplex.res.*
import dev.icerock.moko.resources.compose.painterResource

// ТЕНЬ (X 0.17), design «Стекло»: graphite ground with soft light patches, translucent panels,
// a floating bar with a large «+» to invite. The patches are drawn as soft radial gradients,
// not a live blur, so weak phones do not slow down.

val X017GlassFill = Color(0x14FFFFFF)
val X017GlassEdge = Color(0x24FFFFFF)
val X017GlassStrong = Color(0xFFF3F4F6)
val X017GlassOnStrong = Color(0xFF16171B)
private val X017GlassGround = Color(0xFF16171B)
private val X017GlassMute = Color(0xFFA5A9B2)
private val X017GlassShape = RoundedCornerShape(22.dp)

@Composable
fun X017GlassBackground(modifier: Modifier = Modifier) {
  Canvas(modifier.fillMaxSize().background(X017GlassGround)) {
    val w = size.width
    val h = size.height
    fun patch(color: Color, cx: Float, cy: Float, r: Float) =
      drawCircle(Brush.radialGradient(listOf(color, Color.Transparent), Offset(cx, cy), r), r, Offset(cx, cy))
    patch(Color(0x995D6573), w * 0.1f, h * 0.24f, w * 0.75f)
    patch(Color(0x8C3F4A5D), w * 0.95f, h * 0.58f, w * 0.7f)
    patch(Color(0x804D4A55), w * 0.4f, h * 1.0f, w * 0.65f)
  }
}

fun Modifier.x017Glass(shape: Shape = X017GlassShape): Modifier =
  this.clip(shape).background(X017GlassFill, shape).border(1.dp, X017GlassEdge, shape)

@Composable
fun BoxScope.X017GlassNav(stopped: Boolean, onChats: () -> Unit, onInvite: () -> Unit, onSettings: () -> Unit) {
  Row(
    Modifier
      .align(Alignment.BottomCenter)
      .navigationBarsPadding()
      .padding(bottom = 14.dp)
      .x017Glass(RoundedCornerShape(32.dp))
      .background(Color(0xB32A2C31))
      .padding(6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    X017NavButton(painterResource(MR.images.ic_chat), "Чаты", selected = true, onChats)
    Box(
      Modifier
        .size(54.dp)
        .clip(CircleShape)
        .background(if (stopped) MaterialTheme.colors.secondary else X017GlassStrong)
        .clickable(enabled = !stopped, onClick = onInvite),
      contentAlignment = Alignment.Center
    ) {
      Icon(painterResource(MR.images.ic_add), "Пригласить", Modifier.size(26.dp), tint = X017GlassOnStrong)
    }
    Box(
      Modifier
        .size(46.dp)
        .clip(CircleShape)
        .background(Color.Black)
        .border(1.dp, Color(0x55FFFFFF), CircleShape)
        .clickable(enabled = !stopped) { x017ShowRoomPicker() },
      contentAlignment = Alignment.Center
    ) {
      Icon(painterResource(MR.images.ic_lock), X017BlackRoom.NAME, Modifier.size(20.dp), tint = Color.White)
    }
    X017NavButton(painterResource(MR.images.ic_settings), "Настройки", selected = false, onSettings)
  }
}

@Composable
private fun X017NavButton(icon: Painter, label: String, selected: Boolean, onClick: () -> Unit) {
  Box(
    Modifier
      .size(width = 52.dp, height = 44.dp)
      .clip(RoundedCornerShape(22.dp))
      .background(if (selected) Color(0x1CFFFFFF) else Color.Transparent)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Icon(icon, label, Modifier.size(22.dp), tint = if (selected) Color.White else X017GlassMute)
  }
}

/** Space under the last chat so the floating bar does not cover it. */
val X017_GLASS_NAV_SPACE = 84.dp

internal val x017CloseAll = { ModalManager.start.closeModals() }

private fun x017ShowInvite(closeAll: () -> Unit = x017CloseAll) {
  ModalManager.start.showModalCloseable { _ ->
    NewChatView(chatModel.currentRemoteHost.value, NewChatOption.INVITE, close = closeAll)
  }
}

private fun x017ShowConnect(scan: Boolean, closeAll: () -> Unit = x017CloseAll) {
  ModalManager.start.showModalCloseable { _ ->
    NewChatView(chatModel.currentRemoteHost.value, NewChatOption.CONNECT, showQRCodeScanner = scan && appPlatform.isAndroid, close = closeAll)
  }
}

private fun x017ShowCreateGroup(closeAll: () -> Unit = x017CloseAll) {
  ModalManager.start.showCustomModal { close -> AddGroupView(chatModel, chatModel.currentRemoteHost.value, close, closeAll) }
}

/** «Пригласить»: the ways to add a contact, opened by «+». Invitations are one-time, as in SimpleX. */
@Composable
fun X017InviteView(close: () -> Unit) {
  val closeAll = x017CloseAll
  Box(Modifier.fillMaxSize()) {
    X017GlassBackground()
    ColumnWithScrollBar(Modifier.fillMaxSize()) {
      AppBarTitle("Пригласить", withPadding = true)
      Text(
        "Ссылка и QR-код работают один раз, для одного человека.",
        Modifier.padding(horizontal = DEFAULT_PADDING, vertical = 4.dp),
        color = X017GlassMute,
        fontSize = 14.sp
      )
      Spacer(Modifier.height(12.dp))
      Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        X017Tile(painterResource(MR.images.ic_qr_code), "Показать QR-код", "Собеседник сканирует с экрана", primary = true, Modifier.weight(1f)) { x017ShowInvite(closeAll) }
        X017Tile(painterResource(MR.images.ic_share), "Отправить ссылку", "Одноразовая, для одного человека", primary = false, Modifier.weight(1f)) { x017ShowInvite(closeAll) }
      }
      Spacer(Modifier.height(10.dp))
      Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        X017Tile(painterResource(MR.images.ic_qr_code_scanner), "Сканировать QR-код", "Наведите камеру на чужой код", primary = false, Modifier.weight(1f)) { x017ShowConnect(scan = true, closeAll) }
        X017Tile(painterResource(MR.images.ic_content_paste), "Вставить ссылку", "Если ссылку прислали вам", primary = false, Modifier.weight(1f)) { x017ShowConnect(scan = false, closeAll) }
      }
      Spacer(Modifier.height(10.dp))
      Row(
        Modifier
          .padding(horizontal = 14.dp)
          .fillMaxWidth()
          .x017Glass()
          .clickable { x017ShowCreateGroup(closeAll) }
          .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(painterResource(MR.images.ic_group), null, Modifier.size(22.dp), tint = X017GlassMute)
        Spacer(Modifier.width(12.dp))
        Text("Создать группу", Modifier.weight(1f), color = Color.White, fontSize = 16.sp)
        Icon(painterResource(MR.images.ic_chevron_right), null, Modifier.size(20.dp), tint = X017GlassMute)
      }
      Spacer(Modifier.height(DEFAULT_PADDING))
    }
  }
}

@Composable
private fun X017Tile(icon: Painter, title: String, hint: String, primary: Boolean, modifier: Modifier, onClick: () -> Unit) {
  val ink = if (primary) X017GlassOnStrong else Color.White
  Column(
    modifier
      .heightIn(min = 150.dp)
      .then(if (primary) Modifier.clip(X017GlassShape).background(X017GlassStrong) else Modifier.x017Glass())
      .clickable(onClick = onClick)
      .padding(16.dp),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Icon(icon, null, Modifier.size(26.dp), tint = ink)
    Column {
      Text(title, color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp)
      Spacer(Modifier.height(4.dp))
      Text(hint, color = if (primary) Color(0xFF5F636B) else X017GlassMute, fontSize = 13.sp, lineHeight = 16.sp)
    }
  }
}

/** What a new user sees after the splash while there is nobody to talk to yet. */
@Composable
fun BoxScope.X017EmptyChats(closeAll: () -> Unit = x017CloseAll) {
  Column(
    Modifier.align(Alignment.Center).padding(horizontal = 28.dp).widthIn(max = 420.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Canvas(Modifier.size(120.dp)) {
      val c = center
      val r = size.minDimension / 2
      drawCircle(Color.White.copy(alpha = 0.12f), r * 0.95f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
      drawCircle(Color.White.copy(alpha = 0.22f), r * 0.68f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
      drawCircle(Color.White.copy(alpha = 0.4f), r * 0.42f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
      drawCircle(Color.White.copy(alpha = 0.85f), r * 0.16f, c)
    }
    Spacer(Modifier.height(14.dp))
    Text("Пока никого нет", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    Text(
      "В ТЕНИ общаются только по приглашению. Покажите свой QR-код рядом или отправьте одноразовую ссылку.",
      color = X017GlassMute, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 19.sp
    )
    Spacer(Modifier.height(20.dp))
    X017WideButton(painterResource(MR.images.ic_qr_code), "Показать мой QR-код", primary = true) { x017ShowInvite(closeAll) }
    Spacer(Modifier.height(10.dp))
    X017WideButton(painterResource(MR.images.ic_qr_code_scanner), "Сканировать код", primary = false) { x017ShowConnect(scan = true, closeAll) }
    Spacer(Modifier.height(4.dp))
    Row(
      Modifier.clip(RoundedCornerShape(16.dp)).clickable { x017ShowInvite(closeAll) }.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(painterResource(MR.images.ic_link), null, Modifier.size(18.dp), tint = X017GlassMute)
      Spacer(Modifier.width(6.dp))
      Text("Отправить ссылку", color = X017GlassMute, fontSize = 15.sp)
    }
  }
}

@Composable
private fun X017WideButton(icon: Painter, text: String, primary: Boolean, onClick: () -> Unit) {
  val ink = if (primary) X017GlassOnStrong else Color.White
  Row(
    Modifier
      .fillMaxWidth()
      .height(52.dp)
      .then(if (primary) Modifier.clip(X017GlassShape).background(X017GlassStrong) else Modifier.x017Glass())
      .clickable(onClick = onClick),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(icon, null, Modifier.size(20.dp), tint = ink)
    Spacer(Modifier.width(8.dp))
    Text(text, color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
  }
}

/** Contact card: the Black Room is a black block with the room lengths as chips. */
@Composable
fun X017BlackRoomCard(rhId: Long?, contact: chat.simplex.common.model.Contact, close: () -> Unit) {
  Column(
    Modifier
      .padding(horizontal = DEFAULT_PADDING)
      .fillMaxWidth()
      .clip(X017GlassShape)
      .background(Color.Black)
      .border(1.dp, X017GlassEdge, X017GlassShape)
      .padding(16.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(painterResource(MR.images.ic_timer), null, Modifier.size(20.dp), tint = Color.White)
      Spacer(Modifier.width(8.dp))
      Text(X017BlackRoom.NAME, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
    Spacer(Modifier.height(6.dp))
    Text(
      "Собеседник получит приглашение. Таймер пойдёт, когда войдёте оба. Потом всё в комнате удалится у обоих.",
      color = X017GlassMute, fontSize = 13.sp, lineHeight = 18.sp
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      X017BlackRoom.DURATIONS.forEach { d ->
        Box(
          Modifier
            .weight(1f)
            .height(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x1FFFFFFF))
            .clickable {
              close()
              X017BlackRoom.create(rhId, contact, d)
            },
          contentAlignment = Alignment.Center
        ) {
          Text("${d / 60} мин", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
      }
    }
  }
}

/** Settings: the profile in a glass card, with the invite QR one tap away. */
@Composable
fun X017ProfileCard() {
  val user = chatModel.currentUser.value ?: return
  Row(
    Modifier
      .padding(horizontal = DEFAULT_PADDING, vertical = 8.dp)
      .fillMaxWidth()
      .x017Glass()
      .clickable { ModalManager.start.showCustomModal { close -> chat.simplex.common.views.usersettings.UserProfileView(chatModel, close) } }
      .padding(14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    ProfileImage(52.dp, user.image)
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f)) {
      Text(user.displayName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
      Text("Имя и фото", color = X017GlassMute, fontSize = 13.sp, maxLines = 1)
    }
    Box(
      Modifier
        .size(44.dp)
        .clip(CircleShape)
        .background(X017GlassStrong)
        .clickable { x017ShowInvite() },
      contentAlignment = Alignment.Center
    ) {
      Icon(painterResource(MR.images.ic_qr_code), "Мой QR-код", Modifier.size(22.dp), tint = X017GlassOnStrong)
    }
  }
}

/** Chat list «Тишина»: the search field opens from the loupe in the toolbar. */
val x017SearchOpen = androidx.compose.runtime.mutableStateOf(false)

private fun x017ShowRoomPicker() {
  ModalManager.start.showCustomModal { close -> X017RoomPicker(close) }
}

/** Black Room from the main screen: who and for how long, then the invitation. */
@Composable
private fun X017RoomPicker(close: () -> Unit) {
  val contacts = chatModel.chats.value.mapNotNull { (it.chatInfo as? chat.simplex.common.model.ChatInfo.Direct)?.contact }
    .filter { it.ready && it.active && !it.chatDeleted }
  val selected = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(contacts.firstOrNull()?.contactId) }
  val duration = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(X017BlackRoom.DURATIONS[1]) }
  val contact = contacts.firstOrNull { it.contactId == selected.value }
  Column(Modifier.fillMaxSize().background(Color.Black).systemBarsPadding().padding(horizontal = 20.dp)) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
      Text(X017BlackRoom.NAME, Modifier.weight(1f), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
      Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClick = close), contentAlignment = Alignment.Center) {
        Icon(painterResource(MR.images.ic_close), "Закрыть", Modifier.size(22.dp), tint = Color.White)
      }
    }
    Text(
      "Собеседник получит приглашение. Таймер пойдёт, когда войдёте оба. Потом всё в комнате удалится у обоих.",
      color = X017GlassMute, fontSize = 14.sp, lineHeight = 19.sp
    )
    Spacer(Modifier.height(18.dp))
    Text("С кем", color = X017GlassMute, fontSize = 13.sp)
    Spacer(Modifier.height(6.dp))
    if (contacts.isEmpty()) {
      Text("Пока не с кем: сначала пригласите человека через «+».", Modifier.weight(1f), color = Color.White, fontSize = 15.sp)
    } else {
      androidx.compose.foundation.lazy.LazyColumn(Modifier.weight(1f)) {
        items(contacts.size) { i ->
          val c = contacts[i]
          val on = c.contactId == selected.value
          Row(
            Modifier
              .fillMaxWidth()
              .padding(vertical = 2.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(if (on) Color(0x1FFFFFFF) else Color.Transparent)
              .clickable { selected.value = c.contactId }
              .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            ProfileImage(40.dp, c.image)
            Spacer(Modifier.width(12.dp))
            Text(c.chatViewName, Modifier.weight(1f), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            if (on) Icon(painterResource(MR.images.ic_check), null, Modifier.size(20.dp), tint = Color.White)
          }
        }
      }
    }
    Spacer(Modifier.height(12.dp))
    Text("На сколько", color = X017GlassMute, fontSize = 13.sp)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      X017BlackRoom.DURATIONS.forEach { d ->
        val on = d == duration.value
        Box(
          Modifier
            .weight(1f)
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (on) X017GlassStrong else Color(0x1FFFFFFF))
            .clickable { duration.value = d },
          contentAlignment = Alignment.Center
        ) {
          Text("${d / 60} мин", color = if (on) X017GlassOnStrong else Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
      }
    }
    Spacer(Modifier.height(14.dp))
    Box(
      Modifier
        .fillMaxWidth()
        .height(52.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(if (contact != null) X017GlassStrong else Color(0x1FFFFFFF))
        .clickable(enabled = contact != null) {
          if (contact != null) {
            close()
            X017BlackRoom.create(chatModel.remoteHostId(), contact, duration.value)
          }
        },
      contentAlignment = Alignment.Center
    ) {
      Text(
        if (contact != null) "Пригласить: ${contact.chatViewName}" else "Выберите собеседника",
        color = if (contact != null) X017GlassOnStrong else X017GlassMute, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1
      )
    }
    Spacer(Modifier.height(16.dp))
  }
}
