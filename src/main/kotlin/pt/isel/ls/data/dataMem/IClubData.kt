package pt.isel.ls.data.dataMem

import CLUB
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST

interface IClubData {

    fun getClub(clubId: Int): CLUB?

    fun getAllClubs(): MutableList<CLUB>

    fun newClub(name: String, owner: Int ): Any

}