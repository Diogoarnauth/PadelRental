import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.OK

class UserService(private val userDataMem: userDataMem){
    fun getUser(userId: Int?): Any? {
        if (userId == null){
            return Response(BAD_REQUEST).body("""{"error": "User identifier is required"}""")
        }
        return userDataMem.getUser(userId)
    }

    fun newUser(name: String, email: String): Any {
        println("services")
        if (name.isBlank() || email.isBlank()){
            return Response(BAD_REQUEST).body("""{"error": "Name and email are required"}""")
        }
        return userDataMem.newUser(name, email)
    }
}

