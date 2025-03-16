import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import pt.isel.ls.http.logRequest
import pt.isel.ls.http.students

@Serializable
data class USER(val id : Int, val name: String, val email: String)

var nextId = 3

    val users =
        mutableListOf(
            USER(1,"Carolina", "carolcoelho@gmail.com"),
            USER(2,"Renata", "renatacastanheira@gmail.com"),
            USER(3,"Diogo", "diogoleitao@gmail.com"),
        )

fun getUsers(userId: Int): USER? {

    val userSearched = users.filter {it.id == userId}

    if(userSearched.isNotEmpty()){
        return userSearched.first()
    }
    else return null
}
