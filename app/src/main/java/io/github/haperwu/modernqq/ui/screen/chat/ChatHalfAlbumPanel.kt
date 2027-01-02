package io.github.haperwu.modernqq.ui.screen.chat

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.zIndex
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.haperwu.modernqq.data.model.PendingImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.io.File
import java.util.Locale

/** 底部半屏面板高度（P1/P2 参考：上方照片条 + 底部 56dp 工具栏）。 */
internal val HalfAlbumPanelHeight = 288.dp

private val HalfAlbumAccent = Color(0xFF12B7F5)
private val HalfOverlayBg = Color(0xFF161618)

internal data class HalfAlbumPhoto(
    val id: Long,
    val contentUri: String,
    val displayName: String,
    val width: Int,
    val height: Int,
    val bucketId: String,
    val bucketName: String,
    val isVideo: Boolean = false,
    val durationSec: Long = 0L,
    val mimeType: String = "",
    val dateAddedSec: Long = 0L,
)

internal data class HalfAlbumBucket(
    val bucketId: String,
    val name: String,
    val photos: List<HalfAlbumPhoto>,
)

private val halfAlbumThumbCache = object : LruCache<String, Bitmap>(56 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
}

private val halfAlbumPreviewCache = object : LruCache<String, Bitmap>(72 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
}

private data class HalfAlbumData(
    val allPhotos: List<HalfAlbumPhoto>,
    val buckets: List<HalfAlbumBucket>,
)

private fun queryHalfAlbumData(context: Context): HalfAlbumData {
    val photos = mutableListOf<HalfAlbumPhoto>()

    fun queryUri(uri: Uri, isVideo: Boolean, limit: Int) {
        runCatching {
            val projection = if (isVideo) {
                arrayOf(
                    MediaStore.Video.Media._ID,
                    MediaStore.Video.Media.DISPLAY_NAME,
                    MediaStore.Video.Media.WIDTH,
                    MediaStore.Video.Media.HEIGHT,
                    MediaStore.Video.Media.BUCKET_ID,
                    MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Video.Media.DATE_ADDED,
                    MediaStore.Video.Media.DURATION,
                    MediaStore.Video.Media.MIME_TYPE,
                )
            } else {
                arrayOf(
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.WIDTH,
                    MediaStore.Images.Media.HEIGHT,
                    MediaStore.Images.Media.BUCKET_ID,
                    MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Images.Media.DATE_ADDED,
                    MediaStore.Images.Media.MIME_TYPE,
                )
            }
            context.contentResolver.query(
                uri,
                projection,
                null,
                null,
                "${MediaStore.MediaColumns.DATE_ADDED} DESC",
            )?.use { c ->
                val idIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val nameIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                val wIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.WIDTH)
                val hIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.HEIGHT)
                val bucketIdIdx = c.getColumnIndex(MediaStore.MediaColumns.BUCKET_ID)
                val bucketNameIdx = c.getColumnIndex(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
                val dateIdx = c.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
                val durIdx = if (isVideo) c.getColumnIndex(MediaStore.Video.Media.DURATION) else -1
                val mimeIdx = c.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
                while (c.moveToNext()) {
                    val id = c.getLong(idIdx)
                    val bucketId = if (bucketIdIdx >= 0) c.getString(bucketIdIdx).orEmpty() else ""
                    val bucketName = if (bucketNameIdx >= 0) c.getString(bucketNameIdx).orEmpty() else ""
                    val durMs = if (durIdx >= 0) c.getLong(durIdx) else 0L
                    photos.add(
                        HalfAlbumPhoto(
                            id = id,
                            contentUri = ContentUris.withAppendedId(uri, id).toString(),
                            displayName = c.getString(nameIdx)?.takeIf { it.isNotBlank() }
                                ?: if (isVideo) "VID_$id.mp4" else "IMG_$id.jpg",
                            width = c.getInt(wIdx),
                            height = c.getInt(hIdx),
                            bucketId = bucketId,
                            bucketName = bucketName.ifBlank { "相册" },
                            isVideo = isVideo,
                            durationSec = (durMs / 1000L).coerceAtLeast(0L),
                            mimeType = if (mimeIdx >= 0) c.getString(mimeIdx).orEmpty() else "",
                            dateAddedSec = if (dateIdx >= 0) c.getLong(dateIdx) else 0L,
                        ),
                    )
                }
            }
        }
    }

    queryUri(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, isVideo = false, limit = 500)
    queryUri(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, isVideo = true, limit = 300)
    photos.sortByDescending { it.dateAddedSec }
    val merged = photos.take(500)
    val bucketMap = LinkedHashMap<String, MutableList<HalfAlbumPhoto>>()
    for (p in merged) {
        bucketMap.getOrPut(p.bucketId) { mutableListOf() }.add(p)
    }
    val buckets = bucketMap.map { (id, list) ->
        HalfAlbumBucket(bucketId = id, name = list.firstOrNull()?.bucketName ?: "相册", photos = list)
    }.sortedByDescending { it.photos.firstOrNull()?.dateAddedSec ?: 0L }
    return HalfAlbumData(allPhotos = merged, buckets = buckets)
}

