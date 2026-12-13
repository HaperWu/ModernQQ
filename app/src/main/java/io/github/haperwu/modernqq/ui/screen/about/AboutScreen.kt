package io.github.haperwu.modernqq.ui.screen.about

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import io.github.haperwu.modernqq.ui.navigation3.Route
import io.github.haperwu.modernqq.ui.viewmodel.SettingsViewModel
import io.github.haperwu.modernqq.ui.viewmodel.uiModeFromIndex

@Composable
fun AboutScreen() {
    val navigator = LocalNavigator.current
    // 独立 App（没有注入 QQ）时「关于」就是首页，没有上一级可返回；注入形态下它仍是「我的」的下级页。
    val standalone = AppDataSources.chatSource == null
    val onBack: (() -> Unit)? = if (standalone) null else ({ navigator.pop() })

    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var styleDialogVisible by remember { mutableStateOf(false) }
    val styleLabel = if (uiState.uiMode == UiMode.Material.value) "Material" else "Miuix"

    when (LocalUiMode.current) {
        UiMode.Miuix -> AboutMiuix(
            onBack = onBack,
            onOpenSamples = { navigator.push(Route.Samples) },
            onOpenUiStyle = { styleDialogVisible = true },
            uiStyleLabel = styleLabel,
        )

        UiMode.Material -> AboutMaterial(
            onBack = onBack,
            onOpenSamples = { navigator.push(Route.Samples) },
            onOpenUiStyle = { styleDialogVisible = true },
            uiStyleLabel = styleLabel,
        )
    }

    if (styleDialogVisible) {
        UiStyleDialog(
            selected = uiState.uiMode,
            onDismiss = { styleDialogVisible = false },
            onPick = { index ->
                viewModel.setUiMode(uiModeFromIndex(index))
                styleDialogVisible = false
            },
        )
    }
}

/** 关于页里的「界面风格」弹层：只有 Material / Miuix 两项，选中即生效。 */
@Composable
private fun UiStyleDialog(
    selected: String,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit,
) {
    val options = listOf("Miuix", "Material")
    val selectedIndex = if (selected == UiMode.Material.value) 1 else 0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("界面风格") },
        text = {
            Column {
                options.forEachIndexed { index, label ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(index) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = index == selectedIndex, onClick = { onPick(index) })
                        Text(text = label, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}
