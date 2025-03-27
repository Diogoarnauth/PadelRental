package pt.isel.ls.utils

import AlreadyExistsException
import CourtsService
import MissingParameterException
import NotFoundException
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.webApi.model.COURT
import kotlin.test.*

class CourtsTest {

    private fun courtsDataMem(): ICourtsData = PadelDataMem()
    private fun clubsDataMem(): IClubData = PadelDataMem()
    private fun usersDataMem(): IUserData = PadelDataMem()

    @Test
    fun createCourtSucess() {
        val courtsData = courtsDataMem()
        val newCrid = courtsData.newCourt("PADEL", 2)

        val courtCreated = (courtsData as PadelDataMem).getInfoOfACourt(newCrid)
        assertEquals(newCrid, courtCreated?.crid, "O court criado não foi encontrado corretamente")
    }

    @Test
    fun createCourtFailure() {
        val courtsData = courtsDataMem()

        assertFailsWith<AlreadyExistsException> {
            courtsData.newCourt("A24", 1)
        }
    }

    @Test
    fun getInfoOfACourt() {
        val courtsData = courtsDataMem()

        val crid = 2
        val court = (courtsData as PadelDataMem).getInfoOfACourt(crid)

        val courtSearched = courtsData.getInfoOfACourt(crid)

        assertEquals(court, courtSearched)
    }

    @Test
    fun getInfoOfACourtThatNotExists() {
        val courtsData = courtsDataMem()
        val crid = 8
        val courtSearched = courtsData.getInfoOfACourt(crid)

        assertNull(courtSearched, "Court inexistente deveria retornar null")
    }

    @Test
    fun getTheCourtsInAGivenClub() {
        val courtsData = courtsDataMem()
        val cid = 1

        val expectedCourts = (courtsData as PadelDataMem).getTheCourtsInAGivenClub(cid)
        val courtsSearched = courtsData.getTheCourtsInAGivenClub(cid)

        assertEquals(expectedCourts, courtsSearched)
    }

    @Test
    fun testCridIntegrity() {
        val courtsData = courtsDataMem()
        val pdm = courtsData as PadelDataMem

        val initialCrids = pdm.getTheCourtsInAGivenClub(2)?.map { it.crid }?.toSet() ?: emptySet()

        val newCrid1 = courtsData.newCourt("Court1", 2)
        val newCrid2 = courtsData.newCourt("Court2", 2)
        val newCrid3 = courtsData.newCourt("Court3", 2)

        val allCrids = pdm.getTheCourtsInAGivenClub(2)?.map { it.crid } ?: emptyList()

        assertEquals(allCrids.toSet().size, allCrids.size, "Os crids não são únicos!")

        assertTrue(newCrid1 > (initialCrids.maxOrNull() ?: 0), "O primeiro novo ID não é maior que os existentes!")
        assertEquals(newCrid2, newCrid1 + 1, "Os crids não seguem a sequência correta!")
        assertEquals(newCrid3, newCrid2 + 1, "Os crids não seguem a sequência correta!")
    }

    @Test
    fun getCourtsForClubWithNoCourts() {
        val courtsData = courtsDataMem()
        val emptyClubId = 3 // Supondo que o clube 3 não tem courts cadastrados inicialmente

        val courts = courtsData.getTheCourtsInAGivenClub(emptyClubId)

        assertNotNull(courts, "A lista de courts deveria estar vazia, mas não ser null.")
        assertTrue(courts!!.isEmpty(), "A lista de courts para um clube sem courts deveria ser vazia.")
    }

    @Test
    fun createCourtWithDuplicateNameInSameClub() {
        val courtsData = courtsDataMem()
        val existingCourtName = "A24"
        val clubId = 1

        assertFailsWith<AlreadyExistsException> {
            courtsData.newCourt(existingCourtName, clubId)
        }
    }

    // a partir daqui os testes são feitos na camada services!!!
    @Test
    fun createCourtWithInvalidName() {
        val courtsData = courtsDataMem()
        val clubsData = clubsDataMem()
        val userData = usersDataMem()

        val courtsServices = CourtsService(courtsData, clubsData, userData )

        assertFailsWith<MissingParameterException> {
            courtsServices.newCourt("", 1,"51454620-c5f7-4a03-9661-b8c3a3af5afc") // Nome vazio
        }

        assertFailsWith<MissingParameterException> {
            courtsServices.newCourt("  ", 1,"51454620-c5f7-4a03-9661-b8c3a3af5afc") // Nome apenas com espaços
        }

    }

    @Test
    fun createCourtForNonExistingClub() {
        val courtsData = courtsDataMem()
        val clubsData = clubsDataMem()
        val userData = usersDataMem()

        val courtsServices = CourtsService(courtsData, clubsData, userData )
        val nonExistingClubId = 999

        assertFailsWith<NotFoundException> {
            courtsServices.newCourt("NewCourt", nonExistingClubId,"51454620-c5f7-4a03-9661-b8c3a3af5afc")
        }
    }


}
