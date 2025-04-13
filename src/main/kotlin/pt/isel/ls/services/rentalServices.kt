import kotlinx.datetime.*
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IRentalData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.Rental
import java.util.Calendar

class RentalService(private val rentalData: IRentalData,
                    private val userData: IUserData,
                    private val clubData: IClubData,
                    private val courtsData: ICourtsData
){

    fun deleteRental(rentalId: Int, token: String?): Int{
        val rental = rentalData.deleteRental(rentalId) ?: throw NotFoundException("Rental Not Found")

        val user = userData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        userData.getUser(user.uid) ?: throw InvalidParameterException("User not Valid")

        return rental
    }

    fun updateRental(rentalId: Int, date: LocalDateTime?, duration: Int?, token: String?): Rental{
        val user = userData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        userData.getUser(user.uid) ?: throw InvalidParameterException("User not Valid")

        if( duration != null && (duration < 1 || duration > 5)) throw InvalidParameterException("Invalid Duration")

        val rental = rentalData.updateRental(rentalId, date, duration) ?: throw NotFoundException("Rental Not Found")
        return rental
    }

    fun getRental(rentalId: Int): Rental{
        val rental = rentalData.getRental(rentalId) ?: throw NotFoundException("Rental Not Found")
        return rental
    }

    fun newRental(cid : Int, crid : Int, date : LocalDateTime, duration : Int, token: String?): Int{

        //validações
        val user = userData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        userData.getUser(user.uid) ?: throw InvalidParameterException("User not Valid")

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

            val rentalId = rentalData.newRental(user.uid, cid, crid, date, duration)
            return rentalId

    }

    fun getListOfRentalsByUser(userId: Int, skip:Int, limit: Int): List<Rental>{

        userData.getUser(userId) ?: throw InvalidParameterException("User not Valid")

        return rentalData.getListOfRentalsByUser(userId, skip, limit)
    }

    fun getAvailableHours(cid: Int, crid: Int, date: LocalDate): List<Int>{

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalData.getAvailableHours(cid, crid, date)

    }

    fun getRentalsByDate(cid: Int, crid: Int, date: LocalDate?, skip: Int, limit: Int) : List<Rental> { // perguntar ao professor a questão do uri

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalData.getRentalsByDate(cid, crid,date, skip, limit)

    }

}








