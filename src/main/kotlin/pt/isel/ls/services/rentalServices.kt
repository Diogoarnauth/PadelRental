import kotlinx.datetime.*
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IRentalData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.RENTAL
import java.util.Calendar

class RentalService(private val rentalData: IRentalData,
                    private val userData: IUserData,
                    private val clubData: IClubData,
                    private val courtsData: ICourtsData
){

    fun getRental(rentalId: Int): RENTAL{
        val rental = rentalData.getRental(rentalId) ?: throw NotFoundException("Rental Not Found")
        return rental
    }

    fun newRental(cid : Int, crid : Int, date : LocalDateTime, duration : Int, token: String?): Any{

        //validações
        val user = userData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        userData.getUser(user.uid) ?: throw InvalidParameterException("User not Valid")

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

            val newRental = rentalData.newRental(user.uid, cid, crid, date, duration)
            return newRental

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








