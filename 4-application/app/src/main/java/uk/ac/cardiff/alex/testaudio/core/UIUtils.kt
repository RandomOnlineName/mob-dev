package uk.ac.cardiff.alex.testaudio.core

import uk.ac.cardiff.alex.testaudio.data.repo.Routine
import kotlin.Int

/**
 * returns random string and index into noteNames array which is the requested note
 */
data class FormatedTemplateText(val outputText: String, val scaleDegreeRange: Pair<Int, Int>, val scaleRootRange: Pair<Int, Int>, val randomGuitarStringRange: Pair<Int, Int>){
    val rangesList: List<Pair<Int, Int>> = listOf(scaleDegreeRange, scaleRootRange, randomGuitarStringRange)
}

val positionNames: List<String> = listOf("1st","2nd","3rd","4th","5th","6th","7th","8th","9th","10th","11th","12th")
val stringNames: List<String> = listOf("Low E", "A", "D", "G", "B", "High E")
fun getTemplatedTextAndNote(routine: Routine, randomScaleDegree: Int, randomRoot: Int, randomGuitarString: Int, isRandom: Boolean): FormatedTemplateText{
    var output: String = routine.template
    val numberReplaceLocation = output.indexOf("\${number}")
    output = output.replace("\${number}", positionNames[randomScaleDegree])
    val scaleReplaceLocation = output.indexOf("\${scale}")
    output = output.replace("\${scale}", noteNames[randomRoot])
    val stringReplaceLocation = output.indexOf("\${string}")
    output = output.replace("\${string}", if (isRandom) stringNames[randomGuitarString] else "any")
    return FormatedTemplateText(
        output,
        scaleDegreeRange = Pair(
            numberReplaceLocation,
            numberReplaceLocation + positionNames[randomScaleDegree].length
        ),
        scaleRootRange = Pair(
            scaleReplaceLocation,
            scaleReplaceLocation + noteNames[randomRoot].length
        ),
        randomGuitarStringRange = Pair(
            stringReplaceLocation,
            stringReplaceLocation + (if (isRandom) stringNames[randomGuitarString] else "any").length
        )
    )
}

fun getOrderedTextAndNote(routine: Routine, noteNumber: Int, root: Int): Pair<String, Int>{
    var output: String = routine.template
    val nextNote: Int = noteNumber
    output = output.replace("\${number}", positionNames[nextNote])
    output = output.replace("\${scale}", noteNames[root])
    output = output.replace("\${string}", "any")
    return Pair(output, (root + routine.offsets[nextNote]) % 12)
}
