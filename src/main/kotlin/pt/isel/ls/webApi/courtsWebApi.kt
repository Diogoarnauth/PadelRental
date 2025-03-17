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

class CourtsRoutes(private val courtsService: CourtsService){

    val courtsRoutes =
        routes(
                "courts/{crid}" bind GET to ::getCourts

        )



    fun getCourts(req: Request): Response {
        println("getCourts")
        val crid = req.path("crid")?.toIntOrNull()
            ?: return Response(BAD_REQUEST).body("Missing or invalid court identifier")

        return try {
            val court =courtsService.getCourt(crid)
                Response(OK).body(court.toString())
        } catch (e: Exception) {
            Response(NOT_FOUND).body(e.message ?: "User not found")
        }
    }
}

