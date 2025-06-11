package pt.isel.ls

import AlreadyExistsException
import MissingParameterException
import NotFoundException
import UserService
import org.testng.Assert.assertEquals
import org.testng.Assert.assertTrue
import org.testng.annotations.Test
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.data.dataMem.users
import pt.isel.ls.webApi.model.User
import kotlin.test.assertFailsWith

class UsersTest {

    private val usersData = PadelDataMem() as IUserData
    private val userService = UserService(usersData)

    @Test
    fun getUserSuccess() {
        val user = userService.getUser(1)
        assert(user is User)
        assertEquals("Carolina", user.name)
        assertEquals("carolcoelho@gmail.com", user.email)
    }

    @Test
    fun getUserFailureByNullId() {
        val exception = assertFailsWith<MissingParameterException> {
            userService.getUser(null)
        }
        assertEquals("Missing or invalid club ID", exception.message)
    }

    @Test
    fun getUserFailureByInvalidId() {
        val exception = assertFailsWith<NotFoundException> {
            userService.getUser(20)
        }
        assertEquals("User Not Found", exception.message)
    }

    @Test
    fun newUserSuccess() {
        val result = userService.newUser("Joana", "joana.exemplo@gmail.com","banana")
        assertEquals(2, result.size)
        assertTrue(result[0].isNotBlank()) // token
        assertEquals((users.last().uid).toString(), result[1]) // user id
    }

    @Test
    fun newUserFailureByExistingEmail() {
        val exception = assertFailsWith<AlreadyExistsException> {
            userService.newUser("Roberta", "carolcoelho@gmail.com", "banana")
        }
        assertEquals("User already exists.", exception.message)
    }

    @Test
    fun newUserFailureByInvalidEmailFormat() {
        val exception = assertFailsWith<MissingParameterException> {
            userService.newUser("Invalido", "joana.com.pt", "banana")
        }
        assertEquals("Invalid email", exception.message)
    }

    @Test
    fun newUserFailureByBlankFields() {
        val exception = assertFailsWith<MissingParameterException> {
            userService.newUser("", "", "")
        }
        assertEquals("Missing or invalid user name or email", exception.message)
    }
}
