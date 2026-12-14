package com.braukalender.app.model

import com.braukalender.app.data.BeerEntity
import java.time.LocalDate
import kotlin.math.roundToLong

object BrewCalc {

    fun brewDate(beer: BeerEntity): LocalDate = LocalDate.ofEpochDay(beer.brewDateEpochDay)

    fun hauptgaerungUndKorrekturTage(beer: BeerEntity): Long =
        (beer.mainFermentationWeeks * 7 + beer.correctionDays).roundToLong()

    fun hauptgaerungTage(beer: BeerEntity): Long =
        (beer.mainFermentationWeeks * 7).roundToLong()

    fun abfuellTag(beer: BeerEntity): LocalDate =
        brewDate(beer).plusDays(hauptgaerungUndKorrekturTage(beer))

    fun kuehlschrankTag(beer: BeerEntity): LocalDate =
        abfuellTag(beer).plusDays((beer.roomMaturationWeeks * 7).roundToLong())

    fun trinkbereitTag(beer: BeerEntity): LocalDate =
        kuehlschrankTag(beer).plusDays((beer.fridgeMaturationWeeks * 7).roundToLong())

    fun gesamtTage(beer: BeerEntity): Long =
        (beer.mainFermentationWeeks * 7 + beer.correctionDays +
            beer.roomMaturationWeeks * 7 + beer.fridgeMaturationWeeks * 7).roundToLong()

    fun phaseAt(beer: BeerEntity, date: LocalDate): String {
        val brew = brewDate(beer)
        val hauptgaerungEnde = brew.plusDays(hauptgaerungTage(beer))
        val abfuell = abfuellTag(beer)
        val kuehl = kuehlschrankTag(beer)
        val trink = trinkbereitTag(beer)
        return when {
            date.isBefore(brew) -> "-"
            date.isEqual(brew) -> "BRAUTAG"
            date.isEqual(abfuell) -> "ABFÜLLEN"
            !date.isAfter(hauptgaerungEnde) -> "Hauptgärung"
            date.isBefore(abfuell) -> "Gär-Korrektur"
            !date.isAfter(kuehl) -> "Reifung Zimmer"
            date.isBefore(trink) -> "Kühlschrank"
            else -> "TRINKBEREIT"
        }
    }

    fun spezDichte(stammwuerze: Double, aktuell: Double): Double =
        1.001843 - 0.002318474 * stammwuerze - 0.000007775 * stammwuerze * stammwuerze -
            0.000000034 * stammwuerze * stammwuerze * stammwuerze +
            0.00574 * aktuell + 0.00003344 * aktuell * aktuell +
            0.000000086 * aktuell * aktuell * aktuell

    fun restextraktPlato(spezDichte: Double): Double = (spezDichte - 1) * 1000 / 4

    fun vergaerungsgrad(stammwuerze: Double, restextrakt: Double): Double =
        (stammwuerze - restextrakt) / stammwuerze

    fun alkoholVol(stammwuerze: Double, restextrakt: Double): Double =
        (stammwuerze - restextrakt) * 0.52

    fun abfuellStatus(aktuell: Double?, ziel: Double): String =
        if (aktuell != null && aktuell <= ziel + 0.2) "OK – Abfüllbereit" else "Noch warten"

    fun stabilitaetsCheck(c1: Double?, c2: Double?, c3: Double?): String =
        if (c1 != null && c1 == c2 && c2 == c3) "STABIL – Abfüllen OK" else "INSTABIL – Warten"
}
