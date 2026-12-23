package com.davidsimba.vintbeats.feature.library.ui.importer

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import androidx.compose.runtime.ReadOnlyComposable
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import android.content.Intent
import android.net.Uri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.data.importer.ImportSource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.text.style.TextAlign
import com.davidsimba.vintbeats.core.data.importer.ImportResult
import com.davidsimba.vintbeats.core.data.importer.ImportTrack
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.Dp
import com.davidsimba.vintbeats.core.designsystem.components.image.CoverMosaic
import androidx.compose.foundation.background
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.data.importer.ImportItemState
import com.davidsimba.vintbeats.core.data.importer.ImportPreview
import com.davidsimba.vintbeats.core.data.importer.ImportTrackStatus
import androidx.compose.runtime.key
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.feature.library.R

/** Pasos internos de la importación; la flecha de arriba retrocede uno. */
private enum class ImportStep { Source, Link, Preview, Importing, Result }

private val ImportSource.nameRes: Int
    get() = when (this) {
        ImportSource.Spotify -> R.string.import_source_spotify
        ImportSource.YouTubeMusic -> R.string.import_source_youtube_music
    }

/** Íconos genéricos, sin logos de las marcas. */
private val ImportSource.icon: ImageVector
    get() = when (this) {
        ImportSource.Spotify -> Icons.Rounded.MusicNote
        ImportSource.YouTubeMusic -> Icons.Rounded.SmartDisplay
    }

private val ImportSource.exampleLink: String
    get() = when (this) {
        ImportSource.Spotify -> "https://open.spotify.com/playlist/…"
        ImportSource.YouTubeMusic -> "https://music.youtube.com/playlist?list=…"
    }

private val ImportSource.appPackage: String
    get() = when (this) {
        ImportSource.Spotify -> "com.spotify.music"
        ImportSource.YouTubeMusic -> "com.google.android.apps.youtube.music"
    }

private val ImportSource.webUrl: String
    get() = when (this) {
        ImportSource.Spotify -> "https://open.spotify.com"
        ImportSource.YouTubeMusic -> "https://music.youtube.com"
    }

private val Primary: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.ink
private val Secondary: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.muted
private val CardColor: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.surface
private val IconCircle: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.raised

