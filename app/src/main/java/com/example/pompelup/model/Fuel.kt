package com.example.pompelup.model

import androidx.annotation.StringRes
import com.example.pompelup.R

enum class Fuel(
    @StringRes val labelRes: Int,
    val apiName: String
) {
    GAZOLE(R.string.fuel_gazole, "Gazole"),
    E10(R.string.fuel_e10, "E10"),
    SP95(R.string.fuel_sp95, "SP95"),
    SP98(R.string.fuel_sp98, "SP98"),
    E85(R.string.fuel_e85, "E85"),
    GPLC(R.string.fuel_gplc, "GPLc");

    // Prix de ce carburant dans la station, ou null s'il est absent ou en rupture
    fun getPrice(station: Station): Double? {

        // L'API renvoie les ruptures dans un seul texte, par exemple "SP95;E85;GPLc"
        val ruptures = listOfNotNull(station.ruptureTemporaire, station.ruptureDefinitive).flatMap {
            it.split(";")
        }

        if (ruptures.any {
                it.trim().equals(apiName, ignoreCase = true)
            }) {
            return null
        }

        return when (this) {
            GAZOLE -> station.gazole
            E10 -> station.e10
            SP95 -> station.sp95
            SP98 -> station.sp98
            E85 -> station.e85
            GPLC -> station.gplc
        }
    }
}