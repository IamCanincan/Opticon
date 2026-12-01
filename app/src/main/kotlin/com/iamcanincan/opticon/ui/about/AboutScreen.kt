package com.iamcanincan.opticon.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iamcanincan.opticon.BuildConfig
import com.iamcanincan.opticon.R
import com.iamcanincan.opticon.ui.ButtonGap
import com.iamcanincan.opticon.ui.GroupGap
import com.iamcanincan.opticon.ui.GroupTitle
import com.iamcanincan.opticon.ui.IconTile
import com.iamcanincan.opticon.ui.NoteList
import com.iamcanincan.opticon.ui.OpticonCard
import com.iamcanincan.opticon.ui.OpticonMark
import com.iamcanincan.opticon.ui.RepoUrl
import com.iamcanincan.opticon.ui.ScreenList
import com.iamcanincan.opticon.ui.groupRowShape
import com.iamcanincan.opticon.ui.openExternalUrl
import com.iamcanincan.opticon.update.UpdateChecker

/**
 * 二级页「关于」：版本 + 功能范围 + 检查更新 + 隐私。从「设置」页那一行点进来。
 *
 * ⚠ 更新状态与检查动作都由外壳传进来（见 [UpdateState] 上的说明）—— 这页会被销毁。
 *   [onNotify] 同理：Snackbar 的作用域在外壳，这页只负责在跳转失败时把话递上去。
 */
@Composable
internal fun AboutScreen(state: UpdateState, onCheck: () -> Unit, onNotify: (String) -> Unit) {
  val uriHandler = LocalUriHandler.current
  val openFailed = stringResource(R.string.open_link_failed)
  // ⚠ 跳转一律走共享的 [openExternalUrl]：Compose 的 `openUri` 在没有浏览器的设备上会抛
  //   `IllegalArgumentException`（理由见那个函数的说明）—— 直接调就是崩应用。
  val open: (String) -> Unit = { url ->
    if (!openExternalUrl(uriHandler, url)) onNotify(openFailed)
  }
  ScreenList {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(GroupGap)) {
        AboutCard(onOpen = open, shape = groupRowShape(0, 2))
        UpdateCard(state, onCheck, onOpenPage = open, shape = groupRowShape(1, 2))
      }
    }
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GroupTitle(stringResource(R.string.section_range))
        NoteList(listOf(R.string.range_crop, R.string.range_mono, R.string.range_notify, R.string.range_scope))
      }
    }
    item { PrivacyCard() }
  }
}



/**
 * 隐私说明。
 *
 * 写进界面而不只写在 README 里：用户判断一个 Xposed 模块能不能装，
 * 最关心的就是它联不联网、有没有上报。这句话放在「关于」页比藏在文档里有用。
 */
