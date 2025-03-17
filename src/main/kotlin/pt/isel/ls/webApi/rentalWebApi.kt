import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes

class RentalRoutes(private val rentalService: RentalService) {

        val rentalRoutes = routes(
            "rental/{id}" bind GET to ::getRental,
        )


    fun getRental(req: Request): Response {
        println("getRental")

        val rentalId = req.path("id")?.toIntOrNull()
            ?: return Response(BAD_REQUEST).body("Missing or invalid rental ID")

        return try {
            val rental = rentalService.getRental(rentalId)
            Response(OK).body(rental.toString())
        } catch (e: Exception) {
            Response(NOT_FOUND).body(e.message ?: "Rental not found")
        }
    }
}
