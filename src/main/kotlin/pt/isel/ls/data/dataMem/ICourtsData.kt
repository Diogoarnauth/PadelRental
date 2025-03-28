package pt.isel.ls.data.dataMem

import org.eclipse.jetty.server.ConnectionLimit
import pt.isel.ls.webApi.model.Court


interface ICourtsData {

    fun newCourt(name: String, cid: Int): Int

    fun getInfoOfACourt (crid: Int):Court?

    fun getTheCourtsInAGivenClub(cid: Int, skip: Int, limit: Int): List<Court>?
}