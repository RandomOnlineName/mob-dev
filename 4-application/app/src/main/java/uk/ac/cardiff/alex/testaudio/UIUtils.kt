package uk.ac.cardiff.alex.testaudio

import kotlin.random.Random

/**
 * returns random string and index into noteNames array which is the requested note
 */
val positionNames: List<String> = listOf("1st","2nd","3rd","4th","5th","6th","7th","8th","9th","10th","11th","12th")
val stringNames: List<String> = listOf("Low E", "A", "D", "G", "B", "High E")
fun getRandomisedTextAndNote(routine: Routine): Pair<String, Int>{
    var output: String = routine.template
    val randomRoot: Int = Random.nextInt(12)
    val randomNote: Int = Random.nextInt(routine.offsets.size)
    val randomGuitarString: Int = Random.nextInt(6)
    output = output.replace("\${number}", positionNames[randomNote])
    output = output.replace("\${scale}", noteNames[randomRoot])
    output = output.replace("\${string}", stringNames[randomGuitarString])
    return Pair(output, (randomRoot + routine.offsets[randomNote]) % 12)
}

fun getOrderedTextAndNote(routine: Routine, noteNumber: Int, root: Int): Pair<String, Int>{
    var output: String = routine.template
    val nextNote: Int = noteNumber
    output = output.replace("\${number}", positionNames[nextNote])
    output = output.replace("\${scale}", noteNames[root])
    output = output.replace("\${string}", "any")
    return Pair(output, (root + routine.offsets[nextNote]) % 12)
}
