import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND

class ClubService(private val clubDataMem: clubDataMem, private val usersDataMem: userDataMem){
    fun getClub(clubId: Int?): Any?{
        if (clubId == null) {
            return Response(BAD_REQUEST).body("Missing or invalid club ID")
        }

        return clubDataMem.getClub(clubId)
    }

    fun getClubs():Any?{
        val clubs =  clubDataMem.getAllClubs()

        if (clubs == null) {
            return Response(NOT_FOUND).body("There are no clubs in memory.")
        }
        return clubs
    }

    fun newClub (name:String, owner:Int):Any?{

        println("clubsService")
       if (name.isEmpty()) return Response(BAD_REQUEST).body("Missing or invalid club name")

        usersDataMem.getUser(owner) ?: return Response(BAD_REQUEST).body("""{"error": "User not Valid"}""")

        return clubDataMem.newClub(name, owner)
    }
}