private fun formatDuration(sec: Long): String =
    String.format(Locale.getDefault(), "%02d:%02d", (sec / 60L) % 100L, sec % 60L)

private fun copyHalfAlbumPhotoToCache(context: Context, photo: HalfAlbumPhoto): PendingImage? {
    return runCatching {
        val safeName = photo.displayName.replace('/', '_').replace('\\', '_')
        val dir = File(
            context.cacheDir,
            "chat_media/halfalbum_${System.currentTimeMillis()}_${System.nanoTime()}",
        ).apply { mkdirs() }
        val target = File(dir, safeName)
        context.contentResolver.openInputStream(Uri.parse(photo.contentUri))?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null
        if (!target.isFile || target.length() <= 0L) return@runCatching null
        PendingImage(path = target.absolutePath, width = photo.width, height = photo.height)
    }.getOrNull()
}

internal suspend fun stageHalfAlbumPhoto(context: Context, photo: HalfAlbumPhoto): PendingImage? =
    withContext(Dispatchers.IO) { copyHalfAlbumPhotoToCache(context, photo) }

private suspend fun loadThumbBitmap(context: Context, contentUri: String, size: Size, cache: LruCache<String, Bitmap>): Bitmap? {
    val cached = cache.get(contentUri)
    if (cached != null) return cached
    val loaded = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.loadThumbnail(Uri.parse(contentUri), size, null)
        }.getOrNull()
    }
    if (loaded != null) cache.put(contentUri, loaded)
    return loaded
}

@Composable
private fun rememberHalfAlbumThumb(contentUri: String): Bitmap? {
    val context = LocalContext.current
    var thumb by remember(contentUri) { mutableStateOf(halfAlbumThumbCache.get(contentUri)) }
    LaunchedEffect(contentUri) {
        val loaded = loadThumbBitmap(context, contentUri, Size(360, 640), halfAlbumThumbCache)
        if (loaded != null) thumb = loaded
    }
    return thumb
}

@Composable
private fun rememberHalfAlbumPreviewBitmap(contentUri: String): Bitmap? {
    val context = LocalContext.current
    var bitmap by remember(contentUri) { mutableStateOf(halfAlbumPreviewCache.get(contentUri)) }
    LaunchedEffect(contentUri) {
        if (bitmap != null) return@LaunchedEffect
        val loaded = loadThumbBitmap(context, contentUri, Size(1200, 2200), halfAlbumPreviewCache)
        if (loaded != null) bitmap = loaded
    }
    return bitmap
}

private class HalfAlbumPalette(
    val bg: Color,
    val bottomBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
)

