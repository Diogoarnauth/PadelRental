import kotlinx.datetime.*
import pt.isel.ls.data.dataMem.*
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

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        val allRentals = rentalData.getAllRentals()

        val finalDate = LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, date.hour + duration, date.minute)
        // apenas verifica se já existe alguma rental para um dado campo de um certo clube áquela hora, sem interessar o user e a duration
        if (allRentals.find {
                (it.cid == cid && it.crid == crid &&
                        it.date <= date && date <= LocalDateTime(
                    it.date.year,
                    it.date.monthNumber,
                    it.date.dayOfMonth,
                    it.date.hour + it.duration,
                    it.date.minute
                ))
                        ||
                        (it.cid == cid && it.crid == crid &&
                                it.date >= date && it.date <= finalDate)
                        ||
                        (it.cid == cid && it.crid == crid &&
                                it.date >= date && finalDate >= LocalDateTime(
                            it.date.year,
                            it.date.monthNumber,
                            it.date.dayOfMonth,
                            it.date.hour + it.duration,
                            it.date.minute
                        ))

            } != null) throw AlreadyExistsException("Court Already reserved")

        val rental = Rental(rentals.last().id + 1, user.uid, cid, crid, date, duration)

            rentalData.newRental(rental)
            return rentals.last().id + 1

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








