import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IRentalData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.RENTAL

class RentalService(private val rentalData: IRentalData,
                    private val userData: IUserData,
                    private val clubData: IClubData,
                    private val courtsData: ICourtsData
){

    fun getRental(rentalId: Int): RENTAL{
        val rental = rentalData.getRental(rentalId) ?: throw NotFoundException("Rental Not Found")
        return rental
    }

    fun newRental(user :Int,cid : Int, crid : Int, date : LocalDateTime, duration : Int, token: String?): Any{

        //validações
        if(!userData.validateToken(token)) throw TokenNotValidException("Token Not Valid")

        if(duration <= 0 ) throw InvalidParameterException("duration not Valid")

        userData.getUser(user) ?: throw InvalidParameterException("User not Valid")

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")


        try {
            val newRental = rentalData.newRental(user, cid, crid, date, duration)
            return newRental
        } catch(e : ServiceException){
            throw e
        }

    }

    fun getListOfRentalsByUser(userId: Int): List<RENTAL>{

        userData.getUser(userId) ?: throw InvalidParameterException("User not Valid")

        return rentalData.getListOfRentalsByUser(userId)
    }

    fun getAvailableHours(cid: Int, crid: Int, date: LocalDate): List<Int>{

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalData.getAvailableHours(cid, crid, date)

    }

    fun getRentalsByDate(cid: Int, crid: Int, date: LocalDate?) : List<RENTAL> { // perguntar ao professor a questão do uri

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalData.getRentalsByDate(cid, crid,date)

    }

}