@Composable
internal fun ChatHalfAlbumPanelMaterial(
    maxCount: Int,
    onClose: () -> Unit,
    onSendPhotos: (List<HalfAlbumPhoto>, Boolean, Boolean) -> Unit,
    onEditPhoto: (HalfAlbumPhoto) -> Unit,
) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val palette = HalfAlbumPalette(
        bg = if (dark) Color(0xFF202124) else Color(0xFFF6F6F6),
        bottomBg = if (dark) Color(0xFF25262A) else Color(0xFFF6F6F6),
        textPrimary = if (dark) Color(0xFFF0F0F0) else Color(0xFF1F1F1F),
        textSecondary = if (dark) Color(0xFFB0B0B0) else Color(0xFF8A8A8E),
    )
    HalfAlbumPanelContent(maxCount, palette, onSendPhotos, onEditPhoto)
}

@Composable
internal fun ChatHalfAlbumPanelMiuix(
    maxCount: Int,
    onClose: () -> Unit,
    onSendPhotos: (List<HalfAlbumPhoto>, Boolean, Boolean) -> Unit,
    onEditPhoto: (HalfAlbumPhoto) -> Unit,
) {
    val dark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    val palette = HalfAlbumPalette(
        bg = if (dark) Color(0xFF202124) else Color(0xFFF6F6F6),
        bottomBg = if (dark) Color(0xFF25262A) else Color(0xFFF6F6F6),
        textPrimary = if (dark) Color(0xFFF0F0F0) else Color(0xFF1F1F1F),
        textSecondary = if (dark) Color(0xFFB0B0B0) else Color(0xFF8A8A8E),
    )
    HalfAlbumPanelContent(maxCount, palette, onSendPhotos, onEditPhoto)
}

private enum class HalfSubScreen { Strip, GridPicker, Preview }

