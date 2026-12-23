package com.davidsimba.vintbeats.feature.onboarding.ui

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import androidx.compose.runtime.ReadOnlyComposable
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.davidsimba.vintbeats.core.common.VintCropImageContract
import com.davidsimba.vintbeats.core.common.VintCropImageContractOptions
import com.davidsimba.vintbeats.core.designsystem.components.avatar.Avatar
import com.davidsimba.vintbeats.core.designsystem.components.avatar.AvatarRobot
import com.davidsimba.vintbeats.core.designsystem.components.avatar.AvatarRobotOption
import com.davidsimba.vintbeats.core.designsystem.components.avatar.selectionRing
import com.davidsimba.vintbeats.core.designsystem.components.inputs.TextField
import com.davidsimba.vintbeats.core.model.Artist
import com.davidsimba.vintbeats.feature.onboarding.R

internal val ScreenBg: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.page
internal val White: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.ink
internal val Dark: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.page
internal val Muted: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.muted
internal val Soft: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.soft
internal val Dim: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.mutedDeep
internal val Track: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.raised
internal val Field: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.surface
private const val MIN_ARTISTS = 3

/** Bienvenida, Artistas, Para ti, Importar y Apoya y comparte. */
internal const val ONBOARDING_STEPS = 5

/** true si el usuario desactivó las animaciones del sistema (escala 0). */
@Composable
internal fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

@Composable
fun OnboardingScreen(
    onDone: () -> Unit,
    onOpenTerms: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {},
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val step by viewModel.step.collectAsStateWithLifecycle()

    val selected by viewModel.selected.collectAsStateWithLifecycle()
    val reduceMotion = rememberReduceMotion()

    BackHandler(enabled = step > 0) { viewModel.goBack() }

    AnimatedContent(
        targetState = step,
        transitionSpec = {
            if (reduceMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else if (targetState > initialState) {
                slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
            } else {
                slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
            }
        },
        label = "onboarding_step"
    ) { currentStep ->
        when (currentStep) {
            0 -> WelcomeStep(viewModel = viewModel)
            1 -> ArtistsStep(viewModel = viewModel)
            2 -> ForYouStep(artistNames = selected.map { it.name }, onBack = viewModel::goBack, onNext = viewModel::goNext)
            3 -> ImportStep(onBack = viewModel::goBack, onNext = viewModel::goNext)
            else -> SupportStep(
                onBack = viewModel::goBack,
                onFinish = { viewModel.complete(onDone) },
                onOpenTerms = onOpenTerms,
                onOpenPrivacy = onOpenPrivacy,
            )
        }
    }
}

/** Barra de progreso de [ONBOARDING_STEPS] segmentos: [filled] en acento y el resto en gris. */
@Composable
internal fun ProgressBar(filled: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.onboarding_progress, filled, ONBOARDING_STEPS)
    Row(
        modifier = modifier
            .height(4.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        repeat(ONBOARDING_STEPS) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(if (index < filled) VintTheme.colors.accent else Track)
            )
        }
    }
}

