package com.play.calculator.go.ui.home

sealed interface UiEvent {
    data class ShowToast(val message: String) : UiEvent
}
