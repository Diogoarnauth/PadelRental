import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes

class User{
    companion object {
        val userRoutes =
            routes(
                "user/{id}" bind GET to ::getUser,
            )
    }
}

fun getUser(req: Request): Response {
    println("getUser")
    val userId = req.path("id")
    TODO()
}