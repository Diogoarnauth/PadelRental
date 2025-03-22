package pt.isel.ls.utils

import AlreadyExistsException
import CourtsDataMem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CourtsTest {

    @Test
    fun createCourtSucess() {
        val courtsData = CourtsDataMem()
        val newCrid = courtsData.newCourt("PADEL", 2) // Retorna o crid do novo court

        val courtCreated = courtsData.courts.count { it.crid == newCrid }

        assertEquals(1, courtCreated) // Verifica se o court foi criado
    }

    @Test
    fun createCourtFailure(){
        val courtsData = CourtsDataMem()

        // Criar um court que já existe
        courtsData.newCourt("A24", 1)

        // Verifica se a exceção é lançada ao tentar criar novamente o mesmo court
        assertFailsWith<AlreadyExistsException> {
            courtsData.newCourt("A24", 1)
        }
    }

    @Test
    fun getInfoOfACourt() {
        val courtsData = CourtsDataMem()

        val crid = 2
        val court = courtsData.courts.find { it.crid == crid }
        val courtSearched = courtsData.getInfoOfACourt(crid)

        assertTrue(courtSearched == court)
    }

    @Test
    fun getInfoOfACourtThatNotExists(){
        val courtsData = CourtsDataMem()
        val crid = 8
        val courtSearched = courtsData.getInfoOfACourt(crid)

        assertTrue(courtSearched == null)
    }

    @Test
    fun getTheCourtsInAGivenClub(){
        val courtData = CourtsDataMem()
        val cid = 1

        val courts = courtData.courts.filter { it.cid == cid } // Corrigido: agora retorna uma lista
        val courtsSearched = courtData.getTheCourtsInAGivenClub(cid)

        assertEquals(courts, courtsSearched) // assertEquals em vez de assertTrue para comparar listas
    }

    @Test
    fun testCridIntegrity(){
        val courtsData = CourtsDataMem()

        val initialCrids = courtsData.courts.map { it.crid }.toSet() // Guarda os IDs iniciais

        val newCrid1 = courtsData.newCourt("Court1", 2)
        val newCrid2 = courtsData.newCourt("Court2", 2)
        val newCrid3 = courtsData.newCourt("Court3", 2)

        val allCrids = courtsData.courts.map { it.crid } // Obtém todos os crids depois das inserções

        // 1. Verifica se os novos IDs são únicos
        assertEquals(allCrids.toSet().size, allCrids.size, "Os crids não são únicos!")

        // 2. Verifica se os IDs aumentam sequencialmente
        assertTrue(newCrid1 > initialCrids.maxOrNull() ?: 0, "O primeiro novo ID não é maior que os existentes!")
        assertEquals(newCrid2, newCrid1 + 1, "Os crids não seguem a sequência correta!")
        assertEquals(newCrid3, newCrid2 + 1, "Os crids não seguem a sequência correta!")
    }
}
