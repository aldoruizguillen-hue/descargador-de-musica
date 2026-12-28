package com.sonidolibre.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sonidolibre.app.data.LocalMusicRepository
import com.sonidolibre.app.data.MusicDownloader
import com.sonidolibre.app.data.SampleCatalog
import com.sonidolibre.app.model.AppTab
import com.sonidolibre.app.model.LocalTrack
import com.sonidolibre.app.model.RemoteTrack
import com.sonidolibre.app.player.AudioPlayerManager
import com.sonidolibre.app.player.PlaybackState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MusicUiState(
    val selectedTab: AppTab = AppTab.DOWNLOAD,
    val urlInput: String = "",
    val titleInput: String = "",
    val catalog: List<RemoteTrack> = SampleCatalog.tracks,
    val localTracks: List<LocalTrack> = emptyList(),
    val isLoadingLibrary: Boolean = false,
    val hasAudioPermission: Boolean = false
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val downloader = MusicDownloader(application.applicationContext)
    private val repository = LocalMusicRepository(application.applicationContext)
    private val playerManager = AudioPlayerManager(application.applicationContext, viewModelScope)

    private val _uiState = MutableStateFlow(MusicUiState())
    val uiState: StateFlow<MusicUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = playerManager.state

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun selectTab(tab: AppTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
        if (tab == AppTab.LIBRARY && _uiState.value.hasAudioPermission) {
            refreshLibrary()
        }
    }

    fun onUrlChanged(value: String) {
        _uiState.value = _uiState.value.copy(urlInput = value)
    }

    fun onTitleChanged(value: String) {
        _uiState.value = _uiState.value.copy(titleInput = value)
    }

    fun onAudioPermissionResult(granted: Boolean) {
        _uiState.value = _uiState.value.copy(hasAudioPermission = granted)
        if (granted) {
            refreshLibrary()
        }
    }

    fun startDirectDownload() {
        val url = _uiState.value.urlInput.trim()
        val title = _uiState.value.titleInput.trim()
        downloadTrack(url, title.ifBlank { null }, clearInputs = true)
    }

    fun downloadCatalogTrack(track: RemoteTrack) {
        downloadTrack(track.downloadUrl, "${track.artist} - ${track.title}", clearInputs = false)
    }

    private fun downloadTrack(url: String, title: String?, clearInputs: Boolean) {
        viewModelScope.launch {
            try {
                downloader.enqueueDownload(url, title)
                if (clearInputs) {
                    _uiState.value = _uiState.value.copy(urlInput = "", titleInput = "")
                }
                _messages.emit("Descarga iniciada. Revisa tus notificaciones o la pestaña Mi Música.")
            } catch (e: Exception) {
                _messages.emit(e.message ?: "No se pudo iniciar la descarga.")
            }
        }
    }

    fun refreshLibrary() {
        if (!_uiState.value.hasAudioPermission) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingLibrary = true)
            val tracks = repository.loadAudioTracks()
            _uiState.value = _uiState.value.copy(
                localTracks = tracks,
                isLoadingLibrary = false
            )
        }
    }

    fun playLocalTrack(track: LocalTrack) {
        playerManager.playTrack(track)
    }

    fun togglePlayPause() {
        playerManager.togglePlayPause()
    }

    fun seekTo(positionMs: Long) {
        playerManager.seekTo(positionMs)
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
