import kotlinx.serialization.json.Json
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes
import pt.isel.ls.http.logRequest
import pt.isel.ls.http.students

//depois por so numa class oi

class UserRoutes(userWebApi: UserWebApi) {
    val userRoutes =
        routes(
            "user/{id}" bind GET to userWebApi::getUser
        )
}

class UserWebApi(private val userService:UserService){

    fun getUser(req: Request): Response {
        //ver se verificações e erros vao para o services ou não
        println("getUser")
        val userId = req.path("id")?.toIntOrNull()
            ?: return Response(BAD_REQUEST).body("Missing or invalid user ID")

        return try {
            val user = userService.getUser(userId)
            Response(OK).body(user.toString())
        } catch (e: Exception) {
            Response(NOT_FOUND).body(e.message ?: "User not found")
        }
    }
}
