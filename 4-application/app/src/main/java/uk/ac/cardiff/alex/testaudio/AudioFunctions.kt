package uk.ac.cardiff.alex.testaudio

import android.util.Log
import com.github.psambit9791.jdsp.signal.peaks.FindPeak
import com.github.psambit9791.jdsp.signal.peaks.Peak
import org.apache.commons.math3.complex.Complex
import org.apache.commons.math3.stat.descriptive.moment.Mean
import org.apache.commons.math3.stat.descriptive.moment.StandardDeviation
import org.apache.commons.math3.transform.DftNormalization
import org.apache.commons.math3.transform.FastFourierTransformer
import org.apache.commons.math3.transform.TransformType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToInt

val A4Freq: Double = 440.0
val A4Degree: Int = 4*12+9
fun getFrequency(note: Int): Double {
    val a4Interval = A4Degree - note

    val frequency = 2.0.pow(a4Interval / 12.0) * A4Freq
    return frequency
}
public val noteNames = arrayOf("A","A#/B♭","B","C","C#/D♭","D","D#/E♭","E","F","F#/G♭","G","G#/A♭")
fun positiveModulo(i: Int, n: Int): Int {
    return (i % n + n) % n
}
fun positiveModulo(i: Double, n: Double): Double {
    return (i % n + n) % n
}

fun getNote(frequency: Double, ignoreOctave: Boolean): Triple<String, Double, Double>{
    val a4Ratio: Double = frequency / A4Freq
    val a4Interval: Double = log2(a4Ratio) * 12.0
    val a4IntervalRounded = round(a4Interval).toInt()
    val noteNumber: Double = A4Degree + a4Interval
    val octavePosition = a4IntervalRounded - positiveModulo(a4IntervalRounded - 3,  12)
    val octave: Int = 5 + floor((octavePosition) / 12.0).toInt()
    return Triple(noteNames[positiveModulo(a4IntervalRounded,  12)] + if (ignoreOctave) "" else octave, positiveModulo((a4Interval + 0.5), 1.0) - 0.5, noteNumber)
}

fun windowSamples(realSoundBuffer: DoubleArray) {
    realSoundBuffer.forEachIndexed { index, d ->
        realSoundBuffer[index] = d * (0.5*(1- cos(2 * PI * index.toDouble()/realSoundBuffer.size)))
    }
}

fun evaluateFundamental(freq: Double, peaks: IntArray, frequencies: DoubleArray, magnitudes: DoubleArray): Double{
    var total: Double = 0.0
    for (peak: Int in peaks) {
        val frequencyFraction: Double = frequencies[peak] / freq
        var decimalPart: Double = frequencyFraction - frequencyFraction.roundToInt()
//        if(frequencies[peak] <= freq){
//            decimalPart = 0.5
//        }
        total += abs(decimalPart) * magnitudes[peak] / max(log2(frequencyFraction), 1.0)
    }
    return total
}

private data class FrequencyDTO(public var index: Int, public var frequency: Double, public var magnitude: Double, public var noteName: String, public var centsOff: Double) {
}

