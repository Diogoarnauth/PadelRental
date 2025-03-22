package pt.isel.ls.data.dataMem

import kotlinx.datetime.LocalDateTime
import pt.isel.ls.webApi.model.RENTAL

interface IRentalData {

    fun getRental(rentalId: Int): RENTAL?

    fun newRental(user:Int, cid: Int, crid: Int, date : LocalDateTime, duration : Int ): Int

    fun getListOfRentalsByUser(userId: Int): List<RENTAL>

    fun getAvailableHours(cid: Int, crid: Int, date: List<Int>): List<Int>

    fun getRentalsByDate(cid: Int, crid: Int, date: List<Int>): List<RENTAL>








}