import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Method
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

//falar com o stor sobre outra possibilidade
@Serializable
data class UserRequest(val name: String, val email: String) // Apenas os dados que vêm no b

class UserWebApi(private val userService: UserService) {

    val userRoutes = routes(
        "user/{id}" bind GET to ::getUser,
        "users" bind Method.POST to ::newUser
    )

    fun getUser(req: Request): Response {
        //ver se verificações e erros vao para o services ou não
        println("getUser")
        val userId = req.path("id")?.toInt()

        return try {
            val user = userService.getUser(userId)
            Response(OK).body(user.toString())
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun newUser(req: Request): Response {
        println("newUser")
        //vamos obter o nome e o email atraves do body
        val userReq = Json.decodeFromString<UserRequest>(req.bodyString())
        println(userReq)
        return try {
            val newUser = userService.newUser(userReq.name,userReq.email)
            Response(OK)
                .header("Content-Type", "application/json")
                .body("Your user id is :${newUser}")//"Your user id is :${newUser}"Json.encodeToString(newUser
        }catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }

    }
}