/** Importar una playlist de Spotify o YouTube Music. Una sola pantalla con pasos internos. */
@Composable
fun ImportPlaylistScreen(
    onBack: () -> Unit,
    onOpenPlaylist: (Int) -> Unit,
    viewModel: ImportViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var step by rememberSaveable { mutableStateOf(ImportStep.Source) }
    var source by rememberSaveable { mutableStateOf<ImportSource?>(null) }

    val goBack: () -> Unit = {
        when (step) {
            ImportStep.Source -> onBack()
            ImportStep.Link -> step = ImportStep.Source
            ImportStep.Preview -> {
                viewModel.clearPreview()
                step = ImportStep.Link
            }
            ImportStep.Importing -> {
                viewModel.cancelImport()
                step = ImportStep.Preview
            }
            ImportStep.Result -> onBack()
        }
    }
    // Al encontrar la playlist se pasa a la vista previa.
    LaunchedEffect(state.preview) {
        if (state.preview != null) step = ImportStep.Preview
    }
    LaunchedEffect(state.result) {
        if (state.result != null) step = ImportStep.Result
    }
    LaunchedEffect(state.importFailed) {
        if (state.importFailed) step = ImportStep.Preview
    }
    BackHandler(enabled = step != ImportStep.Source, onBack = goBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VintTheme.colors.page)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.padding(start = Spacing.sm, end = Spacing.xl, top = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = goBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.import_back),
                    tint = Primary,
                )
            }
            val title = source
                ?.takeIf { step != ImportStep.Source }
                ?.let { stringResource(R.string.import_title_from, stringResource(it.nameRes)) }
                ?: stringResource(R.string.import_title)
            Text(
                text = title,
                color = Primary,
                fontSize = TextSize.xl,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = Spacing.xs),
            )
        }

        when (step) {
            ImportStep.Source -> SourceStep(
                onSelect = {
                    if (it != source) viewModel.onSourceChange()
                    source = it
                    step = ImportStep.Link
                },
            )
            ImportStep.Link -> source?.let { selected ->
                LinkStep(
                    source = selected,
                    state = state,
                    onLinkChange = viewModel::onLinkChange,
                    onSearch = { viewModel.search(selected) },
                    modifier = Modifier.weight(1f),
                )
            }
            ImportStep.Preview -> state.preview?.let { preview ->
                PreviewStep(
                    preview = preview,
                    failed = state.importFailed,
                    onImport = {
                        viewModel.startImport()
                        step = ImportStep.Importing
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            ImportStep.Importing -> state.preview?.let { preview ->
                ImportingStep(
                    preview = preview,
                    progress = state.progress,
                    items = state.items,
                    modifier = Modifier.weight(1f),
                )
            }
            ImportStep.Result -> state.result?.let { result ->
                ResultStep(
                    result = result,
                    title = state.preview?.title.orEmpty(),
                    covers = state.items.filter { it.state == ImportItemState.Found }.mapNotNull { it.coverUrl }.take(4),
                    onOpenPlaylist = onOpenPlaylist,
                    onImportAnother = {
                        viewModel.reset()
                        step = ImportStep.Source
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SourceStep(onSelect: (ImportSource) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xl)
            .padding(top = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(
                text = stringResource(R.string.import_source_heading),
                color = Primary,
                fontSize = TextSize.xxl,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = stringResource(R.string.import_source_subtitle),
                color = Secondary,
                fontSize = TextSize.md,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            ImportSource.entries.forEach { option ->
                SourceOption(source = option, onClick = { onSelect(option) })
            }
        }
    }
}

@Composable
private fun SourceOption(source: ImportSource, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(Radius.lg))
            .background(CardColor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(IconCircle),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = source.icon,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(source.nameRes),
                color = Primary,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = stringResource(R.string.import_source_option_subtitle),
                color = Secondary,
                fontSize = TextSize.sm,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = VintTheme.colors.mutedDeep,
            modifier = Modifier.size(20.dp),
        )
    }
}

private val LabelColor: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.soft
private val Hint: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.mutedDeep
private val ErrorColor: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.danger
private val OnAccent: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.page
private val Background: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.page

@Composable
private fun LinkStep(
    source: ImportSource,
    state: ImportUiState,
    onLinkChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val sourceName = stringResource(source.nameRes)
    Column(modifier = modifier.fillMaxWidth().imePadding()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xl)
                .padding(top = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    text = stringResource(R.string.import_link_heading),
                    color = Primary,
                    fontSize = TextSize.xxl,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = stringResource(R.string.import_link_subtitle, sourceName),
                    color = Secondary,
                    fontSize = TextSize.md,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    text = stringResource(R.string.import_link_label),
                    color = LabelColor,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.Bold,
                )
                LinkField(
                    link = state.link,
                    placeholder = source.exampleLink,
                    onLinkChange = onLinkChange,
                    onSearch = onSearch,
                )
                val error = when (state.error) {
                    LinkError.InvalidLink -> stringResource(R.string.import_link_invalid, sourceName)
                    LinkError.Unavailable -> stringResource(R.string.import_link_unavailable)
                    null -> null
                }
                Text(
                    text = error ?: stringResource(R.string.import_link_public_only),
                    color = if (error != null) ErrorColor else Hint,
                    fontSize = TextSize.sm,
                )
            }
            OpenSourceButton(
                text = stringResource(R.string.import_open_source, sourceName),
                onClick = { openSource(context, source) },
            )
        }
        PrimaryButton(
            text = stringResource(R.string.import_search),
            enabled = state.link.isNotBlank(),
            isLoading = state.isLoading,
            onClick = onSearch,
            modifier = Modifier
                .padding(horizontal = Spacing.xl, vertical = Spacing.lg)
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun LinkField(
    link: String,
    placeholder: String,
    onLinkChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val focus = LocalFocusManager.current
    val shape = RoundedCornerShape(Radius.md)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(CardColor)
            .border(1.5.dp, if (link.isEmpty()) IconCircle else Primary, shape)
            .padding(start = Spacing.lg, end = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            BasicTextField(
                value = link,
                onValueChange = onLinkChange,
                singleLine = true,
                textStyle = TextStyle(color = Primary, fontSize = TextSize.md),
                cursorBrush = SolidColor(Primary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    focus.clearFocus()
                    onSearch()
                }),
                modifier = Modifier.fillMaxWidth(),
            )
            if (link.isEmpty()) {
                Text(
                    text = placeholder,
                    color = Hint,
                    fontSize = TextSize.md,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (link.isEmpty()) {
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(VintTheme.colors.raised)
                    .clickable(role = Role.Button) {
                        clipboard.getText()?.text?.trim()?.takeIf { it.isNotEmpty() }?.let(onLinkChange)
                    }
                    .padding(horizontal = Spacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.import_paste),
                    color = Primary,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        } else {
            IconButton(onClick = { onLinkChange("") }, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.import_clear),
                    tint = Secondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun OpenSourceButton(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .border(BorderStroke(1.dp, VintTheme.colors.outline), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.xl),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, color = Primary, fontSize = TextSize.md, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(Spacing.sm))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = Primary,
            modifier = Modifier.size(16.dp),
        )
    }
}

/** Botón principal de ancho completo: blanco activo, gris desactivado; con carga no acepta toques. */
@Composable
private fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val contentColor = if (enabled) OnAccent else Hint
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(if (enabled) Primary else IconCircle)
            .clickable(enabled = enabled && !isLoading, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = contentColor, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
        } else {
            Text(
                text = text,
                color = contentColor,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

private const val PREVIEW_SONGS_LIMIT = 5

@Composable
private fun PreviewStep(
    preview: ImportPreview,
    failed: Boolean,
    onImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val covers = preview.tracks.mapNotNull { it.albumImageUrl }
    val extra = preview.tracks.size - PREVIEW_SONGS_LIMIT
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xl)
                .padding(top = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MosaicTile(
                    covers = covers.ifEmpty { listOfNotNull(preview.thumbnailUrl) },
                    size = 104.dp,
                    radius = 10.dp,
                )
                Spacer(Modifier.width(Spacing.lg))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        text = preview.title,
                        color = Primary,
                        fontSize = TextSize.xl,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = pluralStringResource(
                            R.plurals.import_preview_count,
                            preview.tracks.size,
                            preview.tracks.size,
                            stringResource(preview.source.nameRes),
                        ),
                        color = Secondary,
                        fontSize = TextSize.md,
                    )
                }
            }
            Text(
                text = if (failed) stringResource(R.string.import_failed) else stringResource(R.string.import_preview_note),
                color = if (failed) ErrorColor else Secondary,
                fontSize = TextSize.md,
            )
            Column {
                Text(
                    text = stringResource(R.string.import_preview_songs),
                    color = Secondary,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = Spacing.xs),
                )
                preview.tracks.take(PREVIEW_SONGS_LIMIT).forEach { track ->
                    SongRow(title = track.title, subtitle = track.artist, coverUrl = track.albumImageUrl)
                }
                if (extra > 0) {
                    Text(
                        text = stringResource(R.string.import_preview_more, extra),
                        color = Hint,
                        fontSize = TextSize.md,
                        modifier = Modifier.padding(top = Spacing.sm),
                    )
                }
            }
        }
        PrimaryButton(
            text = stringResource(R.string.import_preview_action),
            onClick = onImport,
            modifier = Modifier
                .padding(horizontal = Spacing.xl, vertical = Spacing.lg)
                .navigationBarsPadding(),
        )
    }
}

/** Mosaico de portadas con esquinas redondeadas; sin portadas muestra una nota sobre fondo gris. */
@Composable
private fun MosaicTile(
    covers: List<String>,
    size: Dp,
    radius: Dp,
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
) {
    val shape = RoundedCornerShape(radius)
    CoverMosaic(
        covers = covers,
        modifier = modifier
            .size(size)
            .then(if (elevated) Modifier.shadow(16.dp, shape) else Modifier)
            .clip(shape)
            .background(CardColor),
        placeholder = {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Hint,
                modifier = Modifier.size(size / 3),
            )
        },
    )
}

