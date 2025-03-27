package pt.isel.ls.data.dataMem

import pt.isel.ls.webApi.model.Court


interface ICourtsData {

    fun newCourt(name: String, cid: Int): Int

    fun getInfoOfACourt (crid: Int):Court?

    fun getTheCourtsInAGivenClub(cid: Int): List<Court>?
}