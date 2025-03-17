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

class UserRoutes{
    companion object {
        val userRoutes =
            routes(
                "user/{id}" bind GET to ::getUser,
            )
    }
}

fun getUser(req: Request): Response {
    //ver se verificações e erros vao para o services ou não
    println("getUser")
    val userId = req.path("id")?.toIntOrNull()
        ?: return Response(Status.BAD_REQUEST).body("Missing or invalid user ID")

    return try {
        val user = userService.getUser(userId)
        Response(Status.OK).body(user.toString())
    } catch (e: Exception) {
        Response(Status.NOT_FOUND).body(e.message ?: "User not found")
    }
}

fun getStudents(request: Request): Response {
    logRequest(request)
    val limit = request.query("limit")?.toInt() ?: 2
    return Response(OK)
        .header("content-type", "application/json")
        .body(Json.encodeToString(students.take(limit)))
}