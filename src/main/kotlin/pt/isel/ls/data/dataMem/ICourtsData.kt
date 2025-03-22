package pt.isel.ls.data.dataMem

import pt.isel.ls.webApi.model.COURT


interface ICourtsData {

    fun newCourt(name: String, cid: Int): Int

    fun getInfoOfACourt (crid: Int):COURT?

    fun getTheCourtsInAGivenClub(cid: Int): List<COURT>?
}