/** Botón principal de ancho completo: blanco activo, gris desactivado. */
@Composable
internal fun PrimaryButton(text: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(if (enabled) White else Track)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) Dark else Dim,
            fontSize = TextSize.lg,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun WelcomeStep(viewModel: OnboardingViewModel) {
    val name by viewModel.name.collectAsStateWithLifecycle()
    val photoPath by viewModel.photoPath.collectAsStateWithLifecycle()
    val robot by viewModel.robot.collectAsStateWithLifecycle()
    val usePhoto by viewModel.usePhoto.collectAsStateWithLifecycle()

    val cropImage = rememberLauncherForActivityResult(VintCropImageContract()) { result ->
        if (result.isSuccessful) {
            result.uriContent?.let { viewModel.onPhotoSelected(it) }
        }
    }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                cropImage.launch(
                    VintCropImageContractOptions(
                        uri = it,
                        cropImageOptions = CropImageOptions(
                            aspectRatioX = 1,
                            aspectRatioY = 1,
                            fixAspectRatio = true,
                            guidelines = CropImageView.Guidelines.ON,
                            activityBackgroundColor = 0xFF121212.toInt(),
                            toolbarColor = 0xFF121212.toInt(),
                            toolbarTitleColor = 0xFFFFFFFF.toInt(),
                            toolbarBackButtonColor = 0xFFFFFFFF.toInt(),
                            borderLineColor = 0xFFDD7733.toInt(),
                            borderCornerColor = 0xFFDD7733.toInt(),
                            guidelinesColor = 0x44DD7733,
                        ),
                    )
                )
            }
        },
    )
    val pickPhoto = {
        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .statusBarsPadding()
            .padding(horizontal = Spacing.xxl),
    ) {
        ProgressBar(filled = 1, modifier = Modifier.fillMaxWidth().padding(top = Spacing.xl))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.onboarding_welcome),
                color = White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 36.sp,
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.xxxl),
            )
            Text(
                text = stringResource(R.string.onboarding_welcome_subtitle),
                color = Muted,
                fontSize = TextSize.lg,
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
            )

            Spacer(Modifier.height(Spacing.xxxl))
            Avatar(
                photoPath = if (usePhoto) photoPath else null,
                photoVersion = 0L,
                robot = robot,
                size = 112.dp,
            )
            Spacer(Modifier.height(Spacing.xl))

            val groupDescription = stringResource(R.string.onboarding_avatar_group)
            Row(
                modifier = Modifier
                    .selectableGroup()
                    .semantics { contentDescription = groupDescription },
                horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                UploadOption(
                    photoPath = photoPath,
                    selected = usePhoto,
                    onClick = pickPhoto,
                )
                AvatarRobot.entries.forEach { option ->
                    AvatarRobotOption(
                        robot = option,
                        selected = !usePhoto && robot == option,
                        description = stringResource(R.string.onboarding_avatar_robot, option.displayName),
                        onClick = { viewModel.selectRobot(option) },
                    )
                }
            }
            Text(
                text = if (usePhoto) stringResource(R.string.onboarding_avatar_your_photo) else robot.displayName,
                color = Dim,
                fontSize = TextSize.sm,
                modifier = Modifier.padding(top = Spacing.md),
            )

            Spacer(Modifier.height(Spacing.xxxl))
            TextField(
                value = name,
                onValueChange = viewModel::onNameChange,
                label = stringResource(R.string.onboarding_name_question),
                placeholder = stringResource(R.string.onboarding_name_hint),
                borderColor = if (name.isNotBlank()) White else Track,
                fieldHeight = 54.dp,
                textSize = 17.sp,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { viewModel.goToArtists() }),
            )
            Spacer(Modifier.height(Spacing.xl))
        }

        PrimaryButton(
            text = stringResource(R.string.onboarding_continue),
            enabled = name.isNotBlank(),
            onClick = viewModel::goToArtists,
            modifier = Modifier.padding(top = Spacing.md, bottom = Spacing.xl).navigationBarsPadding(),
        )
    }
}

@Composable
private fun UploadOption(photoPath: String?, selected: Boolean, onClick: () -> Unit) {
    val description = stringResource(R.string.onboarding_avatar_upload)
    Box(
        modifier = Modifier
            .size(60.dp)
            .selectionRing(selected)
            .clip(CircleShape)
            .background(VintTheme.colors.surface)
            .drawBehind {
                if (!(selected && photoPath != null)) {
                    drawCircle(
                        color = Color(0xFF52525B),
                        radius = size.minDimension / 2 - 0.75.dp.toPx(),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
                        ),
                    )
                }
            }
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (selected && photoPath != null) {
            AsyncImage(
                model = java.io.File(photoPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Soft, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun ArtistsStep(viewModel: OnboardingViewModel) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val selected by viewModel.selected.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val missing = MIN_ARTISTS - selected.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = Spacing.sm, end = Spacing.xl, top = Spacing.sm),
            ) {
                IconButton(onClick = viewModel::goBack, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.onboarding_back),
                        tint = White,
                    )
                }
                ProgressBar(filled = 2, modifier = Modifier.weight(1f).padding(start = Spacing.xs))
            }

            Column(modifier = Modifier.padding(horizontal = Spacing.xl)) {
                Text(
                    text = stringResource(R.string.onboarding_pick_artists),
                    color = White,
                    fontSize = TextSize.xxxl,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = Spacing.xl),
                )
                Text(
                    text = stringResource(R.string.onboarding_pick_artists_subtitle),
                    color = Muted,
                    fontSize = TextSize.md,
                    modifier = Modifier.padding(top = Spacing.sm),
                )

                SelectionRow(selected = selected, onRemove = viewModel::toggleArtist)
                SearchBox(query = query, onQueryChange = viewModel::onQueryChange)
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    query.length < 2 -> EmptySearchState()
                    isLoading -> CircularProgressIndicator(
                        color = White,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    results.isEmpty() -> Text(
                        text = stringResource(R.string.onboarding_no_results, query),
                        color = Muted,
                        fontSize = TextSize.md,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = Spacing.xxxl),
                    )
                    else -> LazyColumn(contentPadding = PaddingValues(top = Spacing.xs, bottom = 120.dp)) {
                        items(results, key = { it.id }) { artist ->
                            ArtistRow(
                                artist = artist,
                                isSelected = selected.any { it.id == artist.id },
                                onClick = { viewModel.toggleArtist(artist) },
                            )
                        }
                    }
                }
            }
        }

        // Botón fijo con un desvanecido detrás para que la lista no se corte en seco.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, ScreenBg)))
                .padding(horizontal = Spacing.xl)
                .padding(top = Spacing.xxxl, bottom = Spacing.xl)
                .navigationBarsPadding(),
        ) {
            PrimaryButton(
                text = if (missing > 0) {
                    stringResource(R.string.onboarding_pick_more, missing)
                } else {
                    stringResource(R.string.onboarding_continue)
                },
                enabled = missing <= 0,
                onClick = viewModel::goNext,
            )
        }
    }
}

