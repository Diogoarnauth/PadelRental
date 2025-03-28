package pt.isel.ls.utils

import AlreadyExistsException
import CourtsService
import InvalidParameterException
import MissingParameterException
import NotFoundException
import TokenNotValidException
import UnauthorizedException
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.data.dataMem.*
import pt.isel.ls.webApi.model.Court
import pt.isel.ls.webApi.model.Rental
import kotlin.test.*

class CourtsTest {

    private val courtsData = PadelDataMem() as ICourtsData
    private val clubsData = PadelDataMem() as IClubData
    private val usersData = PadelDataMem() as IUserData
    private val courtsService = CourtsService(courtsData, clubsData, usersData)

    @Test
    fun getCourtSuccess() {
        val court = courtsService.getCourt(1)

        assert(court is Court)
        assertEquals(court, Court("A24", 1, 1))
    }

    @Test
    fun getCourtFailureByNullCrid() {
        val exception = assertFailsWith<MissingParameterException> {
            courtsService.getCourt(null)
        }
        assertEquals("Missing club identifier!", exception.message)
    }

    @Test
    fun getCourtFailureByInvalidCrid() {
        val exception = assertFailsWith<NotFoundException> {
            courtsService.getCourt(23)
        }
        assertEquals("Club Not Found", exception.message)
    }

    @Test
    fun getTheCourtsInAGivenClubSuccess() {
        val courts = courtsService.getTheCourtsInAGivenClub(1)
        assertTrue(courts.isNotEmpty())
        assertEquals(Court("A24", 1, 1), courts.first())
    }

    @Test
    fun getTheCourtsInAGivenClubFailureByNullCid() {
        val exception = assertFailsWith<MissingParameterException> {
            courtsService.getTheCourtsInAGivenClub(null)
        }
        assertEquals("Missing or invalid club identifier", exception.message)
    }

    @Test
    fun getTheCourtsInAGivenClubFailureByInvalidCid() {
        val exception = assertFailsWith<InvalidParameterException> {
            courtsService.getTheCourtsInAGivenClub(999)
        }
        assertEquals("Club not Valid", exception.message)
    }

    @Test
    fun newCourtSuccess() {
        val crid = courtsService.newCourt("A36", 1, "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        assertEquals(3, crid)
    }

    @Test
    fun newCourtFailureByInvalidClub() {
        val exception = assertFailsWith<NotFoundException> {
            courtsService.newCourt("A60", 29, "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        }
        assertEquals("Club Not Found", exception.message)
    }

    @Test
    fun newCourtFailureByInvalidToken() {
        val exception = assertFailsWith<TokenNotValidException> {
            courtsService.newCourt("A43", 1, "123")
        }
        assertEquals("Token Not Valid", exception.message)
    }

    @Test
    fun newCourtFailureByUnauthorizedUser() {
        // Token de user 2 tenta criar court em clube do user 1
        val exception = assertFailsWith<UnauthorizedException> {
            courtsService.newCourt("A30", 1, "282b0bdb-7e1a-469e-a024-c8ef4cdc3a1f")
        }
        assertEquals("You are not the owner", exception.message)
    }

    @Test
    fun newCourtFailureByCourtAlreadyExists() {
        val exception = assertFailsWith<AlreadyExistsException> {
            courtsService.newCourt("A24", 1, "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        }
        assertEquals("Court already exists", exception.message)
    }
}
