import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.routing.bind
import org.http4k.routing.routes
import pt.isel.ls.http.getStudent
import pt.isel.ls.http.getStudents
import pt.isel.ls.http.postStudent

class ClubRoutes{
    companion object {
        val clubRoutes =
            routes(
                "club" bind GET to ::getClub,
            )
    }
}

fun getClub(req: Request):Response{
    println("getClub")
    TODO()
}