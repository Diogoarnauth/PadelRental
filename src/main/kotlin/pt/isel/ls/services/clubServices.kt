import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import java.io.InvalidClassException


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

    fun newClub (name:String, owner:Int):ErrorMessage{
       if (name.isEmpty()) return ErrorMessage(BAD_REQUEST,"Invalid data","Missing or invalid club name")

        usersDataMem.getUser(owner) ?: return ErrorMessage(BAD_REQUEST,"Invalid data","User not Valid")

        return ErrorMessage(OK,"Success","Id do novo clube criado: ${clubDataMem.newClub(name, owner)}")
    }
}

