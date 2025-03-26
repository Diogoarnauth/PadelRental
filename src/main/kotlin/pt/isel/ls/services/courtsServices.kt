import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IUserData

class CourtsService(private val courtsData: ICourtsData, private val clubData: IClubData, private val userData: IUserData){
    fun getCourt(crid: Int?):Any{
        if(crid== null){
            throw MissingParameterException("Missing club identifier!")
        }
        val newCourt = courtsData.getInfoOfACourt(crid) ?: throw NotFoundException("Club Not Found")
        return newCourt
    }

    fun newCourt(name: String, cid: Int, token : String?): Any{
        println("services")
        if (name.isBlank() || cid == null){
            throw MissingParameterException("Name and club identifier are required")
        }

        clubData.getClub(cid) ?: throw NotFoundException("Club Not Found")

        if(!userData.validateToken(token)) throw TokenNotValidException("Token Not Valid")

        try {

            val crid = courtsData.newCourt(name, cid)
            return crid

        }catch(e : ServiceException){
            throw e
        }

    }

    fun getTheCourtsInAGivenClub(cid:Int?): Any {
        println("courtServices")
        if (cid == null) throw MissingParameterException("Missing or invalid club identifier")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        val courts = courtsData.getTheCourtsInAGivenClub(cid)

        if (courts == null) throw NotFoundException("There are no courts in the that you gave.")

        return courts
    }
}

