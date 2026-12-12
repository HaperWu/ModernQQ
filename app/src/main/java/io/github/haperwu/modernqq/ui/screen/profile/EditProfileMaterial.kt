package io.github.haperwu.modernqq.ui.screen.profile

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.repository.ChatRepository
import io.github.haperwu.modernqq.data.repository.SelfAvatar
import io.github.haperwu.modernqq.data.source.AppDataSources
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.haperwu.modernqq.ui.component.material.ExpressiveScaffold
import io.github.haperwu.modernqq.ui.component.material.SegmentedColumn
import io.github.haperwu.modernqq.ui.component.material.SegmentedDropdownItem
import io.github.haperwu.modernqq.ui.component.material.SegmentedListItem
import io.github.haperwu.modernqq.ui.component.material.SegmentedTextField
import io.github.haperwu.modernqq.ui.component.material.TonalCard
import io.github.haperwu.modernqq.ui.component.material.TopBarBackButton
import io.github.haperwu.modernqq.ui.component.material.expressiveTopAppBarColors
import io.github.haperwu.modernqq.data.repository.EditProfileExtras

/**
 * 「编辑资料」页（Material 3 Expressive 风格）。
 * 昵称 / 个性签名 / 性别 / 生日 / 地区均为本地状态，仅用于示例展示。
 */
@Composable
internal fun EditProfileMaterial(onBack: () -> Unit) {
    val context = LocalContext.current
    val profile = ChatRepository.profile
    val comingSoon = stringResource(R.string.feature_coming_soon)
    val savedMessage = stringResource(R.string.edit_profile_saved)
    val doneLabel = stringResource(R.string.done)
    val nicknameLabel = stringResource(R.string.edit_profile_nickname)
    val signatureLabel = stringResource(R.string.edit_profile_signature)
    val genderItems = listOf(
        stringResource(R.string.gender_male),
        stringResource(R.string.gender_female),
        stringResource(R.string.gender_secret),
    )

    // 生日 / 地区：宿主没有读写接口，先做本地字段（EditProfileExtras，prefs 持久化）。
    val extras by io.github.haperwu.modernqq.data.repository.EditProfileExtras.flow
        .collectAsStateWithLifecycle()
    val unsetLabel = stringResource(R.string.edit_profile_unset)
    val birthdayText = extras.birthday.ifBlank { unsetLabel }
    val regionText = extras.region.ifBlank { unsetLabel }
    var showBirthdayPicker by remember { mutableStateOf(false) }
    var showRegionPicker by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        io.github.haperwu.modernqq.data.repository.EditProfileExtras.ensureLoaded(context)
    }

    var nickname by remember { mutableStateOf(profile.name) }
    var signature by remember { mutableStateOf(profile.signature) }
    var genderIndex by remember { mutableIntStateOf(genderItems.lastIndex) }
    val showComingSoon: () -> Unit = {
        Toast.makeText(context, comingSoon, Toast.LENGTH_SHORT).show()
    }

    // 「头像」：系统图片选择器 → 复制到 filesDir → 本机立即生效（SelfAvatar.flow 通知各页）。
    val avatarSavedHint = stringResource(R.string.edit_profile_avatar_saved)
    val avatarFailedHint = stringResource(R.string.edit_profile_avatar_failed)
    val scope = rememberCoroutineScope()
    var avatarPath by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        SelfAvatar.ensureLoaded(context)
        avatarPath = SelfAvatar.resolve(context, profile.avatarPath)
    }
    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val saved = SelfAvatar.save(context, uri)
        if (saved == null) {
            Toast.makeText(context, avatarFailedHint, Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        // 本机先立即生效。
        avatarPath = saved
        // 宿主上传接口在本版本不可用（详见 QqBridge.setSelfAvatar 注释），这里只做本机生效。
        Toast.makeText(context, avatarSavedHint, Toast.LENGTH_SHORT).show()
    }
    val pickAvatar: () -> Unit = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.edit_profile)) },
                navigationIcon = { TopBarBackButton(onClick = onBack) },
                actions = {
                    TextButton(
                        onClick = {
                            Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
                            onBack()
                        },
                    ) {
                        Text(doneLabel)
                    }
                },
                colors = expressiveTopAppBarColors(),
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            TonalCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = pickAvatar,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ProfileAvatar(
                        name = nickname,
                        avatarSeed = profile.avatarSeed,
                        isOnline = profile.isOnline,
                        size = 72.dp,
                        avatarPath = avatarPath ?: profile.avatarPath,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.edit_profile_avatar),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.edit_profile_avatar_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SegmentedColumn(
                content = listOf(
                    {
                        SegmentedTextField(
                            label = nicknameLabel,
                            value = nickname,
                            onValueChange = { nickname = it },
                            singleLine = true,
                            placeholder = { Text(nicknameLabel) },
                        )
                    },
                    {
                        SegmentedTextField(
                            label = signatureLabel,
                            value = signature,
                            onValueChange = { signature = it },
                            singleLine = true,
                            placeholder = { Text(stringResource(R.string.profile_signature)) },
                        )
                    },
                    {
                        SegmentedDropdownItem(
                            title = stringResource(R.string.edit_profile_gender),
                            items = genderItems,
                            selectedIndex = genderIndex,
                            onItemSelected = { genderIndex = it },
                        )
                    },
                )
            )

            SegmentedColumn(
                content = listOf(
                    {
                        EditProfileInfoRowMaterial(
                            title = stringResource(R.string.edit_profile_birthday),
                            value = birthdayText,
                            onClick = { showBirthdayPicker = true },
                        )
                    },
                    {
                        EditProfileInfoRowMaterial(
                            title = stringResource(R.string.edit_profile_region),
                            value = regionText,
                            onClick = { showRegionPicker = true },
                        )
                    },
                )
            )

            Spacer(
                Modifier.height(
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
                )
            )
        }
    }

    // 生日 / 地区选择器：选完写本地（EditProfileExtras），上面两行随 flow 立即刷新。
    EditProfileBirthdayPicker(
        show = showBirthdayPicker,
        onDismiss = { showBirthdayPicker = false },
        onPick = { value ->
            EditProfileExtras.saveBirthday(context, value)
            showBirthdayPicker = false
            Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
        },
    )
    EditProfileRegionPicker(
        show = showRegionPicker,
        current = extras.region,
        onDismiss = { showRegionPicker = false },
        onPick = { value ->
            EditProfileExtras.saveRegion(context, value)
            showRegionPicker = false
            Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
        },
    )
}

@Composable
private fun EditProfileInfoRowMaterial(
    title: String,
    value: String,
    onClick: () -> Unit,
) {
    SegmentedListItem(
        onClick = onClick,
        headlineContent = { Text(title) },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                )
            }
        },
    )
}
