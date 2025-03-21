import kotlinx.datetime.LocalDateTime
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST

class RentalService(private val rentalDataMem: RentalDataMem,
                    private val userDataMem: userDataMem,
                    private val clubDataMem: clubDataMem,
                    private val courtsDataMem: CourtsDataMem
){

    fun getRental(rentalId: Int): RENTAL{
        val rental = rentalDataMem.getRental(rentalId) ?: throw NotFoundException("Rental Not Found")
        return rental
    }

    fun newRental(user :Int,cid : Int, crid : Int, date : LocalDateTime, duration : Int): Any{

        //validações

        if(duration <= 0 ) throw InvalidParameterException("User not Valid")

        userDataMem.getUser(user) ?: throw InvalidParameterException("User not Valid")

        courtsDataMem.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubDataMem.getClub(cid) ?: throw InvalidParameterException("Club not Valid")


        try {
            val newRental = rentalDataMem.newRental(user, cid, crid, date, duration)
            return newRental
        } catch(e : ServiceException){
            throw e
        }

    }

    fun getListOfRentalsByUser(userId: Int): List<RENTAL>{

        userDataMem.getUser(userId) ?: throw InvalidParameterException("User not Valid")

        return rentalDataMem.getListOfRentalsByUser(userId)
    }

    fun getAvailableHours(cid: Int, crid: Int, date: List<Int>): List<Int>{

        courtsDataMem.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubDataMem.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalDataMem.getAvailableHours(cid, crid, date)

    }

    fun getRentalsByDate(cid: Int, crid: Int, date: List<Int>) : List<RENTAL> { // perguntar ao professor a questão do uri

        courtsDataMem.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubDataMem.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalDataMem.getRentalsByDate(cid, crid,date)

    }

}