/** Fila de 52dp: portada de 40dp (gris con nota si no hay), título, subtítulo y un indicador opcional a la derecha. */
@Composable
private fun SongRow(
    title: String,
    subtitle: String,
    coverUrl: String?,
    modifier: Modifier = Modifier,
    subtitleColor: Color = Secondary,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val shape = RoundedCornerShape(Radius.sm)
        Box(
            modifier = Modifier.size(40.dp).clip(shape).background(CardColor),
            contentAlignment = Alignment.Center,
        ) {
            if (coverUrl != null) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Hint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.width(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Primary,
                fontSize = TextSize.md,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = subtitleColor,
                fontSize = TextSize.sm,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(Spacing.md))
            trailing()
        }
    }
}

private const val LIVE_ROWS_LIMIT = 8

@Composable
private fun ImportingStep(
    preview: ImportPreview,
    progress: Int,
    items: List<ImportTrackStatus>,
    modifier: Modifier = Modifier,
) {
    val total = preview.tracks.size
    val fraction by animateFloatAsState(
        targetValue = if (total == 0) 0f else progress.toFloat() / total,
        label = "import_progress",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xl)
            .padding(top = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = stringResource(R.string.import_importing),
            color = Primary,
            fontSize = TextSize.xxl,
            fontWeight = FontWeight.ExtraBold,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(IconCircle),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(VintTheme.colors.accent),
            )
        }
        Text(
            text = stringResource(R.string.import_importing_progress, progress, total, preview.title),
            color = Secondary,
            fontSize = TextSize.md,
        )
        Spacer(Modifier.height(Spacing.xs))
        // Las últimas 8 canciones procesadas, la más reciente arriba.
        items.takeLast(LIVE_ROWS_LIMIT).asReversed().forEach { status ->
            key(status.index) {
                val missing = status.state == ImportItemState.NotFound
                SongRow(
                    title = status.track.title,
                    subtitle = if (missing) stringResource(R.string.import_not_found_row) else status.track.artist,
                    coverUrl = status.coverUrl,
                    subtitleColor = if (missing) NotFoundIcon else Secondary,
                    trailing = { StatusIndicator(status.state) },
                )
            }
        }
    }
}

