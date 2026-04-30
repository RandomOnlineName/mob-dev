package uk.ac.cardiff.alex.testaudio.data.repo

enum class Duration(val count: Int, val optionsName: String) {
    SECONDS_15(15, "15s"),
    SECONDS_30(30, "30s"),
    MINUTES_1(60, "60s"),
    MINUTES_2(120, "2m")
}