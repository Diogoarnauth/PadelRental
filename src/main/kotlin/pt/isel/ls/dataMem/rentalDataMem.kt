import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import pt.isel.ls.http.logRequest
import pt.isel.ls.http.students
import java.sql.Timestamp


@Serializable
data class RENTAL(val id : Int,
                  val cid: Int, //club
                  val crid: Int, //court
                  val date : LocalDateTime,
                  val duration : Int
)

class RentalDataMem() {

    var nextId = 1

    val rentals =
        mutableListOf(
            RENTAL(1, 1, 1, LocalDateTime(2025, 3, 12, 14, 0), 2),
        )

    fun getRental(rentalId: Int): RENTAL? {

        val rentalSearched = rentals.find { it.id == rentalId } // se ñ houver é null

        return rentalSearched
    }
}