fun analyseRecordedAudio(fourierSize: Int, sampleCount: Int, sampleRate: Int, soundBuffer: ShortArray, maxPeaks: Int): Double{
    var realSoundBuffer: DoubleArray = DoubleArray(fourierSize)
    var realSoundBuffer2: DoubleArray = DoubleArray(fourierSize)
    soundBuffer.forEachIndexed { index, sh ->
        run {
            if(index < fourierSize) {
                realSoundBuffer[index] =
                    (sh.toDouble() / (1L shl 15 /*signed 16-bit integer limit*/))
            }
        }
    }//normalise between -1 and 1
    soundBuffer.forEachIndexed { index, sh ->
        run {
            if(index >= (sampleCount - fourierSize)) {
                realSoundBuffer2[index - (sampleCount - fourierSize)] =
                    (sh.toDouble() / (1L shl 15 /*signed 16-bit integer limit*/))
            }
        }
    }//normalise between -1 and 1

    windowSamples(realSoundBuffer)
    windowSamples(realSoundBuffer2)

    var fft: FastFourierTransformer = FastFourierTransformer(DftNormalization.UNITARY)
    var fftResultArray: Array<Complex> = fft.transform(realSoundBuffer, TransformType.FORWARD)

    var fft2: FastFourierTransformer = FastFourierTransformer(DftNormalization.UNITARY)
    var fftResultArray2: Array<Complex> = fft2.transform(realSoundBuffer2, TransformType.FORWARD)

    var fftDoubleArray = DoubleArray(fourierSize/2) { i ->
        (fftResultArray[i].abs() + fftResultArray2[i].abs())/2
    }


    var fftFrequencyArray = DoubleArray(fourierSize/2) { i ->
        i.toDouble() * sampleRate.toDouble()/fourierSize.toDouble()
    }
    var realFrequencyBuffer: Array<FrequencyDTO> =
        Array<FrequencyDTO>(fourierSize/2) { i ->
            FrequencyDTO(i, i.toDouble() * sampleRate.toDouble()/fourierSize.toDouble(), fftResultArray[i].abs(), "NULL NOTE", Double.NaN)
        }

    realFrequencyBuffer.forEachIndexed { index, dTO ->
        val noteResults = getNote(dTO.frequency, false)
        dTO.noteName = noteResults.first
        dTO.centsOff = noteResults.second
    }

    val average: Mean = Mean()
    val mean: Double = average.evaluate(fftDoubleArray)

    val standardDeviation: StandardDeviation = StandardDeviation()
    val sd: Double = standardDeviation.evaluate(fftDoubleArray, mean)

    val peak: FindPeak = FindPeak(fftDoubleArray)
    val out: Peak = peak.detectPeaks()

    val peaks: IntArray = out.filterByWidth(
        out.filterByHeight(mean + sd * 2, null), 2.0, null
    )

    if(peaks.size > maxPeaks){
        return Double.NaN;
    }

    val fundamentalEstimate: Double = findFundamentalFromFourier(fftFrequencyArray, fftDoubleArray, sampleRate, fourierSize)
    val fundamentalNote = getNote(fundamentalEstimate, false)
    var displayText = fundamentalNote.first + (if (fundamentalNote.second >= 0) "+" else "") + "%.2f".format(fundamentalNote.second) + "\n"
    Log.d("", "length: " + peaks.size.toString())

    Log.d("notes", displayText)

    return fundamentalEstimate;
}

/*The area around each peak around which the note will be searched for (units: multiples of the fourier bin size)*/
private val binSearchMultiplier: Double = 2.0

private fun findFundamentalFromPeaks(peaks: IntArray, frequencies: DoubleArray, magnitudes: DoubleArray, sampleRate: Int, fourierSize: Int): Double{
    val binWidth = sampleRate.toDouble()/fourierSize.toDouble()
    var bestFitValue: Double = Double.POSITIVE_INFINITY
    var bestFitFrequency: Double = -1.0
    val builder: StringBuilder = StringBuilder()
    for (peakIndex in peaks) {
        builder.append("(")
            .append(frequencies[peakIndex])
            .append(",")
            .append(magnitudes[peakIndex])
            .append("),")
        var testFreq = frequencies[peakIndex] - binWidth/2 * binSearchMultiplier
        while(testFreq <= frequencies[peakIndex] + binWidth/2 * binSearchMultiplier) {
            val result: Double = evaluateFundamental(testFreq, peaks, frequencies, magnitudes)
            if(result < bestFitValue){
                bestFitValue = result
                bestFitFrequency = testFreq
            }

            testFreq += binWidth/100
        }
    }
    var peaksString: String = ""
    for(peak in peaks){
        peaksString += (frequencies[peak].toString() + ", ")
    }
    Log.d(
        "fit",
        "(" + bestFitFrequency.toString() + ", " + bestFitValue.toString() + ": " + peaks.size + " " + builder.toString()
    )
    return bestFitFrequency
}

private fun findFundamentalFromFourier(frequenciesArray: DoubleArray, magnitudesArray: DoubleArray, sampleRate: Int, fourierSize: Int): Double {
    val average: Mean = Mean()
    val mean: Double = average.evaluate(magnitudesArray)

    val standardDeviation: StandardDeviation = StandardDeviation()
    val sd: Double = standardDeviation.evaluate(magnitudesArray, mean)
    Log.d("sd", sd.toString())

    val peak: FindPeak = FindPeak(magnitudesArray)
    val out: Peak = peak.detectPeaks()

    val peaks: IntArray = out.filterByWidth(out.filterByHeight(mean + sd * 2, null), 2.0, null)
    return findFundamentalFromPeaks(peaks, frequenciesArray, magnitudesArray, sampleRate, fourierSize)
}