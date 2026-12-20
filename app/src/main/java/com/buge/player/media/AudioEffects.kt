package com.buge.player.media

import android.media.audiofx.Equalizer
import com.buge.player.data.EqualizerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AudioEffects {
    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()
    private var equalizer: Equalizer? = null
    private var sessionId: Int = 0

    @Synchronized
    fun attach(id: Int) {
        if (id <= 0) return
        if (equalizer != null && sessionId == id) return
        val previous = equalizer
        runCatching {
            previous?.setEnabled(false)
            previous?.release()
        }
        equalizer = null
        sessionId = 0
        runCatching {
            val created = Equalizer(0, id)
            created.setEnabled(true)
            equalizer = created
            sessionId = id
            _state.value = buildState(created, null)
        }.onFailure {
            _state.value = EqualizerState()
        }
    }

    @Synchronized
    fun setPreset(index: Int) {
        val current = equalizer ?: return
        runCatching {
            current.usePreset(index.toShort())
            _state.value = buildState(current, index)
        }
    }

    @Synchronized
    fun setBand(index: Int, level: Int) {
        val current = equalizer ?: return
        runCatching {
            val state = _state.value
            val clamped = level.coerceIn(state.minLevel, state.maxLevel)
            current.setBandLevel(index.toShort(), clamped.toShort())
            val bands = (0 until current.numberOfBands.toInt()).map { current.getBandLevel(it.toShort()).toInt() }
            _state.value = state.copy(currentPreset = -1, bandLevels = bands)
        }
    }

    @Synchronized
    fun release() {
        runCatching {
            equalizer?.setEnabled(false)
            equalizer?.release()
        }
        equalizer = null
        sessionId = 0
        _state.value = EqualizerState()
    }

    private fun buildState(current: Equalizer, presetIndex: Int?): EqualizerState {
        val presets = (0 until current.numberOfPresets.toInt()).map { current.getPresetName(it.toShort()) }
        val bands = (0 until current.numberOfBands.toInt()).map { current.getBandLevel(it.toShort()).toInt() }
        val range = current.getBandLevelRange()
        return EqualizerState(
            supported = true,
            presetNames = presets,
            currentPreset = presetIndex ?: -1,
            bandLevels = bands,
            minLevel = range[0].toInt(),
            maxLevel = range[1].toInt()
        )
    }
}
