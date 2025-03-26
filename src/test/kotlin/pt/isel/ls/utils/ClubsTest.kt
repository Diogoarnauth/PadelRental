package pt.isel.ls.utils

import org.http4k.core.Response
import org.http4k.core.Status
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.PadelDataMem
import kotlin.test.*

class ClubsTest {

    private fun clubDataMem(): IClubData = PadelDataMem()

    @Test
    fun createClubSuccess() {
        val clubsData = clubDataMem()
        val newClubId = clubsData.newClub("NewClub", 4)

        assertTrue(newClubId is Int, "O ID retornado deveria ser um número inteiro")

        val clubCreated = clubsData.getClub(newClubId as Int)
        assertNotNull(clubCreated, "O clube devia ter sido criado")
        assertEquals("NewClub", clubCreated.name)
        assertEquals(4, clubCreated.owner)
    }

    @Test
    fun createClubFailure() {
        val clubsData = clubDataMem()

        clubsData.newClub("Macaquinhos", 5) // Nome já existente

        val response = clubsData.newClub("Macaquinhos", 6)
        println("response ${response}")

        assertTrue(response is Response, "O retorno deveria ser um Response indicando erro")
        assertEquals(Status.BAD_REQUEST, response.status, "O status deveria ser BAD_REQUEST")
    }

    @Test
    fun getClubSuccess() {
        val clubsData = clubDataMem()
        val club = clubsData.getClub(2)

        assertNotNull(club, "O clube deveria existir")
        assertEquals("ClubeDosBenfiquistas", club?.name)
        assertEquals(2, club?.owner)
    }

    @Test
    fun getClubFailure() {
        val clubsData = clubDataMem()
        val club = clubsData.getClub(99) // ID que não existe

        assertNull(club, "O retorno deveria ser null para um clube inexistente")
    }

    @Test
    fun getAllClubs() {
        val clubsData = clubDataMem()
        val clubs = clubsData.getAllClubs()

        assertEquals(3, clubs.size, "Inicialmente deveria haver 3 clubes")

        clubsData.newClub("NovoClube", 10)
        assertEquals(4, clubsData.getAllClubs().size, "Agora deveria haver 4 clubes")
    }

}
