package com.example.algchymns

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.algchymns.data.db.hymn.toHymn
import com.example.algchymns.data.models.AppEvent
import com.example.algchymns.data.models.HymnEvent
import com.example.algchymns.data.remote.response_models.Hymn
import com.example.algchymns.data.repo.AlgcRepo
import com.example.algchymns.ui.components.screens.home_screen.fragments.hymn_search_fragment.models.HymnSearchFragmentState
import com.example.algchymns.ui.components.screens.home_screen.models.HomeFragmentsState
import com.example.algchymns.ui.components.screens.home_screen.models.HymnSyncState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class HymnViewModel(
    private val repo: AlgcRepo,
): ViewModel() {

    private val eventChannel = Channel<AppEvent>()
    val appEventsFlow = eventChannel.receiveAsFlow()

    private val _appUpdateUrl = MutableStateFlow<String?>(null)
    val appUpdateUrl: StateFlow<String?>
        get() = _appUpdateUrl

    private val _hymnSyncState = MutableStateFlow<HymnSyncState>(
        HymnSyncState.Idle
    )
    val hymnSyncState: StateFlow<HymnSyncState>
        get() = _hymnSyncState


    private val _homeFragmentsState = MutableStateFlow<HomeFragmentsState>(
        HomeFragmentsState.HymnList
    )
    val homeFragmentsState: StateFlow<HomeFragmentsState>
        get() = _homeFragmentsState

    private val _hymnSearchFragmentState = MutableStateFlow<HymnSearchFragmentState>(
        HymnSearchFragmentState.Idle
    )
    val hymnSearchFragmentState: StateFlow<HymnSearchFragmentState>
        get() = _hymnSearchFragmentState

    private val _isRefreshingHymns = MutableStateFlow(false)
    val isRefreshingHymns: StateFlow<Boolean>
        get() = _isRefreshingHymns

    fun onHymnClick(hymn: Hymn) {
        _homeFragmentsState.value = HomeFragmentsState.HymnLyrics(hymn)
    }

    fun handleSearchFocusChange(isSearchFocused: Boolean) {
        if (isSearchFocused) {
            _homeFragmentsState.value = HomeFragmentsState.HymnSearch
        }
    }

    fun onNavBack() {
        _homeFragmentsState.value = HomeFragmentsState.HymnList
        _hymnSearchFragmentState.value = HymnSearchFragmentState.Idle
    }

    init {
        viewModelScope.launch {
            val cachedHymns = repo.getCachedHymns()
            if (cachedHymns.isNotEmpty()) {
                _hymnSyncState.value = HymnSyncState.HymnsLoaded(
                    hymns = cachedHymns.map { it.toHymn() }
                )
            } else {
                downloadHymns()
            }
        }

        viewModelScope.launch {
            _appUpdateUrl.value = repo.getAppUpdateUrl()
        }
    }

    private fun downloadHymns() {
        viewModelScope.launch {
            _hymnSyncState.value = HymnSyncState.DownloadingHymns
            val downloadedHymns = repo.downloadHymns()

            _hymnSyncState.value = if (downloadedHymns == null) {
                HymnSyncState.HymnDownloadError
            } else {
                HymnSyncState.HymnsLoaded(
                    hymns = downloadedHymns.map{ it.toHymn() }
                )
            }
        }
    }

    fun retryHymnsDownload() = downloadHymns()

    suspend fun searchForHymns(query: String): List<Hymn> {
        val hymnEntities = repo.searchForHymns(query)
        val foundHymns = hymnEntities.map { it.toHymn() }
        return foundHymns
    }

    var hymnSearchJob: Job? = null
    fun onSearchQueryChange(query: String) {
        if (_homeFragmentsState.value == HomeFragmentsState.HymnSearch) {
            if (query.isEmpty()) {
                _hymnSearchFragmentState.value = HymnSearchFragmentState.Idle
            } else if (query.isNotBlank()) {
                hymnSearchJob?.cancel()
                hymnSearchJob = viewModelScope.launch {
                    _hymnSearchFragmentState.value = HymnSearchFragmentState.Searching

                    val foundHymns = searchForHymns(query)
                    if (foundHymns.isEmpty()) {
                        _hymnSearchFragmentState.value = HymnSearchFragmentState.NoSearchResults
                    } else {
                        _hymnSearchFragmentState.value = HymnSearchFragmentState.HasSearchResults(
                            searchResults = foundHymns
                        )
                    }
                }
            } else {
                _hymnSearchFragmentState.value = HymnSearchFragmentState.NoSearchResults
            }
        }
    }

    private var refreshJob: Job? = null
    fun refreshHymns() {
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            _isRefreshingHymns.value = true

            val refreshedHymns = repo.refreshHymns()

            if (refreshedHymns == null) {
                _isRefreshingHymns.value = false
                eventChannel.trySend(
                    HymnEvent.RefreshEvent.Failed(
                        "refresh failed, try again."
                    )
                )
                return@launch
            }

            _hymnSyncState.value = HymnSyncState.HymnsLoaded(
                hymns = refreshedHymns.map { it.toHymn() }
            )
            _isRefreshingHymns.value = false
            eventChannel.trySend(HymnEvent.RefreshEvent.Success)
        }
    }
}