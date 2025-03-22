package pt.isel.ls.utils

import userDataMem
import AlreadyExistsException
import kotlin.test.*

class UsersTest {

    @Test
    fun createUserSuccess() {
        val usersData = userDataMem()

        val newUid = usersData.newUser("João Silva", "joao.silva@example.com")

        val userCreated = usersData.users.find { it.uid == newUid }

        assertNotNull(userCreated, "O utilizador deveria ter sido criado.")
        assertEquals("João Silva", userCreated?.name, "O nome do utilizador está incorreto.")
        assertEquals("joao.silva@example.com", userCreated?.email, "O email do utilizador está incorreto.")
    }

    @Test
    fun createUserFailure() {
        val usersData = userDataMem()

        // Criar um usuário inicial
        usersData.newUser("Ana Souza", "ana.souza@example.com")

        // Tentativa de criar outro usuário com o mesmo email deve falhar
        assertFailsWith<AlreadyExistsException> {
            usersData.newUser("Ana Souza", "ana.souza@example.com")
        }
    }

    @Test
    fun getExistingUser() {
        val usersData = userDataMem()
        val existingUser = usersData.users.first()

        val userFound = usersData.getUser(existingUser.uid)

        assertNotNull(userFound, "O usuário deveria existir.")
        assertEquals(existingUser.uid, userFound?.uid, "O ID do utilizador não está correto.")
        assertEquals(existingUser.name, userFound?.name, "O nome do utilizador não está correto.")
        assertEquals(existingUser.email, userFound?.email, "O email do uutilizador não está correto.")
    }

    @Test
    fun getNonExistingUser() {
        val usersData = userDataMem()
        val userFound = usersData.getUser(999) // ID que não existe

        assertNull(userFound, "O retorno deveria ser null para um utilizador inexistente.")
    }

    @Test
    fun checkUniqueTokens() {
        val usersData = userDataMem()

        val newUid1 = usersData.newUser("Lucas Mendes", "lucas.mendes@example.com")
        val newUid2 = usersData.newUser("Sofia Lima", "sofia.lima@example.com")
        val newUid3 = usersData.newUser("Carlos Ferreira", "carlos.ferreira@example.com")

        val tokens = usersData.users.map { it.token }.toSet()

        assertEquals(usersData.users.size, tokens.size, "Os tokens não são únicos!")
    }
}
