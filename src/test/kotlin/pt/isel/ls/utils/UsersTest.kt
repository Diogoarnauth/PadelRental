package pt.isel.ls.utils

import AlreadyExistsException
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.webApi.model.USER
import kotlin.test.*

class UsersTest {

    private fun getAllUsersFromData(data: IUserData): List<USER> {
        return (data as PadelDataMem).let { it ->
            val usersField = PadelDataMem::class.java.getDeclaredField("users")
            usersField.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            return usersField.get(it) as List<USER>
        }
    }

    @Test
    fun createUserSuccess() {
        val usersData = PadelDataMem() as IUserData

        val result = usersData.newUser("João Silva", "joao.silva@example.com")
        val newUid = (result as List<*>)[1].toString().toInt()

        val allUsers = getAllUsersFromData(usersData)
        val userCreated = allUsers.find { it.uid == newUid }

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
        val existingUser = getAllUsersFromData(usersData).first()

        val userFound = usersData.getUser(existingUser.uid)

        assertNotNull(userFound, "O usuário deveria existir.")
        assertEquals(existingUser.uid, userFound?.uid, "O ID do utilizador não está correto.")
        assertEquals(existingUser.name, userFound?.name, "O nome do utilizador não está correto.")
        assertEquals(existingUser.email, userFound?.email, "O email do utilizador não está correto.")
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

        val allUsers = getAllUsersFromData(usersData)
        val tokens = allUsers.map { it.token }.toSet()

        assertEquals(allUsers.size, tokens.size, "Os tokens não são únicos!")
    }
}
