import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import pt.isel.ls.http.logRequest
import pt.isel.ls.http.students
import java.sql.Timestamp
import kotlin.random.Random


@Serializable
data class RENTAL(val id : Int,
                  val user: Int, //para a lista do user
                  val cid: Int, //club
                  val crid: Int, //court
                  val date : LocalDateTime, //só precisa até á hora
                  val duration : Int
)

class RentalDataMem() {

    var nextId = 1

    val rentals =
        mutableListOf(
            RENTAL(1, 1,1, 1, LocalDateTime(2025, 3, 12, 14, 0), 2),
            RENTAL(2, 2,1, 1, LocalDateTime(2025, 3, 12, 14, 0), 2),
            RENTAL(3, 1,10, 10, LocalDateTime(2025, 3, 12, 14, 0), 10),
        )

    fun getRental(rentalId: Int): RENTAL? {
        return rentals.find { it.id == rentalId } // se ñ houver é null
    }

    fun newRental( user:Int, cid: Int, crid: Int, date : LocalDateTime, duration : Int ): Int{

        // apenas verifica se já existe alguma rental para um dado campo de um certo clube áquela hora, sem interessar o user e a duration
        if(rentals.find {it.cid == cid && it.crid == crid && it.date == date} != null) throw AlreadyExistsException(" Court ALready reserved")

        nextId+= 1
        val rental = RENTAL(nextId, user ,cid, crid, date, duration)
        rentals.add(rental)
        return nextId
    }

    fun getListOfRentalsByUser(userId: Int): List<RENTAL> { // sempre OK, nunca falha
        return rentals.filter { it.user == userId }
    }

    fun getAvailableHours(cid: Int, crid: Int, date: List<Int>): List<Int>{
        val nonAvailableHours = rentals.filter {it.cid == cid && it.crid == crid && it.date.dayOfMonth == date[0] && it.date.monthNumber == date[1] && it.date.year == date[2] }.map{it.date.hour}
        val allHours = (0..23).toList()
        return allHours.filterNot { it in nonAvailableHours }
    }

    fun getRentalsByDate(cid: Int, crid: Int, date: List<Int>): List<RENTAL>{
        return rentals.filter {it.cid == cid && it.crid == crid && it.date.dayOfMonth == date[0] && it.date.monthNumber == date[1] && it.date.year == date[2] }
    }


}


//os rents tem de sair da mem quando a data já tiver passado?
//tenho de verificar se a data quando vou pesquisar??
