package com.iamcanincan.opticon.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iamcanincan.opticon.R
import com.iamcanincan.opticon.ui.GroupGap
import com.iamcanincan.opticon.ui.OpticonCard
import com.iamcanincan.opticon.ui.ScreenList
import com.iamcanincan.opticon.ui.ScreenNote
import com.iamcanincan.opticon.ui.groupRowShape
import com.iamcanincan.opticon.ui.timeHm
import java.text.NumberFormat

/**
 * 「统计」页：**三个数字**，只回答一个问题 —— 它到底在这台机器上干没干活。
 *
 * 2026-11-16 主人问「统计页有用吗」之后收敛成这一层：饼图、占比、按来源拆分、耗时账、
 * 明细导出全部下线（`Stats.timing/event`、`StatsStore.savePerf/appendEvents/exportEvents`
 * 两端一起删）。理由很简单：**那些读数不改变任何决定** —— 占比是拿自己的数算自己，
 * 明细我诊断时用的是 logcat 与 dump。留着的这一格反过来真的有用：某个功能一直是 0，
 * 就说明它的作用域没勾、或进程没重启，那是唯一能在界面上自证"没生效"的地方。
 *
 * 数据仍由宿主每 20 次计数广播一次，页面订阅 `StatsStore.revision` 自己更新。
 */
@Composable
fun StatsScreen() {
  val context = LocalContext.current
  val rev = StatsStore.revision.intValue
  val (snapshot, at) = remember(rev) { StatsStore.load(context) }
  val byFeature = remember(snapshot) { totalsByFeature(snapshot) }
  val numberFormat = NumberFormat.getIntegerInstance()

  ScreenList {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(GroupGap)) {
        FEATURES.forEachIndexed { index, (key, labelRes) ->
          OpticonCard(shape = groupRowShape(index, FEATURES.size), padding = 0.dp) {
            CountRow(
              label = stringResource(labelRes),
              count = numberFormat.format(byFeature[key] ?: 0),
            )
          }
        }
      }
    }

    item {
      ScreenNote(
        if (at == 0L || byFeature.values.none { it > 0 }) stringResource(R.string.stats_empty_body)
        else stringResource(R.string.stats_at, timeHm(at)),
      )
    }
  }
}

private val FEATURES = listOf(
  "自适应" to R.string.tab_crop,
  "动态取色" to R.string.tab_mono,
  "单色通知" to R.string.tab_notify,
)

@Composable
private fun CountRow(label: String, count: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = stringResource(R.string.stats_count, count),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.primary,
    )
  }
}

/**
 * `桌面/自适应=1200;系统界面/通知/被补=12` → 每个功能的总次数。
 *
 * 键的第二段才是功能名（第一段是进程，第三段是分支明细）—— 进程必须留着分桶，
 * 否则同一个功能在桌面与系统界面各数一遍会被合并成"两倍"。
 */
private fun totalsByFeature(snapshot: String?): Map<String, Int> {
  if (snapshot.isNullOrBlank()) return emptyMap()
  val out = HashMap<String, Int>()
  for (part in snapshot.split(';')) {
    val eq = part.lastIndexOf('=')
    if (eq <= 0) continue
    val n = part.substring(eq + 1).toIntOrNull() ?: continue
    val key = part.substring(0, eq)
    val branch = key.substringAfter('/', key)
    val feature = when (val raw = branch.substringBefore('/')) {
      "单色" -> "动态取色"
      "通知" -> "单色通知"
      else -> raw
    }
    out[feature] = (out[feature] ?: 0) + n
  }
  return out
}
