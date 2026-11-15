package com.example.algchymns.data.models

interface AppEvent

sealed interface HymnEvent : AppEvent {
    sealed interface RefreshEvent : HymnEvent {
        data object Success : RefreshEvent
        data class Failed(
            val message: String
        ) : RefreshEvent
    }
}