@Composable
private fun HalfAlbumPanelContent(
    maxCount: Int,
    palette: HalfAlbumPalette,
    onSendPhotos: (List<HalfAlbumPhoto>, Boolean, Boolean) -> Unit,
    onEditPhoto: (HalfAlbumPhoto) -> Unit,
) {
    val context = LocalContext.current
    var data by remember { mutableStateOf<HalfAlbumData?>(null) }
    var selectedBucketId by remember { mutableStateOf<String?>(null) }
    var selectedUris by remember { mutableStateOf<List<String>>(emptyList()) }
    var sendOriginal by remember { mutableStateOf(false) }
    var flashPicMode by remember { mutableStateOf(false) }
    var subScreen by remember { mutableStateOf(HalfSubScreen.Strip) }
    var previewBackTarget by remember { mutableStateOf(HalfSubScreen.Strip) }
    var previewStartUri by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val loaded = withContext(Dispatchers.IO) { queryHalfAlbumData(context) }
        data = loaded
    }

    val filteredPhotos = remember(data, selectedBucketId) {
        val d = data ?: return@remember emptyList()
        if (selectedBucketId == null) d.allPhotos
        else d.buckets.firstOrNull { it.bucketId == selectedBucketId }?.photos ?: emptyList()
    }
    val selectedItems = remember(data, selectedUris) {
        val all = data?.allPhotos.orEmpty()
        selectedUris.mapNotNull { uri -> all.firstOrNull { it.contentUri == uri } }
    }

    fun togglePhoto(item: HalfAlbumPhoto) {
        selectedUris = when {
            selectedUris.contains(item.contentUri) -> selectedUris - item.contentUri
            selectedUris.size >= maxCount -> {
                Toast.makeText(context, "最多选择 $maxCount 张", Toast.LENGTH_SHORT).show()
                selectedUris
            }
            else -> selectedUris + item.contentUri
        }
    }

    fun openPreview(item: HalfAlbumPhoto, fromGrid: Boolean) {
        previewBackTarget = if (fromGrid) HalfSubScreen.GridPicker else HalfSubScreen.Strip
        previewStartUri = item.contentUri
        subScreen = HalfSubScreen.Preview
    }

    fun dispatchSend(items: List<HalfAlbumPhoto>, flashPic: Boolean) {
        if (items.isEmpty()) return
        if (flashPic && items.any { it.isVideo }) {
            Toast.makeText(context, "闪照仅支持图片，请先取消视频勾选", Toast.LENGTH_SHORT).show()
            return
        }
        onSendPhotos(items, sendOriginal, flashPic)
    }

    val cellHeight = HalfAlbumPanelHeight - 56.dp

    // 底部半屏面板主体（固定尺寸，保证上层打开全屏 Popup 返回时下面板的滚动和勾选状态保留）
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(HalfAlbumPanelHeight)
            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            .background(palette.bg),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    data == null -> TextLabel("正在读取相册…", palette.textSecondary, Modifier.align(Alignment.Center))
                    filteredPhotos.isEmpty() -> TextLabel("暂无照片", palette.textSecondary, Modifier.align(Alignment.Center))
                    else -> LazyRow(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(filteredPhotos, key = { it.contentUri }) { photo ->
                            val orderIndex = selectedUris.indexOf(photo.contentUri)
                            HalfAlbumStripCell(
                                photo = photo,
                                order = if (orderIndex >= 0) orderIndex + 1 else 0,
                                heightDp = cellHeight,
                                onToggleSelect = { togglePhoto(photo) },
                                onOpenPreview = { openPreview(photo, fromGrid = false) },
                                onSwipeUpSend = { dispatchSend(listOf(photo), false) },
                            )
                        }
                    }
                }
            }

            // 底部工具栏：相册 / 编辑 / 原图 / 发送（P1/P2 样式）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(palette.bottomBg)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextLabel(
                    text = "相册",
                    color = palette.textPrimary,
                    modifier = Modifier
                        .clickable { subScreen = HalfSubScreen.GridPicker }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                )
                Spacer(Modifier.width(20.dp))
                val canEdit = selectedItems.size == 1 && !selectedItems.first().isVideo
                TextLabel(
                    text = "编辑",
                    color = if (canEdit) palette.textPrimary else palette.textPrimary.copy(alpha = 0.35f),
                    modifier = Modifier
                        .clickable(enabled = canEdit) {
                            val target = selectedItems.firstOrNull()
                            if (canEdit && target != null) onEditPhoto(target)
                        }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                )
                Spacer(Modifier.weight(1f))
                OriginalToggle(
                    checked = sendOriginal,
                    textColor = palette.textPrimary,
                    onToggle = { sendOriginal = !sendOriginal },
                )
                Spacer(Modifier.width(10.dp))
                SendPill(count = selectedItems.size, enabled = selectedItems.isNotEmpty(), onClick = { dispatchSend(selectedItems, false) })
            }
        }

        // P4 / P3 全屏覆盖子页：放在独立 Popup 窗口里铺满全屏，不影响底层聊天 Activity。
        if (subScreen == HalfSubScreen.GridPicker) {
            Dialog(
                onDismissRequest = { subScreen = HalfSubScreen.Strip },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = false,
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false,
                ),
            ) {
                GridPickerScreen(
                    data = data,
                    photos = filteredPhotos,
                    selectedBucketId = selectedBucketId,
                    selectedUris = selectedUris,
                    sendOriginal = sendOriginal,
                    onBucketSelected = { selectedBucketId = it },
                    onTogglePhoto = { togglePhoto(it) },
                    onOpenPreview = { openPreview(it, fromGrid = true) },
                    onPreviewSelected = {
                        val first = selectedItems.firstOrNull()
                        if (first != null) openPreview(first, fromGrid = true)
                    },
                    onToggleOriginal = { sendOriginal = !sendOriginal },
                    onClose = { subScreen = HalfSubScreen.Strip },
                    onSend = { dispatchSend(selectedItems, false) },
                )
            }
        }

        if (subScreen == HalfSubScreen.Preview) {
            Dialog(
                onDismissRequest = { subScreen = previewBackTarget },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = false,
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false,
                ),
            ) {
                val closePreview = { subScreen = previewBackTarget }
                PreviewScreen(
                    allPhotos = filteredPhotos,
                    startUri = previewStartUri,
                    selectedItems = selectedItems,
                    isSelected = { uri -> selectedUris.contains(uri) },
                    selectionOrderOf = { uri -> selectedUris.indexOf(uri).let { if (it >= 0) it + 1 else 0 } },
                    sendOriginal = sendOriginal,
                    flashPicMode = flashPicMode,
                    onTogglePhoto = { togglePhoto(it) },
                    onToggleOriginal = {
                        sendOriginal = !sendOriginal
                        if (sendOriginal) flashPicMode = false
                    },
                    onToggleFlashPic = {
                        flashPicMode = !flashPicMode
                        if (flashPicMode) sendOriginal = false
                    },
                    onEditCurrent = { item ->
                        if (item.isVideo) {
                            Toast.makeText(context, "视频不支持图片编辑", Toast.LENGTH_SHORT).show()
                        } else {
                            onEditPhoto(item)
                        }
                    },
                    onBack = closePreview,
                    onSend = { items -> dispatchSend(items, flashPicMode) },
                )
            }
        }
    }
}