private val FoundIcon = Color(0xFF6EE7A0)
private val NotFoundIcon = Color(0xFFF08A8F)

/** Indicador de 22dp: círculo girando mientras busca, ✓ verde si la encontró, ✗ rojo si no. */
@Composable
private fun StatusIndicator(state: ImportItemState) {
    Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
        when (state) {
            ImportItemState.Searching -> CircularProgressIndicator(
                color = Secondary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
            ImportItemState.Found -> StatusCircle(Color(0xFF1F3A2A), Icons.Rounded.Check, FoundIcon)
            ImportItemState.NotFound -> StatusCircle(Color(0xFF3A1F22), Icons.Rounded.Close, NotFoundIcon)
        }
    }
}

@Composable
private fun StatusCircle(background: Color, icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier.fillMaxSize().clip(CircleShape).background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
    }
}

private const val MISSING_PREVIEW_LIMIT = 5

@Composable
private fun ResultStep(
    result: ImportResult,
    title: String,
    covers: List<String>,
    onOpenPlaylist: (Int) -> Unit,
    onImportAnother: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playlistId = result.playlistId
    var showAll by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xxl)
                .padding(top = if (playlistId != null) 40.dp else Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (playlistId != null) {
                ImportedSummary(result = result, title = title, covers = covers)
            } else {
                NothingFoundSummary()
            }
            if (result.notFound.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.xl))
                MissingTracksCard(
                    tracks = result.notFound,
                    showAll = showAll,
                    onShowAll = { showAll = true },
                )
            }
        }
        Column(
            modifier = Modifier
                .padding(horizontal = Spacing.xl, vertical = Spacing.lg)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (playlistId != null) {
                PrimaryButton(text = stringResource(R.string.import_result_view), onClick = { onOpenPlaylist(playlistId) })
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(role = Role.Button, onClick = onImportAnother)
                        .padding(horizontal = Spacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.import_result_another),
                        color = LabelColor,
                        fontSize = TextSize.md,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                PrimaryButton(text = stringResource(R.string.import_result_retry), onClick = onImportAnother)
            }
        }
    }
}

