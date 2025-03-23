import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.OK
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem

class UserService(private val userData: IUserData){
    fun getUser(userId: Int?): Any? {
        if (userId == null) throw MissingParameterException("Missing or invalid club ID")

        val user = userData.getUser(userId) ?: throw NotFoundException("User Not Found")

        return user
    }

    fun newUser(name: String, email: String): Any {
        println("services")
        if (name.isBlank() || email.isBlank()) throw MissingParameterException("Missing or invalid club ID")
        if (!userData.validateEmail(email))throw MissingParameterException("Invalid email")
        try {
            val newUser = userData.newUser(name, email)
            return newUser
        } catch(e : ServiceException){
            throw e
        }
    }


}

