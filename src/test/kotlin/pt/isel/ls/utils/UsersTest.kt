package pt.isel.ls.utils

import AlreadyExistsException
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.webApi.model.USER
import kotlin.test.*

class UsersTest {



    @Test
    fun createUserSuccess() {
        val usersData = PadelDataMem() as IUserData

        usersData.newUser("João Silva", "joao.silva@example.com")

        val userCreated = (usersData as PadelDataMem).getUser(4)

        assertNotNull(userCreated, "O utilizador deveria ter sido criado.")
        assertEquals("João Silva", userCreated?.name, "O nome do utilizador está incorreto.")
        assertEquals("joao.silva@example.com", userCreated?.email, "O email do utilizador está incorreto.")
    }

    @Test
    fun createUserFailure() {
        val usersData = PadelDataMem() as IUserData

        usersData.newUser("Ana Souza", "ana.souza@example.com")

        assertFailsWith<AlreadyExistsException> {
            usersData.newUser("Ana Souza", "ana.souza@example.com")
        }
    }

    @Test
    fun getExistingUser() {
        val usersData = PadelDataMem() as IUserData
        val existingUser = (usersData as PadelDataMem).getUser(1) // Obtém o primeiro usuário cadastrado

        val userFound = usersData.getUser(existingUser!!.uid)

        assertEquals(existingUser.uid, userFound?.uid)
        assertEquals(existingUser.name, userFound?.name)
        assertEquals(existingUser.email, userFound?.email)
    }

    @Test
    fun getNonExistingUser() {
        val usersData = PadelDataMem() as IUserData
        val userFound = usersData.getUser(999)

        assertNull(userFound, "O retorno deveria ser null para um utilizador inexistente.")
    }

    @Test
    fun checkUniqueTokens() {
        val usersData = PadelDataMem() as IUserData

        usersData.newUser("Lucas Mendes", "lucas.mendes@example.com")
        usersData.newUser("Sofia Lima", "sofia.lima@example.com")
        usersData.newUser("Carlos Ferreira", "carlos.ferreira@example.com")

        val allUsers = listOfNotNull(
            (usersData as PadelDataMem).getUser(1),
            usersData.getUser(2),
            usersData.getUser(3),
            usersData.getUser(4),
            usersData.getUser(5),
            usersData.getUser(6)
        )

        val tokens = allUsers.map { it.token }.toSet()

        assertEquals(allUsers.size, tokens.size, "Os tokens não são únicos!")
    }
}
