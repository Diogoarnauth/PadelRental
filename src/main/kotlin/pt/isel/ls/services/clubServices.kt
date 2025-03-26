import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.IUserData

class ClubService(private val clubData: IClubData, private val usersData: IUserData){

    fun getClub(clubId: Int?): Any?{
        if (clubId == null) throw MissingParameterException("Missing or invalid club ID")
        val club = clubData.getClub(clubId)
        if (club == null) throw NotFoundException("Club Not Found")
        return club
    }

    fun getClubs():Any{
        val clubs =  clubData.getAllClubs()

        if (clubs == null) throw NotFoundException("There are no clubs in memory")

        return clubs
    }

    fun newClub (name:String, owner:Int, token : String?):Any{

        if(!usersData.validateToken(token)) throw TokenNotValidException("Token Not Valid")

        if (name.trim().isEmpty()) throw MissingParameterException("Missing club name") //mudei para esta exceção

        usersData.getUser(owner) ?: throw  InvalidParameterException("Invalid user")

        return clubData.newClub(name, owner) //sqe .toString()
    }
}

