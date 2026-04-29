package uk.ac.cardiff.alex.testaudio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioRecord.STATE_INITIALIZED
import android.os.Process
import android.util.Log
import com.github.psambit9791.jdsp.signal.peaks.FindPeak
import com.github.psambit9791.jdsp.signal.peaks.Peak
import org.apache.commons.math3.complex.Complex
import org.apache.commons.math3.stat.descriptive.moment.Mean
import org.apache.commons.math3.stat.descriptive.moment.StandardDeviation
import org.apache.commons.math3.transform.DftNormalization
import org.apache.commons.math3.transform.FastFourierTransformer
import org.apache.commons.math3.transform.TransformType
import kotlin.math.abs

class RecorderService(private val viewModel: FrequenciesViewModel, val hasPermissionCallback: () -> Boolean, val requestPermissionsCallback: () -> Unit) {
    private var isThreadRunning: Boolean = false
    private var recordThread :Thread = Thread { transformThreadLoop() }
    private var recorder: AudioRecord? = null
    private val fourierSize: Int = 1 shl 14
    private val sampleCount: Int = (1 shl 13) * 3//the functions use two overlapping samples of fourierSize from within on sampleCount buffer
    private val soundBuffer: ShortArray = ShortArray(sampleCount)
    private val maxPeaks: Int = 32//maximum number of analysed frequencies before it is considered noise

    @SuppressLint("MissingPermission")//If the permissions callback functions then permissions will be check priory to using the microphone
    fun createRecorder(){
        if(!hasPermissionCallback.invoke()){
            throw IllegalStateException("create recorder was called before permissions were checked")
        }
        var builder : AudioRecord.Builder = AudioRecord.Builder()
        builder.setAudioFormat(
            AudioFormat.Builder()
                .setChannelMask(AudioFormat.CHANNEL_IN_DEFAULT)
                .setEncoding(AudioFormat.ENCODING_DEFAULT)
                .setSampleRate(44100)
                .build()
        )
        builder.setPrivacySensitive(false)
        recorder = builder.build()//A warning is generated but permissions are checked beforehand through the callback
    }

    fun activate() {
        synchronized(this) {
            if(viewModel.isRecordingActive.value)
                return
            viewModel.setIsRecording(true)
            if(hasPermissionCallback.invoke()){
                if(!canRecorderRun()){
                    createRecorder()
                }
                start()
            }
        }
    }
    fun awake() {
        synchronized(this) {
            if (viewModel.isRecordingActive.value && hasPermissionCallback.invoke()) {
                if(!canRecorderRun()){
                    createRecorder()
                }
                start()
            }
        }
    }

    fun deactivate() {
        synchronized(this) {
            if (!viewModel.isRecordingActive.value)
                return
            viewModel.setIsRecording(false)
            stop()
        }
    }
    fun suspend(){
        synchronized(this) {
            stop()
        }
    }

    private fun start(){
        if(isThreadRunning)
            return
        isThreadRunning = true
        recordThread = Thread{transformThreadLoop()}
        recordThread.start()
        getRecorder().startRecording()
    }
    private fun stop(){
        if(!isThreadRunning)
            return
        isThreadRunning = false
        if(getRecorder().state == STATE_INITIALIZED) {
            getRecorder().stop()
        }
        if(recordThread.isAlive){
            recordThread.join(1000)
        }
    }

    public fun canRecorderRun(): Boolean{
        if(recorder == null){
            return false
        }
        if(recorder!!.state != AudioRecord.STATE_INITIALIZED){
            return false
        }
        if(recorder!!.recordingState != AudioRecord.RECORDSTATE_RECORDING){
            return false
        }
        return true
    }

    fun transformThreadLoop(){
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
        while (isThreadRunning) {
            if(getAudio()) {
                viewModel.updateFrequency(analyseRecordedAudio(fourierSize, sampleCount, getRecorder().sampleRate,soundBuffer, maxPeaks))
            }
        }
    }

    fun getAudio(): Boolean{
        if(!canRecorderRun())
            return false

        val samplesTaken: Int = getRecorder().read(soundBuffer, 0, fourierSize, AudioRecord.READ_BLOCKING)
        if(soundBuffer.sumOf { item-> abs(item.toInt()) } == 0){
            resetRecorder()
            return false
        }
        return true
    }

    fun resetRecorder() {
        synchronized(this) {
            if (recorder == null)
                return
            getRecorder().release()

            if (!hasPermissionCallback.invoke()) {
                requestPermissionsCallback.invoke()
                return
            }

            Thread {
                suspend()
                createRecorder()
                awake()
            }.start()
        }
    }

    fun getViewModel(): FrequenciesViewModel {
        return viewModel
    }

    private fun getRecorder(): AudioRecord{
        return recorder!!
    }
}