import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.OK
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.webApi.model.USER

class UserService(private val userData: IUserData){
    fun getUser(userId: Int?): USER {
        if (userId == null) throw MissingParameterException("Missing or invalid club ID")

        val user = userData.getUser(userId) ?: throw NotFoundException("User Not Found")

        return user
    }

    fun newUser(name: String, email: String): List<String> {
        println("services")
            val newUser = userData.newUser(name, email)
            return newUser
    }


}

