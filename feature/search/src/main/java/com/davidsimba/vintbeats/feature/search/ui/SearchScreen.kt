package com.davidsimba.vintbeats.feature.search.ui

import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import com.davidsimba.vintbeats.core.ui.ProfileAvatar
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.model.PlaylistSummary
import com.davidsimba.vintbeats.feature.search.ui.components.CategorySheetContent
import com.davidsimba.vintbeats.feature.search.ui.components.SearchInput
import com.davidsimba.vintbeats.feature.search.ui.components.exploreGrid
import com.davidsimba.vintbeats.feature.search.R

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SearchScreen(
    onSearchTap: () -> Unit,
    onPlaylistSelected: (PlaylistSummary) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val categorySheet by viewModel.categorySheet.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (categorySheet !is CategorySheetState.Hidden) {
        ModalBottomSheet(
            onDismissRequest = viewModel::closeCategory,
            sheetState = sheetState,
            containerColor = VintTheme.colors.page
        ) {
            CategorySheetContent(
                state = categorySheet,
                onPlaylistSelected = { playlist ->
                    viewModel.closeCategory()
                    onPlaylistSelected(playlist)
                }
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(VintTheme.colors.page).statusBarsPadding()) {
        // Padding inferior amplio para que el mini player y la barra no tapen la última fila.
        LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.lg, bottom = Spacing.lg)
                ) {
                    ProfileAvatar()
                    Spacer(Modifier.width(Spacing.md))
                    Text(
                        text = stringResource(R.string.search_title),
                        color = VintTheme.colors.ink,
                        fontSize = TextSize.xxxl,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            stickyHeader {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VintTheme.colors.page)
                        .padding(horizontal = Spacing.xl, vertical = Spacing.sm)
                ) {
                    SearchInput(
                        query = "",
                        onQueryChange = {},
                        onClick = onSearchTap,
                    )
                }
            }
            exploreGrid(
                categories = categories,
                onCategoryClick = viewModel::openCategory
            )
        }
    }
}
