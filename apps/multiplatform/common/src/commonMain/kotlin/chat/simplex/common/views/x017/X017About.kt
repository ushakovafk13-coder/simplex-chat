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
  val uriHandler = LocalUriHandler.current
  ColumnWithScrollBar {
    AppBarTitle("О ТЕНИ")
    Image(
      painter = painterResource(if (isInDarkTheme()) MR.images.logo_light else MR.images.logo),
      contentDescription = "ТЕНЬ",
      contentScale = ContentScale.FillWidth,
      modifier = Modifier.padding(horizontal = DEFAULT_PADDING * 3).padding(bottom = DEFAULT_PADDING).fillMaxWidth()
    )
    SectionView {
      Column(Modifier.padding(horizontal = DEFAULT_PADDING, vertical = DEFAULT_PADDING_HALF)) {
        Text("Приватный мессенджер для своих. Без номеров телефонов и без постоянных идентификаторов.")
        Spacer(Modifier.height(8.dp))
        Row {
          Text("Версия: ", color = MaterialTheme.colors.secondary)
          AppVersionText()
        }
      }
    }
    SectionDividerSpaced()
    SectionView("Лицензия") {
      SettingsActionItem(painterResource(MR.images.ic_code), "Исходный код ТЕНИ", { uriHandler.openUriCatching(X017_SOURCE_URL) }, textColor = MaterialTheme.colors.primary)
      SettingsActionItem(painterResource(MR.images.ic_info), "Лицензия GNU AGPL v3", { uriHandler.openUriCatching(X017_LICENSE_URL) }, textColor = MaterialTheme.colors.primary)
      SettingsActionItem(painterResource(MR.images.ic_info), "Исходный код SimpleX Chat", { uriHandler.openUriCatching(X017_UPSTREAM_URL) }, textColor = MaterialTheme.colors.primary)
    }
    SectionTextFooter(
      "ТЕНЬ основана на открытом коде SimpleX Chat (© SimpleX Chat Ltd. и участники) и распространяется по лицензии GNU AGPL v3. " +
        "Вы вправе получить исходный код этой версии, изменять и распространять его на условиях той же лицензии."
    )
    SectionBottomSpacer()
  }
}
