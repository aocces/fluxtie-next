package com.huanchengfly.tieba.post.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle
import com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle
import com.huanchengfly.tieba.post.ui.widgets.compose.Dialog
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

private const val KEY_FIRST_LAUNCH_ACK = "first_launch_position_ack"

/**
 * 首次打开时的产品定位确认：必须勾选「我已了解」才能进入应用。
 * MiUIX 与 Prism 两套主题分别使用各自的设计语言容器与控件。
 * 挂在 Theme 根部，不依赖导航；偏好写入后不再出现。
 */
@Composable
fun FirstLaunchNoticeHost() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    var acknowledged by remember { mutableStateOf<Boolean?>(null) }
    var checked by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val seen = context.dataStore.data.first()[booleanPreferencesKey(KEY_FIRST_LAUNCH_ACK)] ?: false
        acknowledged = seen
    }

    val onConfirm: () -> Unit = {
        if (checked) {
            scope.launch {
                context.dataStore.edit { prefs ->
                    prefs[booleanPreferencesKey(KEY_FIRST_LAUNCH_ACK)] = true
                }
                withContext(Dispatchers.Main) { acknowledged = true }
            }
        }
    }

    if (acknowledged == null || acknowledged == true) return

    if (!isPrism) {
        // ---- MiUIX：原生 WindowDialog + MiUIX Checkbox / 主色 Button ----
        WindowDialog(
            show = true,
            title = "使用前须知",
            summary = "FluxTie Next 是第三方非官方贴吧客户端，由个人独立维护，与百度官方无关。",
            onDismissRequest = {},
            backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
            insideMargin = DpSize(24.dp, 22.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "界面与功能按个人偏好调整，重要数据请自行备份。",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { checked = !checked }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    top.yukonga.miuix.kmp.basic.Checkbox(
                        state = androidx.compose.ui.state.ToggleableState(checked),
                        onClick = { checked = !checked },
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "我已了解",
                        fontSize = 15.sp,
                        color = MiuixTheme.colorScheme.onBackground,
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                top.yukonga.miuix.kmp.basic.Button(
                    onClick = onConfirm,
                    enabled = checked,
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 46.dp,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(
                        text = "进入应用",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    } else {
        // ---- Prism：Prism 纸面卡片 + 26dp 圆角 + Prism 种子色控件 ----
        val dialogState = rememberDialogState().apply { show = true }
        Dialog(
            dialogState = dialogState,
            cancelable = false,
            cancelableOnTouchOutside = false,
            title = null,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
            ) {
                Text(
                    text = "欢迎使用 FluxTie Next",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ExtendedTheme.colors.text,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "第三方非官方贴吧客户端，个人独立维护。功能按个人偏好定制，重要数据请自行备份。",
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = ExtendedTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ExtendedTheme.colors.chip)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { checked = !checked }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ExtendedTheme.colors.primary,
                            checkmarkColor = ExtendedTheme.colors.onPrimary,
                        ),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "我已了解",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = ExtendedTheme.colors.text,
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (checked) ExtendedTheme.colors.primary
                            else ExtendedTheme.colors.text.copy(alpha = 0.15f)
                        )
                        .clickable(
                            enabled = checked,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onConfirm,
                        )
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "进入应用",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (checked) ExtendedTheme.colors.onPrimary else ExtendedTheme.colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
