package pt.isel.ls

import AlreadyExistsException
import InvalidParameterException
import NotFoundException
import RentalService
import TokenNotValidException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.data.dataMem.*
import pt.isel.ls.webApi.model.Rental
import kotlin.test.*

class RentalTest {

    private val clubData = PadelDataMem() as IClubData
    private val courtsData = PadelDataMem() as ICourtsData
    private val usersData = PadelDataMem() as IUserData
    private val rentalData = PadelDataMem() as IRentalData
    private val rentalServices = RentalService(rentalData, usersData, clubData, courtsData)


    @Test
    fun getRentalSuccess() {

        val rental = rentalServices.getRental(2)
        println("rental $rental")

        assert(rental is Rental)
        assertEquals(rental, Rental(2, 2, 1, 1, LocalDateTime(2026, 3, 12, 14, 0), 2))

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

        val rental = rentalServices.newRental(
            1,
            1,
            LocalDateTime(2029, 3, 27, 2, 16, 20),
            2,
            "51454620-c5f7-4a03-9661-b8c3a3af5afc"
        )

        assert(rental is Int)
        assertEquals(rentals.last().id, rental)
    }


    @Test
    fun newRentalFailureByRentalAlreadyExistsCaseOne() { //uma nova rental é começada entre um inicial date e o initial date + duration de uma rental já usada

        val exception = assertFailsWith<AlreadyExistsException> {
            rentalServices.newRental(
                1,
                1,
                LocalDateTime(2025, 4, 12, 15, 0),
                2,
                "51454620-c5f7-4a03-9661-b8c3a3af5afc"
            )
        }
        assertEquals("Court Already reserved", exception.message)

    }

    @Test
    fun newRentalFailureByRentalAlreadyExistsCaseTwo() { //uma nova rental é começada antes do inicial date (de uma rental já existente) mas com a duração entra no periodo de uma rental que já existe

        //(2025, 4, 12, 14, 0), 2),

        val exception = assertFailsWith<AlreadyExistsException> {
            rentalServices.newRental(
                1,
                1,
                LocalDateTime(2025, 4, 12, 13, 0),
                2,
                "51454620-c5f7-4a03-9661-b8c3a3af5afc"
            )
        }
        assertEquals("Court Already reserved", exception.message)

    }

    @Test
    fun newRentalFailureByRentalAlreadyExistsCaseThree() { // data inicial da Nova menor que data Inicial da rental já na BD e data inicial + duration da Nova maior que data Inicial + duration da rental já na BD
        //(2025, 4, 12, 14, 0), 2),

        val exception = assertFailsWith<AlreadyExistsException> {
            rentalServices.newRental(
                1,
                1,
                LocalDateTime(2025, 4, 12, 13, 0),
                5,
                "51454620-c5f7-4a03-9661-b8c3a3af5afc"
            )
        }
        assertEquals("Court Already reserved", exception.message)

    }

    @Test
    fun newRentalFailureByInvalidToken() {

        val exception = assertFailsWith<TokenNotValidException> {
            rentalServices.newRental(1, 1, LocalDateTime(2025, 3, 12, 14, 0), 2, "Invalid Token")
        }
        assertEquals("Token Not Valid", exception.message)

    }

