import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import pt.isel.ls.http.logRequest
import pt.isel.ls.http.students

@Serializable
data class UserFormat(val name: String, val email: String)
    val users =
        mutableListOf(
            UserFormat("Carolina", "carolcoelho@gmail.com"),
            UserFormat("Renata", "renatacastanheira@gmail.com"),
            UserFormat("Diogo", "diogoleitao@gmail.com"),
        )

fun getUsers(req: Request): Response {
    logRequest(req)
    val limit = req.query("limit")?.toInt() ?: 2
    return Response(OK)
        .header("content-type", "application/json")
        .body(Json.encodeToString(students.take(limit)))
}
