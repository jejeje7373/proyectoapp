package com.example.myapplication.model

import android.media.audiofx.Visualizer
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlin.math.hypot

class VisualizerHelper(private val audioSessionId: Int) {

    private var visualizer: Visualizer? = null

    var beatScale by mutableFloatStateOf(1.0f)
        private set

    var beatFlashAlpha by mutableFloatStateOf(0.4f)
        private set

    var isEnabled by androidx.compose.runtime.mutableStateOf(false)
        private set

    fun enable() {
        if (isEnabled || audioSessionId <= 0) return
        try {
            visualizer = Visualizer(audioSessionId).apply {
                captureSize = Visualizer.getCaptureSizeRange()[1]
                setDataCaptureListener(
                    object : Visualizer.OnDataCaptureListener {
                        override fun onWaveFormDataCapture(
                            visualizer: Visualizer?,
                            waveform: ByteArray?,
                            samplingRate: Int
                        ) {
                            if (waveform != null && waveform.isNotEmpty()) {
                                procesarOndaWaveform(waveform)
                            }
                        }

                        override fun onFftDataCapture(
                            visualizer: Visualizer?,
                            fft: ByteArray?,
                            samplingRate: Int
                        ) {
                            if (fft != null && fft.size >= 16) {
                                procesarFftFrecuenciasBajas(fft)
                            }
                        }
                    },
                    Visualizer.getMaxCaptureRate() / 2,
                    true,
                    true
                )
                enabled = true
            }
            isEnabled = true
            Log.d("NEXTGEN_VISUALIZER", "VisualizerHelper activado exitosamente (SessionId: $audioSessionId)")
        } catch (e: Exception) {
            Log.e("NEXTGEN_VISUALIZER", "Aviso activando Visualizer (SessionId: $audioSessionId): ${e.message}")
            isEnabled = false
            beatScale = 1.0f
            beatFlashAlpha = 0.5f
        }
    }

    private fun procesarOndaWaveform(waveform: ByteArray) {
        var energy = 0f
        for (b in waveform) {
            val amplitude = (b.toInt() and 0xFF) - 128
            energy += (amplitude * amplitude).toFloat()
        }
        val avgEnergy = energy / waveform.size
        val normalizedEnergy = (avgEnergy / 1800.0f).coerceIn(0.0f, 1.0f)
        beatFlashAlpha = 0.35f + (normalizedEnergy * 0.65f)
    }

    private fun procesarFftFrecuenciasBajas(fft: ByteArray) {
        var sumMagnitude = 0f
        val startBin = 1
        val endBin = 6

        for (i in startBin..endBin) {
            val r = fft[i * 2].toFloat()
            val im = fft[i * 2 + 1].toFloat()
            sumMagnitude += hypot(r, im)
        }

        val avgBass = sumMagnitude / (endBin - startBin + 1)
        val normalizedBass = (avgBass / 85.0f).coerceIn(0.0f, 1.0f)

        val targetScale = 1.0f + (normalizedBass * 0.22f)
        beatScale += (targetScale - beatScale) * 0.45f
    }

    fun disable() {
        if (!isEnabled) return
        try {
            visualizer?.enabled = false
            visualizer?.release()
            visualizer = null
            isEnabled = false
            beatScale = 1.0f
            beatFlashAlpha = 0.4f
        } catch (e: Exception) {
            Log.e("NEXTGEN_VISUALIZER", "Aviso desactivando Visualizer: ${e.message}")
        }
    }

    fun release() {
        disable()
    }
}