@Composable
private fun PrivacyCard() {
  val scheme = MaterialTheme.colorScheme
  OpticonCard {
    Row(verticalAlignment = Alignment.Top) {
      IconTile(
        icon = Icons.Default.Lock,
        // 中性底板：琥珀（tertiary）留给"要动手、有代价"的运维操作，
        // 隐私说明是纯信息，不该抢那个颜色（同一套语言见「功能」页的图标方块）。
        containerColor = scheme.surfaceContainerHighest,
        contentColor = scheme.onSurfaceVariant,
      )
      Spacer(Modifier.width(14.dp))
      Column {
        Text(
          text = stringResource(R.string.privacy_title),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(5.dp))
        Text(
          text = stringResource(R.string.privacy_body),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

/**
 * 关于：身份（图标 + App 名 + 版本）和 GitHub 入口。
 *
 * ⚠ **App 名必须写在这里**：这一页是二级页，顶栏标题是「关于」、品牌标记也被返回箭头让位，
 *   整页没有一处会说出应用叫什么。以前那句"顶栏已经有它了"对二级页不成立。
 *
 * ⚠ [onOpen] 由页面传进来（内部走 [openExternalUrl]），不在这里直接拿 `LocalUriHandler`：
 *   失败要能弹提示，而这页自己没有 Snackbar 的作用域（那是外壳的）。
 */
@Composable
private fun AboutCard(onOpen: (String) -> Unit, shape: Shape) {
  OpticonCard(shape = shape) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OpticonMark(size = 48.dp)
        Column {
          Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
          Text(
            text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      FilledTonalButton(
        onClick = { onOpen(RepoUrl) },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.OpenInNew,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.action_open_repo))
      }
    }
  }
}

/**
 * 检查更新的状态机。
 *
 * ⚠ 状态和发起检查的那次 launch 都**归外壳（`OpticonApp`）持有**，不在这里 ——
 * 这页是盖在 Pager 上的二级页，切走 / 返回就离开组合，`remember` 会被清掉、
 * `rememberCoroutineScope` 会被取消。放在这里的后果是：切一下页结论就没了，
 * 而且后台那条 HttpURLConnection 的协程被取消后并不会中断，IO 线程照旧白等最长约 40 秒。
 */
internal sealed interface UpdateState {
  data object Idle : UpdateState

  data object Checking : UpdateState

  data class Done(val message: String, val url: String? = null, val ok: Boolean = true) :
    UpdateState
}


internal fun UpdateChecker.Result.toState(ctx: android.content.Context, current: String): UpdateState =
  when (this) {
    is UpdateChecker.Result.Newer ->
      UpdateState.Done(ctx.getString(R.string.update_result_newer, version, current), url)
    is UpdateChecker.Result.UpToDate ->
      if (version == current) UpdateState.Done(ctx.getString(R.string.update_result_uptodate, current))
      else UpdateState.Done(ctx.getString(R.string.update_result_uptodate_ahead, current, version))

    // 仓库还没发过 Release：正常状态，不是故障，所以 ok=true（走中性配色）
    UpdateChecker.Result.NoRelease ->
      UpdateState.Done(ctx.getString(R.string.update_result_no_release))

    is UpdateChecker.Result.Failed ->
      UpdateState.Done(ctx.getString(R.string.update_result_failed, reason), ok = false)
  }


/**
 * 更新卡片。
 *
 * 结果做成**常驻**的一块 chip，而不是一闪而过的 Snackbar —— 用户点完要是走神了，
 * 回头还能看见结论；失败时也能分清是没网、被限流还是仓库没发过 Release。
 */
@Composable
private fun UpdateCard(
  state: UpdateState,
  onCheck: () -> Unit,
  onOpenPage: (String) -> Unit,
  shape: Shape,
) {
  OpticonCard(shape = shape) {
    Column {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconTile(
          icon = Icons.Default.Update,
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        )
        Spacer(modifier = Modifier.width(14.dp))
        // 当前版本已由上面的品牌卡展示，这里不再重复一行。
        Text(
          text = stringResource(R.string.update_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.update_disclaimer),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      val done = state as? UpdateState.Done
      if (done != null) {
        Spacer(modifier = Modifier.height(12.dp))
        ResultChip(done)
      }

      Spacer(modifier = Modifier.height(16.dp))
      val url = done?.url
      Column(verticalArrangement = Arrangement.spacedBy(ButtonGap)) {
        val checking = state is UpdateState.Checking
        Button(
          onClick = onCheck,
          enabled = !checking,
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
          shape = if (url == null) MaterialTheme.shapes.large else groupRowShape(0, 2),
        ) {
          if (checking) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = LocalContentColor.current,
            )
            Spacer(modifier = Modifier.width(8.dp))
          }
          Text(
            text =
              if (checking) stringResource(R.string.update_checking)
              else stringResource(R.string.update_title)
          )
        }
        if (url != null) {
          FilledTonalButton(
            onClick = { onOpenPage(url) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = groupRowShape(1, 2),
          ) {
            Text(text = stringResource(R.string.update_go_download))
          }
        }
      }
    }
  }
}


/** 检查结果：成功走 secondaryContainer，失败走 errorContainer，一眼能分清 */
@Composable
private fun ResultChip(done: UpdateState.Done) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color =
      if (done.ok) MaterialTheme.colorScheme.secondaryContainer
      else MaterialTheme.colorScheme.errorContainer,
    contentColor =
      if (done.ok) MaterialTheme.colorScheme.onSecondaryContainer
      else MaterialTheme.colorScheme.onErrorContainer,
  ) {
    Text(
      text = done.message,
      style = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
    )
  }
}
