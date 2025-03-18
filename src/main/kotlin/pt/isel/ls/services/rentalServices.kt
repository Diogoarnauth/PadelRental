import kotlinx.datetime.LocalDateTime
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST

class RentalService(private val rentalDataMem: RentalDataMem,
                    private val userDataMem: userDataMem,
                    private val clubDataMem: clubDataMem,
                    private val courtsDataMem: CourtsDataMem
){

    fun getRental(rentalId: Int): RENTAL?{
        return rentalDataMem.getRental(rentalId)
    }

    fun newRental(user :Int,cid : Int, crid : Int, date : LocalDateTime, duration : Int): Any{

        //validações

        // fazer ainda if(date) verificar formato do date

        if(duration < 0 ) return Response(BAD_REQUEST).body("""{"error": "Duration must be positive"}""")

        userDataMem.getUser(user) ?: return Response(BAD_REQUEST).body("""{"error": "User not Valid"}""")

        courtsDataMem.getInfoOfACourt(crid) ?: return Response(BAD_REQUEST).body("""{"error": "Court not Valid"}""")

        clubDataMem.getClub(cid) ?: return Response(BAD_REQUEST).body("""{"error": "Club not Valid"}""")


        return rentalDataMem.newRental(user, cid, crid, date, duration)

    }
}

