package pt.isel.ls.utils

import InvalidParameterException
import NotFoundException
import RentalService
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.data.dataMem.*
import pt.isel.ls.webApi.model.RENTAL
import kotlin.test.*

class RentalTest {

    private val clubData = PadelDataMem() as IClubData
    private val courtsData = PadelDataMem() as ICourtsData
    private val usersData = PadelDataMem() as IUserData
    private val rentalData = PadelDataMem() as IRentalData
    private val rentalServices = RentalService(rentalData,usersData,clubData, courtsData)



    @Test
    fun getRentalSuccess() {

        val rental = rentalServices.getRental(2)

        assert(rental is RENTAL)
        assertEquals(rental, RENTAL(2, 2,1, 1, LocalDateTime(2025, 3, 12, 14, 0), 2),
        )
    }

    @Test
    fun getRentalFailure() {

        val rental = rentalServices.getRental(20) // ID que não existe
        val exception = assertFailsWith<NotFoundException> {
            rentalServices.getRental(20)
        }
        assertEquals("Rental Not Found", exception.message)
    }
}