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

@Serializable
data class ClubRequest(val name: String, val owner: Int )

class ClubWebApi(private val clubService: ClubService) {

    val clubRoutes = routes(
        "club/{id}" bind GET to ::getClub,
        "clubs" bind GET to::getClubs,
        "clubs" bind Method.POST to ::newClub
    )

    fun getClub(req: Request): Response {
        //ver se verificações e erros vao para o services ou não
        println("getClub")
        val clubId = req.path("id")?.toInt()

        return try {
            val club = clubService.getClub(clubId)
            Response(OK).body(club.toString())
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun getClubs(req: Request): Response {
        println("getClubsWAPI")
        return try {
            val clubs = clubService.getClubs()
            Response(OK).body(clubs.toString())
        }catch (e:ServiceException){
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun newClub(req: Request ): Response {
        println("newClubWAPI")
        val token = req.header("Authorization")?.removePrefix("Basic ")?.trim()
        println("Token: $token")
        val clubName = Json.decodeFromString<ClubRequest>(req.bodyString())
        println("clubName: ${clubName.name}")
        return try {
            val newClub = clubService.newClub(clubName.name, clubName.owner, token)
            Response(OK)
                .header("Content-Type", "application/json")
                .body("Your club id is :${newClub}")
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }
}
