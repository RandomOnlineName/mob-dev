package uk.ac.cardiff.alex.testaudio.core

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioRecord.STATE_INITIALIZED
import android.os.Process
import uk.ac.cardiff.alex.testaudio.ui.viewmodel.FrequenciesViewModel
import uk.ac.cardiff.alex.testaudio.features.RecorderSettings
import kotlin.math.abs

class RecorderService(private val viewModel: FrequenciesViewModel, val hasPermissionCallback: () -> Boolean, val requestPermissionsCallback: () -> Unit) {
    private var isThreadRunning: Boolean = false
    private var recordThread :Thread = Thread { transformThreadLoop() }
    private var recorder: AudioRecord? = null
    var settings: RecorderSettings = viewModel.settings.value
    private var fourierSize: Int = viewModel.settings.value.fourierSize//default: 1 shl 14
    private var sampleCount: Int = viewModel.settings.value.sampleCount//default: (1 shl 13) * 3  desc: the functions use two overlapping samples of fourierSize from within on sampleCount buffer
    private var soundBuffer: ShortArray = ShortArray(sampleCount)
    private var maxPeaks: Int = viewModel.settings.value.maxPeaks//default: 32   desc: maximum number of analysed frequencies before it is considered noise
    private var standardDeviationThreshold: Float = viewModel.settings.value.standardDeviationThreshold//default: 2f   desc: amount that peaks have to stand out in the signal


    @SuppressLint("MissingPermission")//If the permissions callback functions then permissions will be checked priory to using the microphone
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

    fun refreshSettings(settings: RecorderSettings){
        fourierSize = settings.fourierSize
        sampleCount = settings.sampleCount
        soundBuffer = ShortArray(sampleCount)
        maxPeaks = settings.maxPeaks
        standardDeviationThreshold = settings.standardDeviationThreshold
        this.settings = settings
    }

    fun activate() {
        synchronized(this) {
            if(viewModel.isRecordingActive.value)
                return
            viewModel.setIsRecording(true)
            if(hasPermissionCallback.invoke()){
                viewModel.isPreventedByPermissions.value = false
                if(!canRecorderRun()){
                    createRecorder()
                }
                start()
            }else{
                viewModel.isPreventedByPermissions.value = true
            }
        }
    }
    fun awake() {
        synchronized(this) {
            if (viewModel.isRecordingActive.value && hasPermissionCallback.invoke()) {
                viewModel.isPreventedByPermissions.value = false
                if(!canRecorderRun()){
                    createRecorder()
                }
                start()
            }
            if (!hasPermissionCallback.invoke()) {
                viewModel.isPreventedByPermissions.value = true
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
        if(recorder!!.state != STATE_INITIALIZED){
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
            synchronized(settings) {
                if (getAudio()) {
                    viewModel.updateFrequency(
                        analyseRecordedAudio(
                            fourierSize,
                            sampleCount,
                            getRecorder().sampleRate,
                            soundBuffer,
                            maxPeaks,
                            standardDeviationThreshold
                        )
                    )
                }
            }
        }
    }

    fun getAudio(): Boolean{
        if(!canRecorderRun())
            return false

        //samplesTaken is useful for debugging not used in final build since error cases generally return lists of 0 zeros for whatever reason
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