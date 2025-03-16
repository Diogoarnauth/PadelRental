import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.routing.bind
import org.http4k.routing.routes

class RentalRoutes{
    companion object {
        val rentalRoutes =
            routes(
                "rental" bind GET to ::getRental,
            )
    }
}

fun getRental(req: Request): Response {
    println("getRental")
    TODO()
}