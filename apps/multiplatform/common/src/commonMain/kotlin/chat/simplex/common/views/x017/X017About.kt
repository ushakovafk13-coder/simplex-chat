package chat.simplex.common.views.x017

import SectionBottomSpacer
import SectionDividerSpaced
import SectionTextFooter
import SectionView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import chat.simplex.common.platform.*
import chat.simplex.common.ui.theme.*
import chat.simplex.common.views.helpers.*
import chat.simplex.common.views.usersettings.AppVersionText
import chat.simplex.common.views.usersettings.SettingsActionItem
import chat.simplex.res.*
import dev.icerock.moko.resources.compose.painterResource

// ТЕНЬ hides SimpleX news, release notes, badges and crowdfunding
val X017_NO_SIMPLEX_PROMO = true

// AGPL v3, section 13: users of a modified version must be offered its source
const val X017_SOURCE_URL = "https://github.com/ushakovafk13-coder/simplex-chat/tree/x017"
const val X017_LICENSE_URL = "https://www.gnu.org/licenses/agpl-3.0.html"
const val X017_UPSTREAM_URL = "https://github.com/simplex-chat/simplex-chat"

@Composable
fun X017AboutView() {
  ColumnWithScrollBar {
    AppBarTitle("О ТЕНИ")
    Image(
      painter = painterResource(if (isInDarkTheme()) MR.images.logo_light else MR.images.logo),
      contentDescription = "ТЕНЬ",
      contentScale = ContentScale.FillWidth,
      modifier = Modifier.padding(horizontal = DEFAULT_PADDING * 3).padding(bottom = DEFAULT_PADDING).fillMaxWidth()
    )
    // ТЕНЬ: what it is for and the version; the source is given to its users on request (AGPL v3)
    SectionView {
      Column(Modifier.padding(horizontal = DEFAULT_PADDING, vertical = DEFAULT_PADDING_HALF)) {
        Text("Мессенджер для закрытого круга. Здесь нет номера телефона и почты: вас найдут только те, кого вы пригласили. Переписка зашифрована от телефона до телефона, сообщения исчезают.")
        Spacer(Modifier.height(8.dp))
        Row {
          Text("Версия: ", color = MaterialTheme.colors.secondary)
          AppVersionText()
        }
      }
    }
    SectionBottomSpacer()
  }
}
