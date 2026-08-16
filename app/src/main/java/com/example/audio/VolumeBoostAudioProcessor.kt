package com.example.audio

import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class VolumeBoostAudioProcessor : BaseAudioProcessor() {

    private var volumeMultiplier: Float = 1.0f
    
    // Smooth transition
    private var currentMultiplier: Float = 1.0f
    
    fun setVolumeBoost(boost: Float) {
        // limit to 0f .. 2.0f
        this.volumeMultiplier = boost.coerceIn(0f, 2.0f)
    }

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        // We only process 16-bit PCM for simplicity, ExoPlayer usually converts to 16-bit 
        // or floats. If it's not 16 bit, we can just pass it through or force ExoPlayer to provide 16-bit.
        if (inputAudioFormat.encoding != androidx.media3.common.C.ENCODING_PCM_16BIT) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val position = inputBuffer.position()
        val limit = inputBuffer.limit()
        val size = limit - position
        
        val buffer = replaceOutputBuffer(size)
        
        val alpha = 0.005f // smoothing factor for gain changes
        
        for (i in position until limit step 2) {
            currentMultiplier += (volumeMultiplier - currentMultiplier) * alpha
            
            var sample = inputBuffer.getShort(i).toFloat()
            sample *= currentMultiplier
            
            // Soft clipping (Limiter)
            if (sample > 32767f) {
                sample = 32767f
            } else if (sample < -32768f) {
                sample = -32768f
            }
            
            buffer.putShort(sample.toInt().toShort())
        }
        
        inputBuffer.position(inputBuffer.limit())
        buffer.flip()
    }
}