    @Test
    fun newRentalFailureByInvalidDuration() {

        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.newRental(
                1,
                1,
                LocalDateTime(2025, 5, 12, 14, 0),
                -10,
                "51454620-c5f7-4a03-9661-b8c3a3af5afc"
            )
        }
        assertEquals("duration not Valid", exception.message)

    }

    @Test
    fun newRentalFailureByInvalidCourt() {

        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.newRental(
                1,
                10,
                LocalDateTime(2025, 3, 12, 14, 0),
                1,
                "51454620-c5f7-4a03-9661-b8c3a3af5afc"
            )
        }
        assertEquals("Court not Valid", exception.message)

    }

    @Test
    fun newRentalFailureByInvalidClub() {

        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.newRental(
                10,
                1,
                LocalDateTime(2025, 3, 12, 14, 0),
                1,
                "51454620-c5f7-4a03-9661-b8c3a3af5afc"
            )
        }
        assertEquals("Club not Valid", exception.message)

    }

    @Test
    fun newRentalFailureByDateInThePast() {

        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.newRental(
                1,
                1,
                LocalDateTime(2022, 3, 12, 14, 0),
                1,
                "51454620-c5f7-4a03-9661-b8c3a3af5afc"
            )
        }
        assertEquals("Date must be in the future", exception.message)

    }

    @Test
    fun getListOfRentalsByUserSucess() {

        val ResultList = listOf(
            Rental(1, 1, 1, 1, LocalDateTime(2025, 4, 12, 14, 0), 2),
            Rental(3, 1, 1, 1, LocalDateTime(2026, 3, 12, 17, 0), 2)
        )

        assertEquals(ResultList, rentalServices.getListOfRentalsByUser(1, 0, 5))
    }


    @Test
    fun getListOfRentalsByUserFailureByInvalidUserId() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getListOfRentalsByUser(10, 0, 5)
        }
        assertEquals("User not Valid", exception.message)

    }

    @Test
    fun getAvailableHoursSuccess() {
        val listResult = listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 16, 19, 20, 21, 22, 23)
        val listHours = rentalServices.getAvailableHours(1, 1, LocalDate(2026, 3, 12))

        assertEquals(listHours, listResult)

    }

    @Test
    fun getAvailableHoursFailureByInvalidCid() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getAvailableHours(10, 1, LocalDate(2025, 4, 12))
        }
        assertEquals("Club not Valid", exception.message)

    }

    @Test
    fun getAvailableHoursFailureByInvalidCrid() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getAvailableHours(1, 10, LocalDate(2025, 4, 12))
        }
        assertEquals("Court not Valid", exception.message)

    }

    @Test
    fun getRentalsByDateSucess() {

        val listRentals = rentalServices.getRentalsByDate(1, 1, LocalDate(2026, 3, 12), 0, 5)
        val forcedList =  listOf(Rental(2, 2,1, 1, LocalDateTime(2026, 3, 12, 14, 0), 2),
            Rental(3, 1,1, 1, LocalDateTime(2026, 3, 12, 17, 0), 2))

        assertEquals(listRentals, forcedList)

    }

    @Test
    fun getRentalsByDateFailureByInvalidCrid() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getAvailableHours(1, 10, LocalDate(2025, 4, 12))
        }
        assertEquals("Court not Valid", exception.message)

    }

    @Test
    fun getRentalsByDateFailureByInvalidCid() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getAvailableHours(10, 1, LocalDate(2025, 4, 12))
        }
        assertEquals("Club not Valid", exception.message)

    }

    @Test
    fun getListOfRentalsByUserWithSkipAndLimitSuccess() {
        val fullList = rentalServices.getListOfRentalsByUser(1, 0, 10)
        assertEquals(2, fullList.size)

        val firstRental = rentalServices.getListOfRentalsByUser(1, 0, 1)
        assertEquals(1, firstRental.size)
        assertEquals(fullList[0], firstRental[0])

        val secondRental = rentalServices.getListOfRentalsByUser(1, 1, 1)
        assertEquals(1, secondRental.size)
        assertEquals(fullList[1], secondRental[0])
    }

    @Test
    fun getListOfRentalsByUserWithSkipBeyondSizeReturnsEmpty() {
        val result = rentalServices.getListOfRentalsByUser(1, 10, 5)
        assertTrue(result.isEmpty())
    }

    @Test
    fun getListOfRentalsByUserWithInvalidLimit() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getListOfRentalsByUser(1, 0, 0)
        }
        assertEquals("Limit not valid", exception.message)
    }

    @Test
    fun getListOfRentalsByUserWithInvalidSkip() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getListOfRentalsByUser(1, -1, 1)
        }
        assertEquals("Skip not valid", exception.message)
    }

    @Test
    fun getRentalsByDateWithSkipAndLimitSuccess() {
        val fullList = rentalServices.getRentalsByDate(1, 1, LocalDate(2026, 3, 12), 0, 10)
        assertEquals(2, fullList.size)

        val first = rentalServices.getRentalsByDate(1, 1, LocalDate(2026, 3, 12), 0, 1)
        val second = rentalServices.getRentalsByDate(1, 1, LocalDate(2026, 3, 12), 1, 1)

        assertEquals(fullList[0], first[0])
        assertEquals(fullList[1], second[0])
    }

    @Test
    fun getRentalsByDateWithSkipBeyondSizeReturnsEmpty() {
        val result = rentalServices.getRentalsByDate(1, 1, LocalDate(2026, 3, 12), 10, 5)
        assertTrue(result.isEmpty())
    }

    @Test
    fun getRentalsByDateWithInvalidLimit() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getRentalsByDate(1, 1, LocalDate(2026, 3, 12), 0, 0)
        }
        assertEquals("Limit not valid", exception.message)
    }

    @Test
    fun getRentalsByDateWithInvalidSkip() {
        val exception = assertFailsWith<InvalidParameterException> {
            rentalServices.getRentalsByDate(1, 1, LocalDate(2026, 3, 12), -1, 1)
        }
        assertEquals("Skip not valid", exception.message)
    }

    @Test
    fun deleteRentalSucess() {

            val rental = rentalServices.getRental(2)
            println("rental: $rental")

            assertTrue(rental is Rental, "Expected rental to be of type Rental")

            rentalServices.deleteRental(2, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

            val rentalAfterDelete = try {
                rentalServices.getRental(2)
            } catch (e: NotFoundException) {
                e
            }

            assertTrue(rentalAfterDelete is NotFoundException, "Expected NotFoundException after deletion")
            assertEquals((rentalAfterDelete as NotFoundException).message, "Rental Not Found")
        }

    @Test
    fun deleteRentalFailureByInvalidId() {
        // Tenta excluir o aluguel com um ID inválido (por exemplo, ID 20)
        val exception = assertFailsWith<NotFoundException> {
            rentalServices.deleteRental(20, "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        }

        // Verifica se a mensagem da exceção é "Rental Not Found"
        assertEquals(exception.message, "Rental Not Found")
    }

    @Test
    fun updateRentalSucessWithDateAndDuration(){

        val rentalYear = rentalServices.getRental(2).date.year

        val rentalDuration = rentalServices.getRental(2).duration

        val date = LocalDateTime(2031,12,5,12,12,12)

        rentalServices.updateRental(2, date, 4, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

        val rentalAfterUpdate = rentalServices.getRental(2)

        assertNotEquals(rentalYear, rentalAfterUpdate.date.year)
        assertNotEquals(rentalDuration, rentalAfterUpdate.duration)

    }

    @Test
    fun updateRentalSucessWithOnlyDate(){

        val rentalYear = rentalServices.getRental(2).date.year

        val rentalDuration = rentalServices.getRental(2).duration

        val date = LocalDateTime(2031,12,5,12,12,12)

        rentalServices.updateRental(2, date, null, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

        val rentalAfterUpdate = rentalServices.getRental(2)

        assertNotEquals(rentalYear, rentalAfterUpdate.date.year)
        assertEquals(rentalDuration, rentalAfterUpdate.duration)

    }

    @Test
    fun updateRentalSucessWithOnlyDuration(){

        val rentalYear = rentalServices.getRental(1).date.year

        val rentalDuration = rentalServices.getRental(1).duration

        rentalServices.updateRental(1, null, 5, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

        val rentalAfterUpdate = rentalServices.getRental(1)

        assertEquals(rentalYear, rentalAfterUpdate.date.year)
        assertNotEquals(rentalDuration, rentalAfterUpdate.duration)

    }

    @Test
    fun updateRentalSucessWithoutDurationAndDate(){

        val rentalYear = rentalServices.getRental(1).date.year

        val rentalDuration = rentalServices.getRental(1).duration

        rentalServices.updateRental(1, null, null, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

        val rentalAfterUpdate = rentalServices.getRental(1)

        assertEquals(rentalYear, rentalAfterUpdate.date.year)
        assertEquals(rentalDuration, rentalAfterUpdate.duration)

    }





}