@Composable
private fun TextLabel(text: String, color: Color, modifier: Modifier = Modifier, sizeSp: Float = 15f) {
    androidx.compose.material3.Text(
        text = text,
        fontSize = sizeSp.sp,
        color = color,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun OriginalToggle(checked: Boolean, textColor: Color, onToggle: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable(onClick = onToggle)
            .padding(horizontal = 4.dp, vertical = 8.dp),
    ) {
        CircleRadio(checked = checked, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        TextLabel(text = "原图", color = textColor)
    }
}

@Composable
private fun SendPill(count: Int, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (enabled) HalfAlbumAccent else HalfAlbumAccent.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Text(
            text = if (count > 0) "发送($count)" else "发送",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
        )
    }
}

/** 底部半屏缩略图：宽度按原图比例自适应 + Fit 完整显示；右上角圆圈点按勾选，中间区域点按进大图预览。 */
@Composable
private fun HalfAlbumStripCell(
    photo: HalfAlbumPhoto,
    order: Int,
    heightDp: androidx.compose.ui.unit.Dp,
    onToggleSelect: () -> Unit,
    onOpenPreview: () -> Unit,
    onSwipeUpSend: () -> Unit,
) {
    val bitmap = rememberHalfAlbumThumb(photo.contentUri)
    val isSelected = order > 0
    val aspect = if (photo.width > 0 && photo.height > 0) {
        (photo.width.toFloat() / photo.height.toFloat()).coerceIn(0.44f, 2.4f)
    } else {
        0.75f
    }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dragY = remember { Animatable(0f) }
    var isDraggingUp by remember { mutableStateOf(false) }
    val thresholdPx = with(density) { 70.dp.toPx() }
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val cellMaxOffset = with(density) { heightDp.toPx() }

    Box(
        modifier = Modifier
            .zIndex(if (isDraggingUp) 20f else 0f)
            .pointerInput(photo.contentUri) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDx = 0f
                    var totalDy = 0f
                    var decided = false
                    var verticalDrag = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            val shouldSend = verticalDrag && totalDy <= -thresholdPx
                            scope.launch {
                                dragY.animateTo(0f, animationSpec = spring())
                            }
                            isDraggingUp = false
                            if (shouldSend) {
                                onSwipeUpSend()
                            }
                            break
                        }
                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y
                        if (!decided) {
                            if (kotlin.math.abs(totalDx) > touchSlop || kotlin.math.abs(totalDy) > touchSlop) {
                                decided = true
                                verticalDrag = totalDy < 0f && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx)
                                if (!verticalDrag) {
                                    break
                                }
                            }
                        }
                        if (verticalDrag) {
                            change.consume()
                            val clamped = totalDy.coerceIn(-cellMaxOffset, 0f)
                            isDraggingUp = clamped < -touchSlop
                            scope.launch { dragY.snapTo(clamped) }
                        }
                    }
                }
            }
            .graphicsLayer {
                translationY = dragY.value
                val progress = (-dragY.value / thresholdPx).coerceIn(0f, 1f)
                val scale = 1f - 0.1f * progress
                scaleX = scale
                scaleY = scale
            },
    ) {
        Box(
            modifier = Modifier
                .width(heightDp * aspect)
                .height(heightDp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFF1F1F3))
                .clickable(onClick = onOpenPreview),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = photo.displayName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x33000000)),
                )
            }
            if (photo.isVideo) {
                VideoDurationBadge(photo.durationSec, Modifier.align(Alignment.BottomStart).padding(6.dp))
            }
            // 右上角勾选圆圈：独立热区，点击只切换勾选不打开预览
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(46.dp)
                    .clickable(onClick = onToggleSelect),
                contentAlignment = Alignment.Center,
            ) {
                SelectCircle(order = order, sizeDp = 25)
            }
            // 上滑提示遮罩：拖到阈值前提示「继续上滑」，超过阈值提示「松开发送」
            val dragValue = dragY.value
            if (dragValue < -touchSlop) {
                val ready = dragValue <= -thresholdPx
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (ready) Color(0xCC0099FF) else Color(0x88000000)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        androidx.compose.material3.Text(
                            text = "↑",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        androidx.compose.material3.Text(
                            text = if (ready) "松开发送" else "继续上滑",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectCircle(order: Int, sizeDp: Int) {
    val isSelected = order > 0
    Box(
        modifier = Modifier.size(sizeDp.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f - 1.dp.toPx()
            drawCircle(
                color = if (isSelected) HalfAlbumAccent else Color(0x73000000),
                radius = r,
            )
            drawCircle(
                color = Color(0xE6FFFFFF),
                radius = r,
                style = Stroke(width = 1.8.dp.toPx()),
            )
        }
        if (isSelected) {
            androidx.compose.material3.Text(
                text = order.toString(),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun VideoDurationBadge(durationSec: Long, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.background(Color(0x66000000), RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(modifier = Modifier.size(8.dp)) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * 0.2f, size.height * 0.1f)
                lineTo(size.width * 0.9f, size.height * 0.5f)
                lineTo(size.width * 0.2f, size.height * 0.9f)
                close()
            }
            drawPath(path, Color.White)
        }
        Spacer(Modifier.width(3.dp))
        androidx.compose.material3.Text(
            text = formatDuration(durationSec),
            color = Color.White,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun CircleRadio(checked: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        if (checked) {
            drawCircle(color = HalfAlbumAccent, radius = r)
            drawCircle(color = Color.White, radius = r * 0.4f)
        } else {
            drawCircle(
                color = Color(0xFFB8B8BE),
                radius = r - 1.dp.toPx(),
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }
    }
}

/** P4：点击「相册」打开的全屏 4 列方形照片/视频网格页。 */
@Composable
private fun GridPickerScreen(
    data: HalfAlbumData?,
    photos: List<HalfAlbumPhoto>,
    selectedBucketId: String?,
    selectedUris: List<String>,
    sendOriginal: Boolean,
    onBucketSelected: (String?) -> Unit,
    onTogglePhoto: (HalfAlbumPhoto) -> Unit,
    onOpenPreview: (HalfAlbumPhoto) -> Unit,
    onPreviewSelected: () -> Unit,
    onToggleOriginal: () -> Unit,
    onClose: () -> Unit,
    onSend: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val currentTitle = if (selectedBucketId == null) {
        "最近照片"
    } else {
        data?.buckets?.firstOrNull { it.bucketId == selectedBucketId }?.name ?: "最近照片"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HalfOverlayBg),
    ) {
        // 顶栏：左侧 X 关闭，中间相册目录下拉选择「最近照片 ⌄」
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(58.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(54.dp)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                CloseCrossIcon(Modifier.size(22.dp))
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable { menuOpen = true }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Text(
                        text = currentTitle,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.width(6.dp))
                    ChevronDownIcon(Modifier.size(14.dp))
                }
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                modifier = Modifier.background(Color(0xFF2A2A2E)),
            ) {
                androidx.compose.material3.DropdownMenuItem(
                    text = { androidx.compose.material3.Text("最近照片（${data?.allPhotos?.size ?: 0}）", color = Color.White) },
                    onClick = {
                        onBucketSelected(null)
                        menuOpen = false
                    },
                )
                data?.buckets.orEmpty().forEach { bucket ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { androidx.compose.material3.Text("${bucket.name}（${bucket.photos.size}）", color = Color.White) },
                        onClick = {
                            onBucketSelected(bucket.bucketId)
                            menuOpen = false
                        },
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(photos, key = { it.contentUri }) { item ->
                val orderIndex = selectedUris.indexOf(item.contentUri)
                val isSelected = orderIndex >= 0
                val bitmap = rememberHalfAlbumThumb(item.contentUri)
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .background(Color(0xFF242426))
                        .clickable { onOpenPreview(item) },
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = item.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x33000000)),
                        )
                    }
                    if (item.isVideo) {
                        VideoDurationBadge(item.durationSec, Modifier.align(Alignment.BottomStart).padding(5.dp))
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(48.dp)
                            .clickable { onTogglePhoto(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        SelectCircle(order = if (isSelected) orderIndex + 1 else 0, sizeDp = 26)
                    }
                }
            }
        }

        // 底部栏：预览 / 原图 / 发送(N)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HalfOverlayBg)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(56.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val canPreview = selectedUris.isNotEmpty()
            TextLabel(
                text = "预览",
                color = if (canPreview) Color.White else Color(0x66FFFFFF),
                modifier = Modifier
                    .clickable(enabled = canPreview, onClick = onPreviewSelected)
                    .padding(vertical = 8.dp, horizontal = 4.dp),
            )
            Spacer(Modifier.weight(1f))
            OriginalToggle(checked = sendOriginal, textColor = Color.White, onToggle = onToggleOriginal)
            Spacer(Modifier.width(14.dp))
            SendPill(count = selectedUris.size, enabled = canPreview, onClick = onSend)
        }
    }
}

/** P3：点击缩略图中间打开的全屏大图预览页。 */
@Composable
private fun PreviewScreen(
    allPhotos: List<HalfAlbumPhoto>,
    startUri: String?,
    selectedItems: List<HalfAlbumPhoto>,
    isSelected: (String) -> Boolean,
    selectionOrderOf: (String) -> Int,
    sendOriginal: Boolean,
    flashPicMode: Boolean,
    onTogglePhoto: (HalfAlbumPhoto) -> Unit,
    onToggleOriginal: () -> Unit,
    onToggleFlashPic: () -> Unit,
    onEditCurrent: (HalfAlbumPhoto) -> Unit,
    onBack: () -> Unit,
    onSend: (List<HalfAlbumPhoto>) -> Unit,
) {
    if (allPhotos.isEmpty()) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val startIndex = allPhotos.indexOfFirst { it.contentUri == startUri }.coerceAtLeast(0)
    key(startUri, allPhotos.size) {
        val pagerState = rememberPagerState(initialPage = startIndex, pageCount = { allPhotos.size })
        val coroutineScope = rememberCoroutineScope()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF141416)),
        ) {
            // 顶部：左返回箭头，右当前图勾选序号圆钮
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    BackChevronIcon(Modifier.size(26.dp))
                }
                Spacer(Modifier.weight(1f))
                val currentItem = allPhotos.getOrNull(pagerState.currentPage)
                val currentOrder = currentItem?.let { selectionOrderOf(it.contentUri) } ?: 0
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clickable(enabled = currentItem != null) {
                            if (currentItem != null) onTogglePhoto(currentItem)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    SelectCircle(order = currentOrder, sizeDp = 28)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { page ->
                val item = allPhotos[page]
                val bitmap = rememberHalfAlbumPreviewBitmap(item.contentUri)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center,
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = item.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            // 已选图片小缩略图条（当前大图蓝框高亮，点击跳转）
            if (selectedItems.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF141416))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(selectedItems, key = { it.contentUri }) { sel ->
                        val targetPage = allPhotos.indexOfFirst { it.contentUri == sel.contentUri }
                        val isCurrent = allPhotos.getOrNull(pagerState.currentPage)?.contentUri == sel.contentUri
                        val thumb = rememberHalfAlbumThumb(sel.contentUri)
                        Box(
                            modifier = Modifier
                                .size(width = 60.dp, height = 78.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .border(
                                    width = if (isCurrent) 2.dp else 0.dp,
                                    color = if (isCurrent) HalfAlbumAccent else Color.Transparent,
                                    shape = RoundedCornerShape(3.dp),
                                )
                                .clickable {
                                    if (targetPage >= 0) coroutineScope.launch { pagerState.scrollToPage(targetPage) }
                                },
                        ) {
                            if (thumb != null) {
                                Image(
                                    bitmap = thumb.asImageBitmap(),
                                    contentDescription = sel.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }

            // 底部操作栏：编辑 / 闪照 / 原图 / 发送(N)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF141416))
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(56.dp)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val currentItem = allPhotos.getOrNull(pagerState.currentPage)
                val canEditCurrent = selectedItems.size <= 1 && currentItem != null && !currentItem.isVideo
                TextLabel(
                    text = "编辑",
                    color = if (canEditCurrent) Color.White else Color.White.copy(alpha = 0.35f),
                    modifier = Modifier
                        .clickable(enabled = canEditCurrent) { if (canEditCurrent && currentItem != null) onEditCurrent(currentItem) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                )
                Spacer(Modifier.width(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable(onClick = onToggleFlashPic)
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                ) {
                    CircleRadio(checked = flashPicMode, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(5.dp))
                    TextLabel(text = "闪照", color = Color.White)
                }
                Spacer(Modifier.weight(1f))
                OriginalToggle(checked = sendOriginal, textColor = Color.White, onToggle = onToggleOriginal)
                Spacer(Modifier.width(12.dp))
                val itemsToSend = selectedItems.ifEmpty { listOfNotNull(currentItem) }
                SendPill(
                    count = selectedItems.size,
                    enabled = itemsToSend.isNotEmpty(),
                    onClick = { onSend(itemsToSend) },
                )
            }
        }
    }
}

@Composable
private fun CloseCrossIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawLine(Color.White, Offset(size.width * 0.12f, size.height * 0.12f), Offset(size.width * 0.88f, size.height * 0.88f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
        drawLine(Color.White, Offset(size.width * 0.88f, size.height * 0.12f), Offset(size.width * 0.12f, size.height * 0.88f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
private fun BackChevronIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        drawLine(Color.White, Offset(size.width * 0.65f, size.height * 0.2f), Offset(size.width * 0.35f, size.height * 0.5f), strokeWidth = s.width, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(size.width * 0.35f, size.height * 0.5f), Offset(size.width * 0.65f, size.height * 0.8f), strokeWidth = s.width, cap = StrokeCap.Round)
    }
}

@Composable
private fun ChevronDownIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawLine(Color(0xB3FFFFFF), Offset(size.width * 0.15f, size.height * 0.35f), Offset(size.width * 0.5f, size.height * 0.7f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        drawLine(Color(0xB3FFFFFF), Offset(size.width * 0.5f, size.height * 0.7f), Offset(size.width * 0.85f, size.height * 0.35f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
    }
}
