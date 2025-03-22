package pt.isel.ls.data.dataMem

import pt.isel.ls.webApi.model.CLUB


interface IClubData {

    fun getClub(clubId: Int): CLUB?

    fun getAllClubs(): MutableList<CLUB>

    fun newClub(name: String, owner: Int ): Any

}