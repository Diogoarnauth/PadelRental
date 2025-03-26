package pt.isel.ls.utils

import AlreadyExistsException
import ClubRequest
import ClubService
import InvalidParameterException
import NotFoundException
import ServiceException
import TokenNotValidException
import org.http4k.core.Response
import org.http4k.core.Status
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import kotlin.test.*

class ClubsTest {

    private val clubsData = PadelDataMem() as IClubData
    private val usersData = PadelDataMem() as IUserData
    private val clubsServices = ClubService(clubsData, usersData)


    @Test
    fun createClubSuccess() {

        val newClubId = clubsServices.newClub("NewClub", 1, "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        println("newClubId $newClubId")

        assertTrue(newClubId is Int, "O ID retornado deve ser um número inteiro")

        val clubCreated = clubsData.getClub(newClubId as Int)
        assertNotNull(clubCreated, "O clube devia ter sido criado")
        assertEquals("NewClub", clubCreated.name)
        assertEquals(1, clubCreated.owner)
    }

    @Test
    fun createClubFailureByToken() {
        val exception = assertFailsWith<TokenNotValidException> {
            clubsServices.newClub("Club Engraçado", 1, "INVALIDTOKEN")
        }
        assertEquals("Token Not Valid", exception.message)
    }

    @Test
    fun createClubFailureByExistingName() {

        val exception = assertFailsWith<AlreadyExistsException> {
            clubsServices.newClub("Macaquinhos", 1, "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        }
        println("exception.message ${exception.message}")
        assertEquals("Club already exists", exception.message)
    }

    @Test
    fun createClubFailureByOwnerNotExisting() {

        val exception = assertFailsWith<InvalidParameterException> {
            clubsServices.newClub("Macaquinholas", 10, "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        }
        println("exception.message ${exception.message}")
        assertEquals("Invalid user", exception.message)
    }

    @Test
    fun getClubSuccess() {

        val club = clubsData.getClub(2)

        assertNotNull(club, "O clube deveria existir")
        assertEquals("ClubeDosBenfiquistas", club?.name)
        assertEquals(2, club?.owner)
    }

    @Test
    fun getClubFailure() {

        val club = clubsData.getClub(99) // ID que não existe

        assertNull(club, "O retorno deveria ser null para um clube inexistente")
    }

    @Test
    fun getAllClubs() {

        val clubs = clubsData.getAllClubs()

        assertEquals(3, clubs.size, "Inicialmente deveria haver 3 clubes")

        clubsData.newClub("NovoClube", 10)
        assertEquals(4, clubsData.getAllClubs().size, "Agora deveria haver 4 clubes")
    }

}
