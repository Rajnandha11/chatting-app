package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.BubbleShapeStyle
import com.example.data.model.ChatWallpaperStyle
import com.example.data.model.GlassThemePreset
import com.example.data.model.UserCustomization
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ThemeViewModel : ViewModel() {
    private val _customization = MutableStateFlow(UserCustomization())
    val customization = _customization.asStateFlow()

    fun setThemePreset(preset: GlassThemePreset) {
        _customization.update { it.copy(themePreset = preset) }
    }

    fun setBubbleShape(shape: BubbleShapeStyle) {
        _customization.update { it.copy(bubbleShape = shape) }
    }

    fun setWallpaper(wallpaper: ChatWallpaperStyle) {
        _customization.update { it.copy(wallpaper = wallpaper) }
    }

    fun setGlassTransparency(transparency: Float) {
        _customization.update { it.copy(glassTransparency = transparency.coerceIn(0.1f, 1f)) }
    }

    fun setBubbleGlowIntensity(intensity: Float) {
        _customization.update { it.copy(bubbleGlowIntensity = intensity.coerceIn(0f, 1f)) }
    }

    fun setFontScale(scale: Float) {
        _customization.update { it.copy(fontScale = scale) }
    }

    fun toggleHapticFeedback() {
        _customization.update { it.copy(hapticFeedbackEnabled = !it.hapticFeedbackEnabled) }
    }

    fun toggleSoundEffects() {
        _customization.update { it.copy(soundEffectsEnabled = !it.soundEffectsEnabled) }
    }

    fun toggleBiometricLock() {
        _customization.update { it.copy(biometricLockEnabled = !it.biometricLockEnabled) }
    }

    fun setDefaultDisappearingSeconds(seconds: Long) {
        _customization.update { it.copy(defaultDisappearingSeconds = seconds) }
    }

    fun resetToDefaults() {
        _customization.value = UserCustomization()
    }
}
