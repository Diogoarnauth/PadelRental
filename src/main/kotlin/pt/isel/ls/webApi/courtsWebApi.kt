import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Method
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes
import pt.isel.ls.http.getStudent

@Serializable
data class CourtRequest(val name: String, val cid: Int) // Apenas os dados que vêm no b

class CourtsWebApi(private val courtsService: CourtsService){

    val courtsRoutes =
        routes(
                "courts/{crid}" bind GET to ::getCourt,
                "courts" bind Method.POST to ::newCourt,
                "courts/club/{cid}" bind GET to ::getTheCourtsInAGivenClub
        )


    fun getCourt(req: Request): Response {
        println("getCourts")
        val crid = req.path("crid")?.toInt()
        return try {
            val court =courtsService.getCourt(crid)
                Response(OK).body(court.toString())
        } catch (e: Exception) {
            Response(NOT_FOUND).body(e.message ?: "User not found")
        }
    }

    fun newCourt(req: Request):Response{
        println("newCourt")
        val courtReq = Json.decodeFromString<CourtRequest>(req.bodyString())
        println(courtReq)
        return try {
            val newCourt = courtsService.newCourt(courtReq.name, courtReq.cid)
            Response(OK)
                .header("Content-Type", "application/json")
                .body("The Court id is :${newCourt}")
        }catch (e: Exception){
            Response(BAD_REQUEST).body("""{"error": "Invalid request body"}""")
        }
    }

    fun getTheCourtsInAGivenClub(req: Request):Response{
        println("getTheCourtsInAGivenClub")
        val cid = req.path("cid")?.toInt()
        return try {
            val courtOfTheClub =courtsService.getTheCourtsInAGivenClub(cid)
            Response(OK)
                .body("The Courts are:${courtOfTheClub}")
        } catch (e: Exception) {
            Response(NOT_FOUND).body(e.message ?: "Court not found")
        }
    }
}


