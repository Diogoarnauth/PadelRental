import kotlinx.serialization.json.Json
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes
import pt.isel.ls.http.logRequest
import pt.isel.ls.http.students

class User{
    companion object {
        val userRoutes =
            routes(
                "user/{id}" bind GET to ::getUser,
            )
    }
}

fun getUser(req: Request): Response {
    //println("getUser")
    val userId = req.path("id")

    //fazer possivelmente no services
    if (userId == null) {
        return Response(Status.BAD_REQUEST).body("""{"error": "Invalid user ID"}""")
    }

    //chamar da class userServices a função getUser
    //val user = userServices.getUser(userId)

    return Response(Status.OK)
        .header("content-type", "application/json")
        .body(Json.encodeToString(user))

    /* temos de ver se fica no services??
    return try {
        val user = userServices.getUser(userId) // Chama o serviço para buscar o usuário

    } catch (e: UserNotFoundException) {
        Response(Status.NOT_FOUND).body("""{"error": "User not found"}""")
    } catch (e: Exception) {
        Response(Status.INTERNAL_SERVER_ERROR).body("""{"error": "Internal server error"}""")
    }*/
}

fun getStudents(request: Request): Response {
    logRequest(request)
    val limit = request.query("limit")?.toInt() ?: 2
    return Response(OK)
        .header("content-type", "application/json")
        .body(Json.encodeToString(students.take(limit)))
}