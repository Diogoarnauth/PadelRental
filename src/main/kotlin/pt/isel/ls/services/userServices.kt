import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.OK

class UserService(private val userDataMem: userDataMem){
    fun getUser(userId: Int?): Any? {
        if (userId == null) throw MissingParameterException("Missing or invalid club ID")

        val user = userDataMem.getUser(userId) ?: throw NotFoundException("User Not Found")

        return user
    }

    fun newUser(name: String, email: String): Any {
        println("services")
        if (name.isBlank() || email.isBlank()) throw MissingParameterException("Missing or invalid club ID")

        try {
            val newUser = userDataMem.newUser(name, email)
            return newUser
        } catch(e : ServiceException){
            throw e
        }
    }


}

