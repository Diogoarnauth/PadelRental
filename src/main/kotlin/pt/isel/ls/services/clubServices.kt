import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.clubs
import pt.isel.ls.data.dataMem.courts
import pt.isel.ls.webApi.model.Club

class ClubService(private val clubData: IClubData, private val usersData: IUserData){

    fun getClub(clubId: Int?): Club {
        if (clubId == null) throw MissingParameterException("Missing or invalid club ID")
        val club = clubData.getClub(clubId)
        if (club == null) throw NotFoundException("Club Not Found")
        return club
    }

    fun getClubs(skip: Int, limit: Int):List<Club> {
        val clubs =  clubData.getAllClubs(skip, limit)

        if (clubs == null) throw NotFoundException("There are no clubs in memory")

        return clubs
    }

    fun newClub (name:String, token : String?):Int{ //verificar se o token pertence ao owner
        println("entrou no newClub")

        val owner = usersData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        println("owner $owner")

        usersData.getUser(owner.uid) ?: throw  InvalidParameterException("Invalid user") // repetido???

        val allClubs = clubData.auxiliaryGetAllClubs()

        val club = Club(allClubs.last().cid + 1, name, owner.uid)

        val searchClubs = allClubs.filter { it.name == club.name }

        if (searchClubs.isNotEmpty()) throw AlreadyExistsException("Club already exists")

        clubData.newClub(club)

        return allClubs.last().cid + 1
    }
}