/** Tres círculos con los últimos artistas elegidos y el contador a la derecha. */
@Composable
private fun SelectionRow(selected: List<Artist>, onRemove: (Artist) -> Unit) {
    val outlineColor = VintTheme.colors.outline
    val visible = selected.takeLast(MIN_ARTISTS)
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(MIN_ARTISTS) { index ->
            val artist = visible.getOrNull(index)
            Box(modifier = Modifier.padding(end = Spacing.md).size(52.dp)) {
                if (artist == null) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .drawBehind {
                                drawCircle(
                                    color = outlineColor,
                                    radius = size.minDimension / 2 - 0.75.dp.toPx(),
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(5.dp.toPx(), 4.dp.toPx())
                                        ),
                                    ),
                                )
                            }
                    )
                } else {
                    AsyncImage(
                        model = artist.thumbnailUrl,
                        contentDescription = artist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().clip(CircleShape).background(Track),
                    )
                    val removeDescription = stringResource(R.string.onboarding_remove_artist, artist.name)
                    // Área táctil de 44dp alrededor de la "x" visible de 20dp.
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 14.dp, y = (-14).dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { onRemove(artist) }
                            .semantics { contentDescription = removeDescription },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier.size(20.dp).background(VintTheme.colors.outline, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Close, null, tint = White, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        val enough = selected.size >= MIN_ARTISTS
        Text(
            text = if (enough) {
                stringResource(R.string.onboarding_count_chosen, selected.size)
            } else {
                stringResource(R.string.onboarding_count_of, selected.size, MIN_ARTISTS)
            },
            color = if (enough) VintTheme.colors.accent else Muted,
            fontSize = TextSize.md,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SearchBox(query: String, onQueryChange: (String) -> Unit) {
    val hasText = query.isNotEmpty()
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = TextStyle(color = White, fontSize = TextSize.lg, fontWeight = FontWeight.Medium),
        cursorBrush = SolidColor(White),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(Field)
                    .border(1.5.dp, if (hasText) White else Color.Transparent, RoundedCornerShape(Radius.md))
                    .padding(horizontal = Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Muted, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Spacing.md))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (!hasText) {
                        Text(
                            text = stringResource(R.string.onboarding_search_placeholder),
                            color = Dim,
                            fontSize = TextSize.lg,
                        )
                    }
                    inner()
                }
            }
        },
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.lg),
    )
}

@Composable
private fun EmptySearchState() {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(64.dp).background(Field, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = Muted, modifier = Modifier.size(28.dp))
        }
        Text(
            text = stringResource(R.string.onboarding_empty_title),
            color = White,
            fontSize = TextSize.lg,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.lg),
        )
        Text(
            text = stringResource(R.string.onboarding_empty_body),
            color = Muted,
            fontSize = TextSize.md,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.sm),
        )
    }
}

@Composable
private fun ArtistRow(artist: Artist, isSelected: Boolean, onClick: () -> Unit) {
    val state = stringResource(
        if (isSelected) R.string.onboarding_state_selected else R.string.onboarding_state_not_selected
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { stateDescription = state }
            .padding(horizontal = Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = artist.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(52.dp).clip(CircleShape).background(Track),
        )
        Column(modifier = Modifier.weight(1f).padding(horizontal = Spacing.lg)) {
            Text(
                text = artist.name,
                color = White,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.onboarding_artist_label),
                color = Muted,
                fontSize = TextSize.sm,
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .then(
                    if (isSelected) Modifier.background(VintTheme.colors.accent, CircleShape)
                    else Modifier.border(1.5.dp, Color(0xFF52525B), CircleShape)
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isSelected) Icons.Rounded.Check else Icons.Rounded.Add,
                contentDescription = null,
                tint = if (isSelected) Color.White else Soft,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
