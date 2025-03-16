import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.routing.bind
import org.http4k.routing.routes

class CourtsRoutes{
    companion object {
        val courtsRoutes =
            routes(
                "courts" bind GET to ::getCourts,
            )
    }
}

fun getCourts(req: Request): Response {
    println("getCourts")
    TODO()
}