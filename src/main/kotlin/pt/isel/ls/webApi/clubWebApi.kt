import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes

class ClubWebApi(private val clubService: ClubService) {

    val clubRoutes = routes(
        "club/{id}" bind GET to ::getClub
    )

    fun getClub(req: Request): Response {
        //ver se verificações e erros vao para o services ou não
        println("getClub")
        val clubId = req.path("id")?.toIntOrNull()
            ?: return Response(BAD_REQUEST).body("Missing or invalid club ID")

        return try {
            val club = clubService.getClub(clubId)
            Response(OK).body(club.toString())
        } catch (e: Exception) {
            Response(NOT_FOUND).body(e.message ?: "Club not found")
        }
    }

    fun getClubs(req: Request): Response {
        val clubs = clubService.getClubs()
        return if (clubs.isNotEmpty()) {
            val clubs = clubs.joinToString(", ") { it.name }
            Response(OK).body("Clubs: $clubs")
        } else {
            Response(NOT_FOUND).body("No clubs found")
        }
    }
}