/** Mosaico de 168dp con la insignia ✓ y los textos de la playlist importada. */
@Composable
private fun ImportedSummary(result: ImportResult, title: String, covers: List<String>) {
    Box(modifier = Modifier.size(168.dp)) {
        MosaicTile(covers = covers, size = 168.dp, radius = 14.dp, elevated = true)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 12.dp, y = 12.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(FoundIcon)
                .border(4.dp, Background, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Background,
                modifier = Modifier.size(22.dp),
            )
        }
    }
    Spacer(Modifier.height(Spacing.xxxl))
    Text(
        text = stringResource(R.string.import_result_title),
        color = FoundIcon,
        fontSize = TextSize.md,
        fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(Spacing.sm))
    Text(
        text = title,
        color = Primary,
        fontSize = TextSize.xxl,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    Spacer(Modifier.height(Spacing.sm))
    Text(
        text = stringResource(R.string.import_result_in_library, result.found, result.total),
        color = Secondary,
        fontSize = TextSize.md,
        textAlign = TextAlign.Center,
    )
}

/** Ninguna canción se encontró: no se creó la playlist. */
@Composable
private fun NothingFoundSummary() {
    Box(
        modifier = Modifier.size(64.dp).clip(CircleShape).background(IconCircle),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = null,
            tint = Secondary,
            modifier = Modifier.size(32.dp),
        )
    }
    Spacer(Modifier.height(Spacing.xl))
    Text(
        text = stringResource(R.string.import_result_none),
        color = Primary,
        fontSize = TextSize.xxl,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun MissingTracksCard(tracks: List<ImportTrack>, showAll: Boolean, onShowAll: () -> Unit) {
    val visible = if (showAll) tracks else tracks.take(MISSING_PREVIEW_LIMIT)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(CardColor)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Text(
            text = stringResource(R.string.import_result_missing, tracks.size),
            color = LabelColor,
            fontSize = TextSize.md,
            fontWeight = FontWeight.ExtraBold,
        )
        visible.forEach { track ->
            Text(
                text = "${track.title} · ${track.artist}",
                color = Secondary,
                fontSize = TextSize.md,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!showAll && tracks.size > MISSING_PREVIEW_LIMIT) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clickable(role = Role.Button, onClick = onShowAll),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = stringResource(R.string.import_result_see_all),
                    color = LabelColor,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Abre la app del servicio si está instalada y, si no, su web. */
private fun openSource(context: android.content.Context, source: ImportSource) {
    val intent = context.packageManager.getLaunchIntentForPackage(source.appPackage)
        ?: Intent(Intent.ACTION_VIEW, Uri.parse(source.webUrl))
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
