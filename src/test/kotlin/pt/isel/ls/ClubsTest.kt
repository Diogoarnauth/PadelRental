package pt.isel.ls

import AlreadyExistsException
import ClubService
import MissingParameterException
import NotFoundException
import TokenNotValidException
import org.testng.annotations.Test
import pt.isel.ls.data.dataMem.*
import pt.isel.ls.webApi.model.Club
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ClubTest {

    private val clubData = PadelDataMem() as IClubData
    private val usersData = PadelDataMem() as IUserData
    private val clubService = ClubService(clubData, usersData)

    @Test
    fun getClubSuccess() {
        val club = clubService.getClub(1)
        println("club $club")

        assert(club is Club)
        assertEquals(club, Club(1, "Macaquinhos", 1))

    }

    @Test
    fun getClubFailureByInvalidId() {
        val exception = assertFailsWith<NotFoundException> {
            clubService.getClub(14)
        }
        assertEquals("Club Not Found", exception.message)
    }


    @Test
    fun getClubFailureByNullId() {
        val exception = assertFailsWith<MissingParameterException> {
            clubService.getClub(null)
        }
        assertEquals("Missing or invalid club ID", exception.message)
    }

    @Test
    fun getAllClubsSuccess() {
        val clubs = clubService.getClubs(0, 5)
        assert(clubs is List<*>)
        assert((clubs as List<*>).isNotEmpty())
    }

    @Test
    fun newClubSuccess() {
        val club= clubService.newClub("New Padel Club","51454620-c5f7-4a03-9661-b8c3a3af5afc")

        assert(club is Int)
        assertEquals(clubs.last().cid, club)
    }

    @Test
    fun newClubFailureByInvalidToken() {
        val exception = assertFailsWith<TokenNotValidException> {
            clubService.newClub("Invalid Token Club","invalid-token")
        }
        assertEquals("Token Not Valid", exception.message)
    }

    @Test
    fun newClubFailureByEmptyName() {
        val exception = assertFailsWith<MissingParameterException> {
            clubService.newClub("", "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        }
        assertEquals("Missing club name", exception.message)
    }

    @Test
    fun newClubFailureByNameAlreadyExists() {
        val exception = assertFailsWith<AlreadyExistsException> {
            clubService.newClub("Macaquinhos", "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        }
        assertEquals("Club already exists", exception.message)
    }
}
