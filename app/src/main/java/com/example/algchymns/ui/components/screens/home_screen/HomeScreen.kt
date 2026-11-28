package com.example.algchymns.ui.components.screens.home_screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.algchymns.HymnViewModel
import com.example.algchymns.data.models.HymnEvent
import com.example.algchymns.data.remote.response_models.Hymn
import com.example.algchymns.ui.components.screens.home_screen.components.HomeScreenTopBar
import com.example.algchymns.ui.components.screens.home_screen.fragments.hymn_list_fragment.HymnListFragment
import com.example.algchymns.ui.components.screens.home_screen.fragments.hymn_search_fragment.HymnSearchFragment
import com.example.algchymns.ui.components.screens.home_screen.fragments.hymn_lyrics_fragment.HymnLyricsFragment
import com.example.algchymns.ui.components.screens.home_screen.fragments.hymn_search_fragment.models.HymnSearchFragmentState
import com.example.algchymns.ui.components.screens.home_screen.models.HomeFragmentsState
import com.example.algchymns.ui.components.screens.home_screen.models.HymnSyncState
import com.example.algchymns.ui.components.util.ObserveAsEvents
import com.example.algchymns.ui.components.util.PreviewColumn
import com.example.algchymns.ui.components.util.buttons.AppSnackBar
import com.example.algchymns.ui.components.util.buttons.AppSnackBarVisuals
import com.example.algchymns.ui.theme.colorDebit
import com.example.algchymns.ui.theme.colorLife
import com.example.algchymns.ui.theme.colorRaze
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

@Composable
fun HomeScreenRoot(
    hymnViewModel: HymnViewModel,
) {
    val hymnSyncState by hymnViewModel.hymnSyncState.collectAsState()
    val retryHymnsDownload = hymnViewModel::retryHymnsDownload

    val homeFragmentsState by hymnViewModel.homeFragmentsState.collectAsState()
    val hymnSearchFragmentState by hymnViewModel.hymnSearchFragmentState.collectAsState()


    val handleSearchFocusChange = hymnViewModel::handleSearchFocusChange
    val onNavBack = hymnViewModel::onNavBack
    val onHymnClick = hymnViewModel::onHymnClick

    val onSearchQueryChange = hymnViewModel::onSearchQueryChange

    val refreshHymns = hymnViewModel::refreshHymns
    val isRefreshingHymns by hymnViewModel.isRefreshingHymns.collectAsState()
    val refreshEventsFlow = remember {
        hymnViewModel.appEventsFlow
            .filterIsInstance<HymnEvent.RefreshEvent>()
    }

    val appUpdateUrl by hymnViewModel.appUpdateUrl.collectAsState()
    val uriHandler = LocalUriHandler.current

    val onUpdateApp: (() -> Unit)? = appUpdateUrl?.let { url ->
        { uriHandler.openUri(url) }
    }

    HomeScreen(
        hymnSyncState = hymnSyncState,
        homeFragmentsState = homeFragmentsState,
        onSearchQueryChange = onSearchQueryChange,
        retryHymnsDownload = retryHymnsDownload,
        navBack = onNavBack,
        handleSearchFocusChange = handleSearchFocusChange,
        onHymnClick = onHymnClick,
        hymnSearchFragmentState = hymnSearchFragmentState,
        refreshHymns = refreshHymns,
        isRefreshingHymns = isRefreshingHymns,
        refreshEventsFlow = refreshEventsFlow,
        onUpdateApp = onUpdateApp,
    )
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    hymnSyncState: HymnSyncState,
    homeFragmentsState: HomeFragmentsState,
    onSearchQueryChange: (String) -> Unit,
    navBack: () -> Unit,
    handleSearchFocusChange: (Boolean) -> Unit,
    onHymnClick: (Hymn) -> Unit,
    retryHymnsDownload: () -> Unit,
    hymnSearchFragmentState: HymnSearchFragmentState,
    refreshHymns: () -> Unit,
    isRefreshingHymns: Boolean,
    refreshEventsFlow: Flow<HymnEvent.RefreshEvent>,
    onUpdateApp: (() -> Unit)?,
) {

    Scaffold(
        topBar = {
            HomeScreenTopBar(
                homeFragmentsState = homeFragmentsState,
                onSearchQueryChange = onSearchQueryChange,
                navBack = navBack,
                handleSearchFocusChange = handleSearchFocusChange,
                onRefreshHymns = refreshHymns,
                onUpdateApp = onUpdateApp,
            )
        },
        containerColor = Color.Unspecified,
        modifier = modifier
            .fillMaxSize()
        ,
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter, // for error snackbar
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ,
        ) {
            val snackBarHostState = remember {
                SnackbarHostState()
            }

            val scope = rememberCoroutineScope()

            ObserveAsEvents(
                flow = refreshEventsFlow
            ) { event ->
                when (event) {
                    HymnEvent.RefreshEvent.Success -> {
                        scope.launch {
                            snackBarHostState.showSnackbar(
                                AppSnackBarVisuals(
                                    message = "refreshed.",
                                    bgColor = colorRaze,
                                    textColor = colorLife,
                                )
                            )
                        }
                    }
                    is HymnEvent.RefreshEvent.Failed -> {
                        scope.launch {
                            snackBarHostState.showSnackbar(
                                AppSnackBarVisuals(
                                    message = event.message,
                                    bgColor = colorDebit,
                                    textColor = colorLife,
                                )
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
            ) {
                when(homeFragmentsState) {
                    HomeFragmentsState.HymnList -> {
                        HymnListFragment(
                            hymnSyncState = hymnSyncState,
                            retryHymnsDownload = retryHymnsDownload,
                            isRefreshingHymns = isRefreshingHymns,
                            onHymnClick = onHymnClick,
                        )
                    }

                    HomeFragmentsState.HymnSearch -> {
                        HymnSearchFragment(
                            hymnSearchFragmentState = hymnSearchFragmentState,
                            onHymnClick = onHymnClick,
                        )
                    }

                    is HomeFragmentsState.HymnLyrics -> {
                        HymnLyricsFragment(
                            hymn = homeFragmentsState.hymn
                        )
                    }
                }
            }
            SnackbarHost(
                hostState = snackBarHostState,
                snackbar = { data ->
                    val visuals = data.visuals as? AppSnackBarVisuals
                    AppSnackBar(
                        text = data.visuals.message,
                        bgColor = visuals?.bgColor,
                        textColor = visuals?.textColor,
                        modifier = Modifier
                            .padding(
                                top = 16.dp,
                            )
                    )
                }
            )
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    PreviewColumn {
        val onSearchQueryChange: (String) -> Unit = {}
//        HomeScreen(
//            onSearchQueryChange = onSearchQueryChange,
//        )
    }
}