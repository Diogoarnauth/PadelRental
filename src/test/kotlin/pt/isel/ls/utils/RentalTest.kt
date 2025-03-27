package pt.isel.ls.utils

import AlreadyExistsException
import InvalidParameterException
import NotFoundException
import RentalService
import TokenNotValidException
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.data.dataMem.*
import pt.isel.ls.webApi.model.RENTAL
import kotlin.test.*
import kotlin.time.Duration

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

        val exception = assertFailsWith<NotFoundException> {
            rentalServices.getRental(20)
        }
        assertEquals("Rental Not Found", exception.message)
    }

    @Test
    fun newRentalSuccess() {

        val rental = rentalServices.newRental(1,1,1, LocalDateTime(2021, 3, 27, 2, 16, 20), 10, "51454620-c5f7-4a03-9661-b8c3a3af5afc" )

        assert(rental is Int)
        assertEquals(rentals.last().id, rental)

    }


    @Test
    fun newRentalFailureByRentalAlreadyExists() {

        val exception = assertFailsWith<AlreadyExistsException> {
            rentalServices.newRental(1,1,1, LocalDateTime(2025, 3, 12, 14, 0), 2, "51454620-c5f7-4a03-9661-b8c3a3af5afc" )
        }
        assertEquals("Court Already reserved", exception.message)

    }

    @Test
    fun newRentalFailureByInvalidToken() {

        val exception = assertFailsWith<TokenNotValidException> {
            rentalServices.newRental(1,1,1, LocalDateTime(2025, 3, 12, 14, 0), 2, "Invalid Token" )
        }
        assertEquals("Token Not Valid", exception.message)

    }

    @Test
    fun newRentalFailureByInvalidDuration() {

        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.newRental(1,1,1, LocalDateTime(2025, 3, 12, 14, 0), -10, "51454620-c5f7-4a03-9661-b8c3a3af5afc" )
        }
        assertEquals("duration not Valid", exception.message)

    }

    @Test
    fun newRentalFailureByInvalidUserId() {

        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.newRental(10,1,1, LocalDateTime(2025, 3, 12, 14, 0), 1, "51454620-c5f7-4a03-9661-b8c3a3af5afc" )
        }
        assertEquals("User not Valid", exception.message)

    }
    @Test
    fun newRentalFailureByInvalidCourt() {

        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.newRental(1,1,10, LocalDateTime(2025, 3, 12, 14, 0), 1, "51454620-c5f7-4a03-9661-b8c3a3af5afc" )
        }
        assertEquals("Court not Valid", exception.message)

    }

    @Test
    fun newRentalFailureByInvalidClub() {

        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.newRental(1,10,1, LocalDateTime(2025, 3, 12, 14, 0), 1, "51454620-c5f7-4a03-9661-b8c3a3af5afc" )
        }
        assertEquals("Club not Valid", exception.message)

    }

    //FALTA FAZER TESTE DE NEWDATA + DURATION IN EXISTING DATA AND EXISTING DATA + DURATION

}
