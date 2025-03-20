import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST

class CourtsService(private val courtsDataMem: CourtsDataMem, private val clubDataMem: clubDataMem){
    fun getCourt(crid: Int?):Any{
        if(crid== null){
            throw MissingParameterException("Missing club identifier!")
        }
        val newCourt = courtsDataMem.getInfoOfACourt(crid) ?: throw NotFoundException("Club Not Found")
        return newCourt
    }

    fun newCourt(name: String, cid: Int): Any{
        println("services")
        if (name.isBlank() || cid == null){
            throw MissingParameterException("Name and club identifier are required")
        }

        clubDataMem.getClub(cid) ?: throw NotFoundException("Club Not Found")

        try {

            val crid = courtsDataMem.newCourt(name, cid)
            return crid

        }catch(e : ServiceException){
            throw e
        }

    }

    fun getTheCourtsInAGivenClub(cid:Int?): Any {
        println("courtServices")
        if (cid == null) throw MissingParameterException("Missing or invalid club identifier")

        clubDataMem.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        val courts = courtsDataMem.getTheCourtsInAGivenClub(cid)

        if (courts == null) throw NotFoundException("There are no courts in the that you gave.")

        return courts
    }
}

